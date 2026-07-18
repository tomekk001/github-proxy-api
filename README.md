# GitHub Proxy API

A small Spring Boot service that proxies the [GitHub REST API](https://docs.github.com/en/rest) to return, for a given GitHub username, the list of their **non-fork repositories** together with the **branches** of each repository (name + last commit SHA).

## Features

- `GET /api/github/{username}` — aggregates data from two GitHub API calls (`/users/{username}/repos` and `/repos/{owner}/{repo}/branches`) into a single, simplified JSON response.
- Forked repositories are filtered out — only original repositories owned by the user are returned.
- Returns a clean `404 Not Found` with a custom JSON error body when the requested GitHub user does not exist, instead of leaking the raw GitHub error response.

## Tech Stack

- Java 25
- Spring Boot 4.0.1 (Spring Web, `RestClient`)
- Gradle (Kotlin DSL)
- JUnit 5 + WireMock for integration testing (GitHub API calls are stubbed, no real network access needed in tests)

## Getting Started

### Prerequisites

- JDK 25

### Run the application

```bash
./gradlew bootRun
```

The server starts on `http://localhost:8080` by default.

### Run the tests

```bash
./gradlew test
```

## Configuration

Configuration lives in [`src/main/resources/application.properties`](src/main/resources/application.properties):

| Property | Default | Description |
|---|---|---|
| `github.api.url` | `https://api.github.com` | Base URL of the GitHub API to proxy requests to |
| `server.port` | `8080` | Port the application listens on |

## API

### Get a user's repositories and branches

```
GET /api/github/{username}
```

**Example request**

```bash
curl http://localhost:8080/api/github/octocat
```

**Example response — `200 OK`**

```json
[
  {
    "repositoryName": "Hello-World",
    "ownerLogin": "octocat",
    "branches": [
      {
        "name": "master",
        "lastCommitSha": "shavalue123"
      }
    ]
  }
]
```

**User not found — `404 Not Found`**

```json
{
  "status": 404,
  "message": "User not found"
}
```

## Project Structure

```
src/main/java/pl/atipera/rekrutacja/
├── GithubProxyApiApplication.java   # Spring Boot entry point
├── GitHubController.java            # REST endpoint + 404 exception handling
├── GitHubService.java               # Calls the GitHub API and assembles the response
├── GitHubRepository.java            # DTO mapped from GitHub's /users/{u}/repos response
├── GitHubBranch.java                # DTO mapped from GitHub's /repos/{o}/{r}/branches response
├── RepositoryResponse.java          # API response DTO (repository + branches)
├── BranchResponse.java              # API response DTO (branch name + last commit SHA)
└── ErrorResponse.java               # API error response DTO
```
