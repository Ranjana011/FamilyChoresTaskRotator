/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.choreapp.services;

/**
 *
 * @author rayal
 */
import com.choreapp.models.Chore;
import com.choreapp.models.User;
import java.util.*;

public class TaskRotator {
    private List<User> users;
    private List<Chore> chores;
    private int rotationIndex = 0;

    public TaskRotator(List<User> users, List<Chore> chores) {
        this.users = users;
        this.chores = chores;
    }

    // Actually rotate assignments
    public void rotateTasks() {
        rotationIndex = (rotationIndex + 1) % users.size();
    }

    public User getAssignedUser(int choreIndex) {
        int userIndex = (choreIndex + rotationIndex) % users.size();
        return users.get(userIndex);
    }
}