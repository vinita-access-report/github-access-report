package com.example.githubaccess.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Collections;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.example.githubaccess.client.GitHubApiClient;
import com.example.githubaccess.client.GitHubApiClient.GitHubCollaborator;
import com.example.githubaccess.client.GitHubApiClient.GitHubRepository;
import com.example.githubaccess.client.GitHubApiClient.Permissions;
import com.example.githubaccess.config.GitHubProperties;
import com.example.githubaccess.dto.AccessReportResponse;

class AccessReportServiceTest {

    private final GitHubApiClient client =
            mock(GitHubApiClient.class);

    private final GitHubProperties properties =
            new GitHubProperties();

    private final AccessReportService service;

    AccessReportServiceTest() {
        properties.setMaxConcurrency(8);

        service = new AccessReportService(
                client,
                properties);
    }

    @AfterEach
    void shutdown() {
        service.shutdown();
    }

    @Test
    void shouldGenerateUserRepositoryAccessReport() {

        GitHubRepository repository =
                new GitHubRepository();

        repository.setName("test-repository");

        when(client.repositories("vinita-access-report"))
                .thenReturn(
                        Collections.singletonList(repository));

        GitHubCollaborator collaborator =
                new GitHubCollaborator();

        collaborator.setLogin("vinitanaik1");

        Permissions permissions =
                new Permissions();

        permissions.setAdmin(true);

        collaborator.setPermissions(permissions);

        when(client.collaborators(
                "vinita-access-report",
                "test-repository"))
                .thenReturn(
                        Collections.singletonList(
                                collaborator));

        AccessReportResponse response =
                service.generate(
                        "vinita-access-report");

        assertEquals(
                "vinita-access-report",
                response.getOrganization());

        assertEquals(
                1,
                response.getUsers().size());

        assertEquals(
                "vinitanaik1",
                response.getUsers()
                        .get(0)
                        .getUsername());

        assertEquals(
                "test-repository",
                response.getUsers()
                        .get(0)
                        .getRepositories()
                        .get(0)
                        .getRepository());

        assertEquals(
                "admin",
                response.getUsers()
                        .get(0)
                        .getRepositories()
                        .get(0)
                        .getPermission());
    }
}
