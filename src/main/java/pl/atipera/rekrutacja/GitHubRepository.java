package pl.atipera.rekrutacja;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
record GitHubRepository(String name, Owner owner, boolean fork) {
    record Owner(String login) {}
}