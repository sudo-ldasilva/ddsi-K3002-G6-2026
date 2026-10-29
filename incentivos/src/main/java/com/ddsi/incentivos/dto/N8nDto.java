package com.ddsi.incentivos.dto;

public class N8nDto {
    private final String user;
    private final String badge;
    private final String description;

    public N8nDto(String user, String badge, String description) {
        this.user = user;
        this.badge = badge;
        this.description = description;
    }

    public String getUser() { return user; }
    public String getBadge() { return badge; }
    public String getDescription() { return description; }
}
