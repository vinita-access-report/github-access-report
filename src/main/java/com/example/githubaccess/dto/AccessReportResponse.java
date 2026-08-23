package com.example.githubaccess.dto;

import java.util.List;

public class AccessReportResponse {

    private String organization;
    private List<UserAccess> users;

    public AccessReportResponse() {
    }

    public AccessReportResponse(
            String organization,
            List<UserAccess> users) {
        this.organization = organization;
        this.users = users;
    }

    public String getOrganization() {
        return organization;
    }

    public void setOrganization(String organization) {
        this.organization = organization;
    }

    public List<UserAccess> getUsers() {
        return users;
    }

    public void setUsers(List<UserAccess> users) {
        this.users = users;
    }
}
