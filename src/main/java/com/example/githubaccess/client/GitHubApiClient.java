package com.example.githubaccess.client;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import com.example.githubaccess.config.GitHubProperties;
import com.example.githubaccess.exception.GitHubApiException;
import com.example.githubaccess.exception.OrganizationNotFoundException;
import com.example.githubaccess.exception.RateLimitException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Component
public class GitHubApiClient {

    private static final String DEFAULT_BASE_URL =
            "https://api.github.com";

    private final RestTemplate restTemplate;
    private final GitHubProperties properties;

    public GitHubApiClient(
            RestTemplate restTemplate,
            GitHubProperties properties) {

        this.restTemplate = restTemplate;
        this.properties = properties;
    }

    public List<GitHubRepository> repositories(
            String organization) {

        String firstUrl = baseUrl()
                + "/orgs/" + organization
                + "/repos?per_page=100&sort=full_name&direction=asc";

        return getAllPages(
                firstUrl,
                GitHubRepository[].class);
    }

    public List<GitHubCollaborator> collaborators(
            String organization,
            String repository) {

        String firstUrl = baseUrl()
                + "/repos/" + organization
                + "/" + repository
                + "/collaborators?per_page=100";

        return getAllPages(
                firstUrl,
                GitHubCollaborator[].class);
    }

    private String baseUrl() {

        String configured =
                properties.getApiBaseUrl();

        if (configured == null
                || configured.trim().isEmpty()) {

            return DEFAULT_BASE_URL;
        }

        configured = configured.trim();

        while (configured.endsWith("/")) {
            configured =
                    configured.substring(
                            0,
                            configured.length() - 1);
        }

        return configured;
    }

    private <T> List<T> getAllPages(
            String firstUrl,
            Class<T[]> responseType) {

        List<T> result =
                new ArrayList<T>();

        String url = firstUrl;

        while (url != null) {

            ResponseEntity<T[]> response =
                    executeGet(
                            url,
                            responseType);

            T[] body =
                    response.getBody();

            if (body != null) {

                for (T item : body) {
                    result.add(item);
                }
            }

            url =
                    nextLink(
                            response.getHeaders());
        }

        return result;
    }

    private <T> ResponseEntity<T[]> executeGet(
            String url,
            Class<T[]> responseType) {

        if (properties.getToken() == null
                || properties.getToken().trim().isEmpty()) {

            throw new GitHubApiException(
                    "GITHUB_TOKEN is not configured");
        }

        HttpHeaders headers =
                new HttpHeaders();

        headers.setBearerAuth(
                properties.getToken());

        headers.set(
                HttpHeaders.ACCEPT,
                "application/vnd.github+json");

        headers.set(
                "X-GitHub-Api-Version",
                "2022-11-28");

        try {

            return restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    new HttpEntity<Void>(headers),
                    responseType);

        } catch (HttpStatusCodeException ex) {

            int status =
                    ex.getRawStatusCode();

            if (status == 404) {

                throw new OrganizationNotFoundException(
                        "GitHub organization or repository not found");
            }

            if (status == 429
                    || (status == 403
                    && ex.getResponseHeaders() != null
                    && "0".equals(
                    ex.getResponseHeaders()
                            .getFirst(
                            "X-RateLimit-Remaining")))) {

                throw new RateLimitException(
                        "GitHub API rate limit exceeded");
            }

            if (status == 401) {

                throw new GitHubApiException(
                        "GitHub authentication failed");
            }

            if (status == 403) {

                throw new GitHubApiException(
                        "GitHub denied access to this resource. "
                        + "Check token permissions and organization policy.");
            }

            throw new GitHubApiException(
                    "GitHub API request failed with HTTP "
                    + status);
        }
    }

    private String nextLink(
            HttpHeaders headers) {

        String linkHeader =
                headers.getFirst("Link");

        if (linkHeader == null
                || linkHeader.trim().isEmpty()) {

            return null;
        }

        String[] links =
                linkHeader.split(",");

        for (String link : links) {

            String[] parts =
                    link.trim().split(";");

            if (parts.length < 2) {
                continue;
            }

            String relation =
                    parts[1].trim();

            if (relation.contains(
                    "rel=\"next\"")) {

                String value =
                        parts[0].trim();

                if (value.startsWith("<")
                        && value.endsWith(">")) {

                    return value.substring(
                            1,
                            value.length() - 1);
                }
            }
        }

        return null;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GitHubRepository {

        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GitHubCollaborator {

        private String login;
        private Permissions permissions;

        public String getLogin() {
            return login;
        }

        public void setLogin(String login) {
            this.login = login;
        }

        public Permissions getPermissions() {
            return permissions;
        }

        public void setPermissions(
                Permissions permissions) {

            this.permissions = permissions;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Permissions {

        private boolean pull;
        private boolean triage;
        private boolean push;
        private boolean maintain;
        private boolean admin;

        public boolean isPull() {
            return pull;
        }

        public void setPull(boolean pull) {
            this.pull = pull;
        }

        public boolean isTriage() {
            return triage;
        }

        public void setTriage(boolean triage) {
            this.triage = triage;
        }

        public boolean isPush() {
            return push;
        }

        public void setPush(boolean push) {
            this.push = push;
        }

        public boolean isMaintain() {
            return maintain;
        }

        public void setMaintain(boolean maintain) {
            this.maintain = maintain;
        }

        public boolean isAdmin() {
            return admin;
        }

        public void setAdmin(boolean admin) {
            this.admin = admin;
        }

        public String highest() {

            if (admin) {
                return "admin";
            }

            if (maintain) {
                return "maintain";
            }

            if (push) {
                return "push";
            }

            if (triage) {
                return "triage";
            }

            if (pull) {
                return "pull";
            }

            return "unknown";
        }
    }
}