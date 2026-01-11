package pl.atipera.rekrutacja;

record GitHubBranch(String name, Commit commit) {
    record Commit(String sha) {}
}