package pl.atipera.rekrutacja;

import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@WireMockTest(httpPort = 8081)
class GitHubControllerTest {

    @LocalServerPort
    private int port;

    private final RestClient restClient = RestClient.create();

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("github.api.url", () -> "http://localhost:8081");
    }

    @Test
    void shouldReturnRepositoriesWithBranches() {
        // 1. GIVEN - Symulacja GitHuba (WireMock)
        stubFor(get(urlPathEqualTo("/users/octocat/repos"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                            [
                                {
                                    "name": "Hello-World",
                                    "owner": { "login": "octocat" },
                                    "fork": false
                                },
                                {
                                    "name": "Forked-Repo",
                                    "owner": { "login": "octocat" },
                                    "fork": true
                                }
                            ]
                        """)));

        stubFor(get(urlPathEqualTo("/repos/octocat/Hello-World/branches"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                            [
                                {
                                    "name": "master",
                                    "commit": { "sha": "shavalue123" }
                                }
                            ]
                        """)));

        List<RepositoryResponse> response = restClient.get()
                .uri("http://localhost:" + port + "/api/github/octocat")
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(new org.springframework.core.ParameterizedTypeReference<>() {});

        //THEN - Sprawdzenie wyników
        assertNotNull(response);
        assertEquals(1, response.size());

        RepositoryResponse repo = response.get(0);
        assertEquals("Hello-World", repo.repositoryName());
        assertEquals("octocat", repo.ownerLogin());

        assertEquals(1, repo.branches().size());
        assertEquals("master", repo.branches().get(0).name());
        assertEquals("shavalue123", repo.branches().get(0).lastCommitSha());
    }

    @Test
    void shouldReturn404WhenUserNotFound() {
        // 1. GIVEN - GitHub zwraca 404
        stubFor(get(urlPathEqualTo("/users/non-existing/repos"))
                .willReturn(aResponse()
                        .withStatus(404)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"message\": \"Not Found\"}")));
        HttpClientErrorException exception = assertThrows(HttpClientErrorException.class, () -> {
            restClient.get()
                    .uri("http://localhost:" + port + "/api/github/non-existing")
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .toBodilessEntity();
        });

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        ErrorResponse errorBody = exception.getResponseBodyAs(ErrorResponse.class);
        assertNotNull(errorBody);
        assertEquals(404, errorBody.status());
        assertEquals("User not found", errorBody.message());
    }
}