package com.example.githubaccess.exception;

public class OrganizationNotFoundException
        extends GitHubApiException {

    public OrganizationNotFoundException(String message) {
        super(message);
    }
}
