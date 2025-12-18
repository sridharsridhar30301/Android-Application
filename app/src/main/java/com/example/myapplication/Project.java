package com.example.myapplication;

import java.io.Serializable;

public class Project implements Serializable {
    private String title;
    private String description;
    private String userName;

    public Project() {
        // Default constructor required for calls to DataSnapshot.getValue(Project.class)
    }

    public Project(String title, String description) {
        this.title = title;
        this.description = description;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }
}
