package javaapplication2.server;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class Server {
    private static final int PORT = 1000;
    private final List<ClientHandler> clients = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        new Server().start();
    }

    public void start() throws IOException {
        ServerSocket serverSocket = new ServerSocket(PORT);
        System.out.println("Server waiting on port " + PORT);

        while (true) {
            Socket clientSocket = serverSocket.accept();
            System.out.println("New client connected: " + clientSocket);

            ClientHandler clientHandler = new ClientHandler(clientSocket, this);
            synchronized (clients) {
                clients.add(clientHandler);
            }

            new Thread(clientHandler).start();
        }
    }

    // Gửi tin nhắn tới tất cả client
    public void broadcast(String message, ClientHandler excludeClient) {
        synchronized (clients) {
            for (ClientHandler client : clients) {
                if (client != excludeClient) {
                    client.sendMessage(message);
                }
            }
        }
    }
    
    public void broadcastAll(String message){
        synchronized (clients) {
            for(ClientHandler client : clients){
                client.sendMessage(message);
            }
        }
    }

    // Xóa client khi disconnect
    public void removeClient(ClientHandler client) {
        synchronized (clients) {
            clients.remove(client);
        }
    }
    
     public void broadcastUserList(){
        synchronized(clients){
            StringBuilder sb = new StringBuilder("USERLIST|");
            for (ClientHandler client : clients) {
                sb.append(client.getUsername()).append(",");
             }
            
                
            if(sb.charAt(sb.length() - 1) == ','){
                sb.deleteCharAt(sb.length()-1);
            }
            
            for(ClientHandler clients: clients){
                clients.sendMessage(sb.toString());
            }
        }
    }
     
      public void sendPrivateMessage(String fromUser, String toUser, String message) {
          synchronized (clients) {
              for(ClientHandler client: clients){
                  if (toUser.equals(client.getUsername())) {
                      client.sendMessage("PRIVATE|" + fromUser+"|" + message);
                  }
              }
          }
    }

    public void handleReceiveFile(Socket socket, String fileName, String size) throws IOException {
        InputStream reader = socket.getInputStream();
           
        String downloadsDir = System.getProperty("user.home") + File.separator + "downloads";
        new File(downloadsDir).mkdirs();

    // Ghép path đầy đủ
        String filePath = downloadsDir + File.separator + fileName;
        FileOutputStream fos = new FileOutputStream(filePath);
        byte[] buffer = new byte[4096];
        int bytesRead, totalRead = 0 ;
        int fileSize = Integer.valueOf(size);
        
        while (totalRead < fileSize && (bytesRead = reader.read(buffer)) != -1) {            
            fos.write(buffer, 0, bytesRead);
            totalRead += bytesRead;
            }
            fos.close();
            System.out.println("Đã nhận xong file " + fileName);
            
            PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
            broadcastAll("FILE|" + fileName + ","+ filePath);
            
       }
}
