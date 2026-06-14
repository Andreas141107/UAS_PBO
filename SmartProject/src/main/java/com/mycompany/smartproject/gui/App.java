/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smartproject.gui;

import com.mycompany.smartproject.util.Session;
import javax.swing.*;
import java.awt.Frame;
public class App {
      public static void main(String[] args) {
        SwingUtilities.invokeLater(App::showLogin);
    }
 public static void showLogin() {
        LoginDialog login = new LoginDialog((Frame) null);  // cast eksplisit
        login.setVisible(true);

        if (login.isLoginSuccess() && Session.getInstance().isLoggedIn()) {
            SwingUtilities.invokeLater(() -> new MainFrame());  // bungkus EDT
        } else {
            System.exit(0);
        }
 }
}
