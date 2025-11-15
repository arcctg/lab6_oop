package org.arcctg.lab6_oop.object2;

import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Object2Application extends Application {
    
    private static final int SOCKET_PORT = 5001;
    
    private int n;
    private double min;
    private double max;
    private double windowX = 50;
    private double windowY = 50;
    private Object2Controller controller;
    private ServerSocket serverSocket;
    
    @Override
    public void init() {
        List<String> args = getParameters().getRaw();

        if (args.size() >= 3) {
            n = Integer.parseInt(args.get(0));
            min = Double.parseDouble(args.get(1));
            max = Double.parseDouble(args.get(2));
            if (args.size() >= 5) {
                windowX = Double.parseDouble(args.get(3));
                windowY = Double.parseDouble(args.get(4));
            }
        }
    }
    
    @Override
    public void start(Stage stage) {
        stage.setTitle("Object2 - Генератор вектору");

        List<Double> vector = generateVector();
        writeToClipboard(vector);

        loadAndDisplayUI(stage, vector);
        configureStagePosition(stage);
        configureStageCloseBehavior(stage);

        startSocketServer();

        stage.show();
    }

    private void loadAndDisplayUI(Stage stage, List<Double> vector) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Object2View.fxml"));
            Parent root = loader.load();
            controller = loader.getController();
            controller.showVector(vector, n);

            Scene scene = new Scene(root, 700, 400);
            stage.setScene(scene);
        } catch (Exception ex) {
            throw new RuntimeException("Не вдалося завантажити Object2View.fxml: " + ex.getMessage(), ex);
        }
    }
    
    private void startSocketServer() {
        Thread serverThread = new Thread(() -> {
            try {
                serverSocket = new ServerSocket(SOCKET_PORT);
                System.out.println("Object2: Socket-сервер запущено на порту " + SOCKET_PORT);
                
                while (true) {
                    try (Socket clientSocket = serverSocket.accept();
                         BufferedReader in = new BufferedReader(
                             new InputStreamReader(clientSocket.getInputStream()))) {
                        
                        String data = in.readLine();
                        System.out.println("Object2: отримано дані: " + data);
                        
                        if (data != null && !data.isEmpty()) {
                            Platform.runLater(() -> processReceivedData(data));
                        }
                    } catch (IOException e) {
                        if (!serverSocket.isClosed()) {
                            System.err.println("Object2: помилка обробки з'єднання: " + e.getMessage());
                        }
                    }
                }
            } catch (IOException e) {
                System.err.println("Object2: помилка запуску сервера: " + e.getMessage());
            }
        });
        serverThread.setDaemon(true);
        serverThread.start();
    }
    
    private void processReceivedData(String data) {
        String[] parts = data.split(";");
        if (parts.length == 3) {
            try {
                this.n = Integer.parseInt(parts[0]);
                this.min = Double.parseDouble(parts[1]);
                this.max = Double.parseDouble(parts[2]);
                
                List<Double> vector = generateVector();
                writeToClipboard(vector);
                
                if (controller != null) {
                    controller.showVector(vector, n);
                }
                
                System.out.println("Object2: вектор оновлено з новими параметрами");
            } catch (NumberFormatException e) {
                System.err.println("Object2: помилка парсингу даних: " + data);
            }
        }
    }

    private void configureStagePosition(Stage stage) {
        stage.setX(windowX);
        stage.setY(windowY);
    }

    private void configureStageCloseBehavior(Stage stage) {
        stage.setOnCloseRequest(e -> {
            try {
                if (serverSocket != null && !serverSocket.isClosed()) {
                    serverSocket.close();
                }
            } catch (IOException ex) {
                System.err.println("Помилка закриття сервера: " + ex.getMessage());
            }
            Platform.exit();
        });
    }
    
    private List<Double> generateVector() {
        List<Double> vector = new ArrayList<>();
        Random random = new Random();
        
        for (int i = 0; i < n; i++) {
            double value = random.nextDouble(min, max);
            vector.add(value);
        }
        
        return vector;
    }
    
    private void writeToClipboard(List<Double> vector) {
        String vectorText = formatVectorAsText(vector);
        copyToClipboard(vectorText);
        System.out.println("Записано в буфер обміну " + vector.size() + " чисел");
    }

    private String formatVectorAsText(List<Double> vector) {
        StringBuilder sb = new StringBuilder();
        for (Double value : vector) {
            sb.append(value).append("\n");
        }
        return sb.toString();
    }

    private void copyToClipboard(String text) {
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        StringSelection selection = new StringSelection(text);
        clipboard.setContents(selection, null);
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}

