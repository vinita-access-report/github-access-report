package com.example.githubaccess.dto;

import java.util.List;

public class UserAccess {

    private String username;
    private List<RepositoryAccess> repositories;

    public UserAccess() {
    }

    public UserAccess(
            String username,
            List<RepositoryAccess> repositories) {
        this.username = username;
        this.repositories = repositories;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public List<RepositoryAccess> getRepositories() {
        return repositories;
    }

    public void setRepositories(
            List<RepositoryAccess> repositories) {
        this.repositories = repositories;
    }
}
