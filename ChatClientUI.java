package Level3.Task1;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.Socket;

public class ChatClientUI {

    private BufferedReader reader;
    private PrintWriter writer;
    private String name;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ChatClientUI::new);
    }

    public ChatClientUI() {
        askUsername();
    }

    private void askUsername() {
        JFrame frame = new JFrame("Enter Name");
        JTextField nameField = new JTextField(15);
        JButton ok = new JButton("OK");

        frame.setLayout(new FlowLayout());
        frame.add(new JLabel("Your Name:"));
        frame.add(nameField);
        frame.add(ok);
        frame.setSize(250, 130);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        ok.addActionListener(e -> {
            name = nameField.getText().trim();
            if (!name.isEmpty()) {
                frame.dispose();
                connectToServer();   // IMPORTANT — first connect
                createUI();          // then create chat UI
            }
        });
    }

    private void createUI() {
        JFrame chatFrame = new JFrame("Chat - " + name);
        chatFrame.setSize(450, 550);
        chatFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTextArea chatArea = new JTextArea();
        chatArea.setEditable(false);

        JTextField msgField = new JTextField();
        JButton sendBtn = new JButton("Send");

        sendBtn.addActionListener(e -> {
            String msg = msgField.getText().trim();
            if (!msg.isEmpty()) {
                writer.println(name + ": " + msg);
                msgField.setText("");
            }
        });

        chatFrame.add(new JScrollPane(chatArea), BorderLayout.CENTER);
        chatFrame.add(msgField, BorderLayout.NORTH);
        chatFrame.add(sendBtn, BorderLayout.SOUTH);

        chatFrame.setLocationRelativeTo(null);
        chatFrame.setVisible(true);

        new Thread(() -> {
            try {
                String received;
                while ((received = reader.readLine()) != null) {
                    chatArea.append(received + "\n");
                }
            } catch (IOException ex) {
                chatArea.append("Disconnected from server.\n");
            }
        }).start();
    }

    private void connectToServer() {
        try {
            Socket socket = new Socket("127.0.0.1", 5000);
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            writer = new PrintWriter(socket.getOutputStream(), true);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Unable to connect to server.");
            System.exit(0);
        }
    }
}
