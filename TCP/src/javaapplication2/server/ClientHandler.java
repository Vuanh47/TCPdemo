/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package javaapplication2.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/**
 *
 * @author THINKPAD
 */
public class ClientHandler extends Thread{
    private BufferedReader reader;
    private PrintWriter writer;
    private Socket socket;
    private Server server;
    private String username;
    public ClientHandler(Socket socket, Server server) {
        this.socket = socket;
        this.server = server;
        try {
            this.reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.writer = new PrintWriter(socket.getOutputStream(), true);
        } catch (IOException e) {
        }
    }

    @Override
    public void run() {
        try {
        String line;
            while ((line = reader.readLine()) != null) {    
//                System.out.println(line);
                String[] parts = line.split("\\|");
                String type = parts[0];
                switch (type) {
                    case "CONNECT":
                        this.username = parts[1];
                        server.broadcastAll("SYSTEM|"+username + " joined the chat");
                        server.broadcastUserList();
                        break;

                    case "MESSAGE":
                        String content = parts[2];
                        server.broadcast("MESSAGE|"+username + ": " + content, this);
                        break;

                    case "DISCONNECT":              
                        server.broadcastAll("SYSTEM|" + username + " disconnected. ");
                        server.removeClient(this);
                        server.broadcastUserList();
                        socket.close();
                        break;
                        
                    case "PRIVATE":
                        String fromUser = this.username;
                        String toUser = parts[2];
                        String message = parts[3];
                        server.sendPrivateMessage(fromUser, toUser, message);
                        break;
                    case "FILE":
                        String fileName = parts[1];
                        String fileSize = parts[2];
                        server.handleReceiveFile( socket, fileName, fileSize);
                }
                
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
 

    void sendMessage(String message) {
       writer.println(message);
       writer.flush();
    }

    public String getUsername() {
        return username;
    }

   
    
   

    
}
