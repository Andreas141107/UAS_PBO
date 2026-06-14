/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smartproject.util;

import com.mycompany.smartproject.model.User;
public class Session {
     private static Session instance;
    private User currentUser;

    private Session() {}

    public static Session getInstance() {
        if (instance == null) instance = new Session();
        return instance;
    }

    public void setUser(User user)   { this.currentUser = user; }
    public User getUser()            { return currentUser; }
    public boolean isLoggedIn()      { return currentUser != null; }
    public boolean isAdmin()         { return currentUser != null && currentUser.isAdmin(); }
    public void logout()             { this.currentUser = null; }
}
