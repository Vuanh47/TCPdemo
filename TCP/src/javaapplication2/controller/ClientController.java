package javaapplication2.controller;

import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Arrays;
import javaapplication2.client.ListenClient;
import javaapplication2.ui.ClientUI;
import javax.swing.JFileChooser;

public class ClientController {
    private final ClientUI view;
    private Socket socket;
    private PrintWriter writer;       // biến ghi
    private BufferedReader reader;    // biến đọc

    public ClientController(ClientUI view) {
        this.view = view;
    }

    public void initController(){
        view.getSend().addActionListener(e -> sendMessage()); 
        view.getDisconnect().addActionListener((e) -> disconnect());
        view.getFile().addActionListener((e) -> handlSendFile());
        view.getConnect().addActionListener(e -> {
            try {
                connect();
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        });
    }

    private void sendMessage() {
        String message = view.getContent();
        if (message == null || message.isBlank()) {
            return;
        }
        
        String fromUser = view.getUsername().getText();
        String toUser = view.getjList1().getSelectedValue();
             
         if (toUser != null && !toUser.equals("ALL")) {
            writer.println("PRIVATE|" + fromUser + "|" + toUser + "|" + message);
        } else {
            writer.println("MESSAGE|" + fromUser + "|" + message);
        }
       
        view.setjTextArea1("Me: " + message);
        view.setContent(""); 
    }
    
    private void connect() throws IOException {
        socket = new Socket("localhost", 1000);
        writer = new PrintWriter(socket.getOutputStream(), true);
        reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));

      
        ListenClient listen = new ListenClient(socket, view);
        new Thread(listen).start();
        
        String username = view.getUsername().getText();
        writer.println("CONNECT|" + username);
        System.out.println("Đây là :" + username);
    }
    
    private void disconnect(){
        String username = view.getUsername().getText();
        writer.println("DISCONNECT|" + username);
    }
    
    private void handlSendFile(){
         JFileChooser fc = new JFileChooser();
            fc.setMultiSelectionEnabled(true);  // cho phép chọn nhiều file
            if (fc.showOpenDialog(view) == JFileChooser.APPROVE_OPTION) {
                File[] files = fc.getSelectedFiles();

                for (File file : files) {
                    System.out.println(Arrays.toString(files).replace(",", "\n"));
                    try {
                         sendFile(file);
                    } catch (IOException  e) {
                        e.printStackTrace();          
                       view.setNotification("Không thể gửi file: " + file.getName());
                    }
                }

            }
    }

    private void sendFile(File file) throws FileNotFoundException, IOException {
        
        writer.println("FILE|" + file.getName() + "|" + file.length());
        writer.flush();
        
        FileInputStream fis = new FileInputStream(file);
        BufferedOutputStream bos = new BufferedOutputStream(socket.getOutputStream());
        
        byte[] buffer = new byte[4096];
        int count ;
        while ((count = fis.read(buffer))>0) {            
            bos.write(buffer, 0, count);
        }
        bos.flush();
        fis.close();
        
        System.out.println("File sent: " + file.getName());
        
        
    }
}
