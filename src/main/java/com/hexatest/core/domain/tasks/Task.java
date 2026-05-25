package com.hexatest.core.domain.tasks;

// TS: userId?: string  →  campo mutable y nullable.
// id y title son inmutables (final); userId se asigna después con setUserId.
public class Task {

    private final String id;
    private final String title;
    private String userId; // nullable — asignado cuando se hace assign

    public Task(String id, String title) {
        this.id = id;
        this.title = title;
    }

    public String getId()     { return id; }
    public String getTitle()  { return title; }
    public String getUserId() { return userId; }

    public void setUserId(String userId) { this.userId = userId; }
}
