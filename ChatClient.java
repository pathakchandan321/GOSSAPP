package Level3.Task1;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class ChatClient {

        public static void main(String[] args) {

            Scanner sc = new Scanner(System.in);

            System.out.print("Enter your name: ");
            String name = sc.nextLine();

            try (Socket socket = new Socket("localhost", 5000)) {

                BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);

                // Thread to continuously read messages from server
                new Thread(() -> {
                    try {
                        String msg;
                        while ((msg = reader.readLine()) != null) {
                            System.out.println(msg);
                        }
                    } catch (Exception e) {
                        System.out.println("Disconnected from server.");
                    }
                }).start();

                // Sending messages
                while (true) {
                    String message = sc.nextLine();
                    writer.println(name + ": " + message);
                }

            } catch (IOException e) {
                System.out.println("Error connecting to server: " + e.getMessage());
            }
        }
    }

