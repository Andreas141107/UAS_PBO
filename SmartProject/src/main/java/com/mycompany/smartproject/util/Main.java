/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smartproject.util;

/**
 *
 * @author Andreas
 */
import com.mycompany.smartproject.gui.MainFrame;
import javax.swing.SwingUtilities;

/**
 * Entry point aplikasi Smart Inventory Management
 * Jalankan class ini di NetBeans untuk membuka GUI
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame());
    }
}

