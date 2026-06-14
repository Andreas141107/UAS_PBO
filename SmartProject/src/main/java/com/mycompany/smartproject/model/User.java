/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smartproject.model;

/**
 *
 * @author Andreas
 */
public class User {
    private int id;
    private String username;
    private String namaLengkap;
    private String role; // "admin" atau "operator"

    public User(int id, String username, String namaLengkap, String role) {
        this.id = id;
        this.username = username;
        this.namaLengkap = namaLengkap;
        this.role = role;
    }

    public int getId()            { return id; }
    public String getUsername()   { return username; }
    public String getNamaLengkap(){ return namaLengkap; }
    public String getRole()       { return role; }

    public boolean isAdmin() { return "admin".equals(role); }

    @Override
    public String toString() {
        return namaLengkap + " (" + role + ")";
    }
}
