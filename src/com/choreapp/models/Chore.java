/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.choreapp.models;

/**
 *
 * @author rayal
 */
public class Chore {
    private String name;
    private User assignedTo;
    private boolean completed;

    public Chore(String name, User assignedTo) {
        this.name = name;
        this.assignedTo = assignedTo;
        this.completed = false;
    }

    public String getName() {
        return name;
    }

    public User getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(User user) {
        this.assignedTo = user;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}