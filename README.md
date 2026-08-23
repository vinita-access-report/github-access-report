# GitHub Organization Access Report

A Java 8 + Spring Boot 2.7.18 REST API that connects to GitHub and generates an aggregated report showing which users have access to which repositories in an organization.

## Requirements Covered

- Secure GitHub authentication through an environment variable
- Retrieve organization repositories
- Retrieve repository collaborators
- Retrieve repository permissions
- Aggregate users and their repository access
- Expose the report through a REST API
- Handle GitHub API pagination
- Process independent repository requests concurrently
- Support large organizations
- Error handling
- Java 8 compatibility

## Scale Design

The application handles GitHub API pagination by requesting up to 100 records per page and following the `Link` header until all pages are retrieved.

Repository collaborator requests are independent, so the application processes them using a bounded thread pool instead of making all requests sequentially.

The default concurrency is 8 and the maximum configured concurrency is limited to 32.

The application retrieves collaborators per repository and aggregates the results in memory by username. This avoids making separate API requests for every user.

## Authentication

The application uses a GitHub Personal Access Token provided through the `GITHUB_TOKEN` environment variable.

PowerShell:

```powershell
$env:GITHUB_TOKEN="YOUR_GITHUB_TOKEN"
```

To verify that the token is configured:

```powershell
if ($env:GITHUB_TOKEN) {
    "Token is set"
} else {
    "Token is not set"
}
```

The token is not stored in the source code.

For a fine-grained token, the token should have the required access to the organization and repositories being queried.

## Configuration

The main configuration is in:

```text
src/main/resources/application.properties
```

```properties
server.port=8080

github.apiBaseUrl=https://api.github.com
github.token=${GITHUB_TOKEN:}
github.maxConcurrency=${GITHUB_MAX_CONCURRENCY:8}
github.connectTimeoutMs=10000
github.readTimeoutMs=30000
```

## Running the Project

Check the Java version:

```powershell
java -version
```

Run the tests:

```powershell
mvn clean test
```

Start the application:

```powershell
mvn spring-boot:run
```

If Maven is not available as `mvn`, use the Maven executable available on the system.

The application runs on:

```text
http://localhost:8080
```

## API

### Access Report

```text
GET /api/organizations/{organization}/access-report
```

Example:

```text
GET http://localhost:8080/api/organizations/vinita-access-report/access-report
```

PowerShell:

```powershell
Invoke-RestMethod "http://localhost:8080/api/organizations/vinita-access-report/access-report" | ConvertTo-Json -Depth 20
```

Example response:

```json
{
  "organization": "vinita-access-report",
  "users": [
    {
      "username": "vinitanaik1",
      "repositories": [
        {
          "repository": "test-repository",
          "permission": "admin"
        }
      ]
    }
  ]
}
```

The response provides the organization, username, repository, and permission level.

## Permission Handling

The application supports the GitHub repository permission levels:

- `pull`
- `triage`
- `push`
- `maintain`
- `admin`

When duplicate access records are encountered, the higher permission is retained using:

```text
admin > maintain > push > triage > pull
```

## Error Handling

The application handles common errors while communicating with GitHub, including:

- Invalid or missing authentication
- Organization or repository not found
- Authentication failures
- Forbidden API access
- GitHub API rate limiting
- Unexpected GitHub API errors

Errors are returned as structured JSON responses with the appropriate HTTP status.

## Project Structure

```text
github-access-report/
├── pom.xml
├── README.md
├── .env.example
├── .gitignore
└── src/
    ├── main/
    │   ├── java/com/example/githubaccess/
    │   │   ├── GithubAccessApplication.java
    │   │   ├── client/
    │   │   ├── config/
    │   │   ├── controller/
    │   │   ├── dto/
    │   │   ├── exception/
    │   │   └── service/
    │   └── resources/
    │       └── application.properties
    └── test/
        └── java/com/example/githubaccess/service/
            └── AccessReportServiceTest.java
```

## Testing

The project includes a unit test for the access report aggregation logic.

Run:

```powershell
mvn clean test
```

Expected result:

```text
BUILD SUCCESS
```

## Security

- GitHub authentication is handled through an environment variable.
- The GitHub token is not stored in source code.
- Sensitive environment files should not be committed.
- Any accidentally exposed token should be revoked and replaced.

Recommended `.gitignore` entries:

```text
target/
.env
*.env
.settings/
.classpath
.project
```

## Implementation Summary

The application retrieves organization repositories from GitHub, retrieves collaborators and their permissions for each repository, processes independent repository requests concurrently, and aggregates the results into a user-based access report.

The implementation uses pagination and bounded concurrency to make the API suitable for organizations with a large number of repositories and users.
