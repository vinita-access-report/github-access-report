package com.example.githubaccess.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import javax.annotation.PreDestroy;

import org.springframework.stereotype.Service;

import com.example.githubaccess.client.GitHubApiClient;
import com.example.githubaccess.client.GitHubApiClient.GitHubCollaborator;
import com.example.githubaccess.client.GitHubApiClient.GitHubRepository;
import com.example.githubaccess.client.GitHubApiClient.Permissions;
import com.example.githubaccess.config.GitHubProperties;
import com.example.githubaccess.dto.AccessReportResponse;
import com.example.githubaccess.dto.RepositoryAccess;
import com.example.githubaccess.dto.UserAccess;

@Service
public class AccessReportService {

    private final GitHubApiClient client;
    private final ExecutorService executor;

    public AccessReportService(
            GitHubApiClient client,
            GitHubProperties properties) {

        int concurrency = Math.max(
                1,
                Math.min(properties.getMaxConcurrency(), 32));

        this.client = client;
        this.executor =
                Executors.newFixedThreadPool(concurrency);
    }

    public AccessReportResponse generate(
            final String organization) {

        List<GitHubRepository> repositories =
                client.repositories(organization);

        List<Future<List<AccessRecord>>> tasks =
                new ArrayList<Future<List<AccessRecord>>>();

        for (final GitHubRepository repository : repositories) {

            tasks.add(executor.submit(
                    new Callable<List<AccessRecord>>() {

                        @Override
                        public List<AccessRecord> call() {

                            List<GitHubCollaborator> collaborators =
                                    client.collaborators(
                                            organization,
                                            repository.getName());

                            List<AccessRecord> records =
                                    new ArrayList<AccessRecord>();

                            for (GitHubCollaborator collaborator
                                    : collaborators) {

                                Permissions permissions =
                                        collaborator.getPermissions();

                                String permission =
                                        permissions == null
                                                ? "unknown"
                                                : permissions.highest();

                                records.add(
                                        new AccessRecord(
                                                collaborator.getLogin(),
                                                repository.getName(),
                                                permission));
                            }

                            return records;
                        }
                    }));
        }

        Map<String, Map<String, String>> accessByUser =
                new HashMap<String, Map<String, String>>();

        for (Future<List<AccessRecord>> task : tasks) {

            try {

                List<AccessRecord> records = task.get();

                for (AccessRecord record : records) {

                    Map<String, String> repositoryMap =
                            accessByUser.get(record.username);

                    if (repositoryMap == null) {

                        repositoryMap =
                                new HashMap<String, String>();

                        accessByUser.put(
                                record.username,
                                repositoryMap);
                    }

                    String existing =
                            repositoryMap.get(record.repository);

                    if (existing == null
                            || permissionRank(record.permission)
                            > permissionRank(existing)) {

                        repositoryMap.put(
                                record.repository,
                                record.permission);
                    }
                }

            } catch (InterruptedException ex) {

                Thread.currentThread().interrupt();

                throw new RuntimeException(
                        "GitHub access report processing was interrupted",
                        ex);

            } catch (java.util.concurrent.ExecutionException ex) {

                Throwable cause = ex.getCause();

                if (cause instanceof RuntimeException) {
                    throw (RuntimeException) cause;
                }

                throw new RuntimeException(
                        "Failed while collecting GitHub access data",
                        cause);
            }
        }

        return buildResponse(
                organization,
                accessByUser);
    }

    private AccessReportResponse buildResponse(
            String organization,
            Map<String, Map<String, String>> accessByUser) {

        List<String> usernames =
                new ArrayList<String>(
                        accessByUser.keySet());

        Collections.sort(
                usernames,
                String.CASE_INSENSITIVE_ORDER);

        List<UserAccess> users =
                new ArrayList<UserAccess>();

        for (String username : usernames) {

            Map<String, String> repositoryMap =
                    accessByUser.get(username);

            List<String> repositoryNames =
                    new ArrayList<String>(
                            repositoryMap.keySet());

            Collections.sort(
                    repositoryNames,
                    String.CASE_INSENSITIVE_ORDER);

            List<RepositoryAccess> repositories =
                    new ArrayList<RepositoryAccess>();

            for (String repositoryName : repositoryNames) {

                repositories.add(
                        new RepositoryAccess(
                                repositoryName,
                                repositoryMap.get(repositoryName)));
            }

            users.add(
                    new UserAccess(
                            username,
                            repositories));
        }

        return new AccessReportResponse(
                organization,
                users);
    }

    private int permissionRank(String permission) {

        if ("admin".equalsIgnoreCase(permission)) return 5;
        if ("maintain".equalsIgnoreCase(permission)) return 4;
        if ("push".equalsIgnoreCase(permission)) return 3;
        if ("triage".equalsIgnoreCase(permission)) return 2;
        if ("pull".equalsIgnoreCase(permission)) return 1;

        return 0;
    }

    @PreDestroy
    public void shutdown() {
        executor.shutdownNow();
    }

    private static class AccessRecord {

        private final String username;
        private final String repository;
        private final String permission;

        private AccessRecord(
                String username,
                String repository,
                String permission) {

            this.username = username;
            this.repository = repository;
            this.permission = permission;
        }
    }
}