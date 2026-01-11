package pl.atipera.rekrutacja;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
class GitHubService {

    private final RestClient restClient;

    public GitHubService(RestClient.Builder builder, @Value("${github.api.url}") String apiUrl) {
        this.restClient = builder.baseUrl(apiUrl).build();
    }

    public List<RepositoryResponse> getUserRepositories(String username) {
        GitHubRepository[] repos = restClient.get()
                .uri("/users/{username}/repos", username)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(GitHubRepository[].class);

        if (repos == null) return List.of();

        return List.of(repos).stream()
                .filter(repo -> !repo.fork()) 
                .map(repo -> {
                    GitHubBranch[] branches = restClient.get()
                            .uri("/repos/{owner}/{repo}/branches", repo.owner().login(), repo.name())
                            .accept(MediaType.APPLICATION_JSON)
                            .retrieve()
                            .body(GitHubBranch[].class);
                    
                    List<BranchResponse> branchResponses = (branches == null) ? List.of() :
                            List.of(branches).stream()
                                    .map(b -> new BranchResponse(b.name(), b.commit().sha()))
                                    .toList();

                    return new RepositoryResponse(repo.name(), repo.owner().login(), branchResponses);
                })
                .toList();
    }
}