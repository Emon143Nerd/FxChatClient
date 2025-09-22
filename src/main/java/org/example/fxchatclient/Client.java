package org.example.fxchatclient;

import java.io.*;
import java.net.Socket;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

public class Client {
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private boolean isConnected = false;

    public Client() throws Exception {
        try {
            System.out.println("Connecting to server...");
            socket = new Socket("localhost", 1234);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
            isConnected = true;
            System.out.println("Connected to server successfully!");
        } catch (Exception e) {
            System.out.println("Failed to connect to server: " + e.getMessage());
            closeEverything();
            throw e;
        }
    }

    public void sendMessageToServer(String messageToSend) {
        if (!isConnected || out == null) {
            System.out.println("Not connected to server");
            return;
        }
        out.println(messageToSend);
        System.out.println("Message sent to server: " + messageToSend);
    }

    public void receiveMessageFromServer(VBox vbox_messages) {
        new Thread(() -> {
            try {
                String messageFromServer;
                while ((messageFromServer = in.readLine()) != null) {
                    String finalMsg = messageFromServer;
                    System.out.println("Message from server: " + finalMsg);
                    
                    Platform.runLater(() -> {
                        // Display incoming message on the left side
                        HBox hBox = new HBox();
                        hBox.setAlignment(Pos.CENTER_LEFT);
                        hBox.setPadding(new Insets(5, 5, 5, 10));

                        Text text = new Text(finalMsg);
                        TextFlow textFlow = new TextFlow(text);
                        textFlow.setStyle("-fx-background-color: rgb(233,233,235); " +
                                "-fx-background-radius:20px;");
                        textFlow.setPadding(new Insets(5, 10, 5, 10));

                        hBox.getChildren().add(textFlow);
                        vbox_messages.getChildren().add(hBox);
                    });
                }
            } catch (IOException e) {
                System.out.println("Error receiving message from server");
                e.printStackTrace();
            } finally {
                closeEverything();
            }
        }).start();
    }

    public void closeEverything() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
            isConnected = false;
            System.out.println("Connection closed");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}