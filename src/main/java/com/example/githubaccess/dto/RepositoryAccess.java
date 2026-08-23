package com.example.githubaccess.dto;

public class RepositoryAccess {

    private String repository;
    private String permission;

    public RepositoryAccess() {
    }

    public RepositoryAccess(
            String repository,
            String permission) {
        this.repository = repository;
        this.permission = permission;
    }

    public String getRepository() {
        return repository;
    }

    public void setRepository(String repository) {
        this.repository = repository;
    }

    public String getPermission() {
        return permission;
    }

    public void setPermission(String permission) {
        this.permission = permission;
    }
}
