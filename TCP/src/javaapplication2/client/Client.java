/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package javaapplication2.client;

import javaapplication2.controller.ClientController;
import javaapplication2.ui.ClientUI;
import javaapplication2.ui.test;

/**
 *
 * @author THINKPAD
 */
public class Client {

    /**
     * @param args the command line arguments
     */
   public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> {
            ClientUI ui = new ClientUI();
          
            ClientController controller = new ClientController(ui);
            controller.initController();   
            ui.setVisible(true);
        });
    }

}
