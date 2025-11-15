package org.arcctg.lab6_oop.object3;

import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Optional;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Object3Application extends Application {
    
    private static final int SOCKET_PORT = 5002;
    
    private double windowX = 800;
    private double windowY = 50;
    private Object3Controller controller;
    private ServerSocket serverSocket;
    
    @Override
    public void init() {
        List<String> args = getParameters().getRaw();
        if (args.size() >= 2) {
            windowX = Double.parseDouble(args.get(0));
            windowY = Double.parseDouble(args.get(1));
        }
    }

    @Override
    public void start(Stage stage) {
        stage.setTitle("Object3 - Сортувальник");

        List<Double> vector = readFromClipboard();

        try {
            Scene scene = createScene(vector);
            stage.setScene(scene);
        } catch (Exception ex) {
            throw new RuntimeException("Не вдалося завантажити Object3View.fxml: " + ex.getMessage(), ex);
        }

        configureStage(stage);

        startSocketServer();
        
        stage.show();
    }

    private Scene createScene(List<Double> vector) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("Object3View.fxml"));
        Parent root = loader.load();
        controller = loader.getController();

        if (vector.isEmpty()) {
            controller.showError("Помилка: Буфер обміну порожній або не містить правильних даних!");
            return new Scene(root, 500, 200);
        } else {
            List<Double> sortedVector = sortVector(vector);
            controller.showSorted(sortedVector);
            return new Scene(root, 700, 400);
        }
    }
    
    private void startSocketServer() {
        Thread serverThread = new Thread(this::runSocketServer);
        serverThread.setDaemon(true);
        serverThread.start();
    }

    private void runSocketServer() {
        try {
            serverSocket = new ServerSocket(SOCKET_PORT);
            System.out.println("Socket-сервер запущено на порту " + SOCKET_PORT);
            acceptClientConnections();
        } catch (IOException e) {
            System.err.println("помилка запуску сервера: " + e.getMessage());
        }
    }

    private void acceptClientConnections() {
        while (true) {
            try (Socket clientSocket = serverSocket.accept();
                 BufferedReader in = new BufferedReader(
                     new InputStreamReader(clientSocket.getInputStream()))) {

                handleClientRequest(in);
            } catch (IOException e) {
                handleConnectionError(e);
            }
        }
    }

    private void handleClientRequest(BufferedReader in) throws IOException {
        String command = in.readLine();
        System.out.println("отримано команду: " + command);

        if ("refresh".equals(command)) {
            Platform.runLater(this::refreshData);
        }
    }

    private void handleConnectionError(IOException e) {
        if (!serverSocket.isClosed()) {
            System.err.println("помилка обробки з'єднання: " + e.getMessage());
        }
    }

    private void refreshData() {
        System.out.println("оновлення даних з буфера обміну...");

        List<Double> vector = readFromClipboardWithRetry(5, 300);
        
        if (!vector.isEmpty()) {
            List<Double> sortedVector = sortVector(vector);
            if (controller != null) {
                controller.showSorted(sortedVector);
            }
            System.out.println("дані успішно оновлено (" + vector.size() + " елементів)");
        } else {
            if (controller != null) {
                controller.showError("Не вдалося прочитати дані з буфера обміну");
            }
            System.err.println("не вдалося прочитати дані з буфера обміну");
        }
    }
    
    private List<Double> readFromClipboardWithRetry(int maxAttempts, long delayMs) {
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                waitBeforeRetry(attempt, delayMs);

                Optional<List<Double>> result = attemptClipboardRead(attempt, maxAttempts);
                if (result.isPresent()) {
                    return result.get();
                }

            } catch (Exception e) {
                handleReadError(e, attempt, maxAttempts);
            }
        }

        logFailedAttempts(maxAttempts);
        return new ArrayList<>();
    }

    private void waitBeforeRetry(int attempt, long delayMs) throws InterruptedException {
        if (attempt > 1) {
            long waitTime = delayMs * attempt;
            System.out.println("пауза " + waitTime + "ms перед спробою #" + attempt);
            Thread.sleep(waitTime);
        }
    }

    private Optional<List<Double>> attemptClipboardRead(int attempt, int maxAttempts) {
        System.out.println("спроба читання з буфера #" + attempt + "/" + maxAttempts);
        List<Double> vector = readFromClipboard();

        if (!vector.isEmpty()) {
            System.out.println("успішно прочитано " + vector.size() + " елементів з буфера");
            return Optional.of(vector);
        } else {
            System.out.println("буфер порожній або недоступний");
            return Optional.empty();
        }
    }

    private void handleReadError(Exception e, int attempt, int maxAttempts) {
        System.err.println("помилка при спробі #" + attempt + ": " + e.getMessage());
        if (attempt == maxAttempts) {
            e.printStackTrace();
        }
    }

    private void logFailedAttempts(int maxAttempts) {
        System.err.println("не вдалося прочитати дані після " + maxAttempts + " спроб");
    }

    private List<Double> sortVector(List<Double> vector) {
        List<Double> sortedVector = new ArrayList<>(vector);
        Collections.sort(sortedVector);
        return sortedVector;
    }

    private void configureStage(Stage stage) {
        stage.setX(windowX);
        stage.setY(windowY);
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
    
    private List<Double> readFromClipboard() {
        List<Double> vector = new ArrayList<>();
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();

        System.out.println("Спроба читання з буфера обміну...");

        if (!clipboard.isDataFlavorAvailable(DataFlavor.stringFlavor)) {
            System.out.println("Буфер обміну не містить текстових даних!");
            return vector;
        }

        return extractDataFromClipboard(clipboard);
    }

    private List<Double> extractDataFromClipboard(Clipboard clipboard) {
        try {
            Transferable transferable = clipboard.getContents(null);
            String data = (String) transferable.getTransferData(DataFlavor.stringFlavor);
            System.out.println("Довжина даних: " + data.length());

            if (!data.trim().isEmpty()) {
                return parseClipboardData(data);
            }
        } catch (UnsupportedFlavorException | IOException e) {
            e.printStackTrace();
        }

        return new ArrayList<>();
    }

    private List<Double> parseClipboardData(String data) {
        List<Double> vector = new ArrayList<>();
        String[] lines = data.split("\n");
        System.out.println("Кількість рядків: " + lines.length);

        for (String line : lines) {
            parseLineToDouble(line).ifPresent(vector::add);
        }

        System.out.println("Успішно прочитано " + vector.size() + " чисел");
        return vector;
    }

    private Optional<Double> parseLineToDouble(String line) {
        line = line.trim();
        if (line.isEmpty()) {
            return Optional.empty();
        }

        try {
            return Optional.of(Double.parseDouble(line));
        } catch (NumberFormatException e) {
            System.err.println("Некоректне число: " + line);
            return Optional.empty();
        }
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}

