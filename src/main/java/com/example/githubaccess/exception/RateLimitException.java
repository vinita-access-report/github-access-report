package com.example.githubaccess.exception;

public class RateLimitException
        extends GitHubApiException {

    public RateLimitException(String message) {
        super(message);
    }
}
