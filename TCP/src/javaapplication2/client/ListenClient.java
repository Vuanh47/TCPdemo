/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package javaapplication2.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import javaapplication2.ui.ClientUI;

/**
 *
 * @author THINKPAD
 */
public class ListenClient extends Thread{
    private Socket socket;
    private BufferedReader reader;
    private ClientUI view;
    public ListenClient(Socket socket, ClientUI view) {
        this.socket = socket;
        this.view = view;
        try {
            this.reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
           
        } catch (Exception e) {
        }
    }

    @Override
    public void run() {
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
                String part[] = line.split("\\|");
                String type = part[0];
                switch (type) {
                    case "USERLIST":
                        String list = part[1];
                        String[] users = list.split(",");
                        view.updateUserList(users);
                        break;
                    case "MESSAGE":
                        String content = part[1];
                        view.setjTextArea1(content);
                        break;
                    case "SYSTEM": 
                        String notification = part[1];
                        view.setNotification(notification);
                        break;
                        
                    case "PRIVATE":
                        String fromUser = part[1];
                        String message = part[2];
                        view.setjTextArea1(fromUser+": " + message);
                        break;
                        
                    case "FILE":
                        String file = part[1];
                        view.setjTextArea1(file);
                        break;
                        
                    default:
                       
                }
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
        
    }
    
    
    
      
}
