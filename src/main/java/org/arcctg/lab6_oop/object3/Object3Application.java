package org.arcctg.lab6_oop.object3;

import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.IOException;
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
    
    private double windowX = 800;
    private double windowY = 50;
    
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
        stage.show();
    }

    private Scene createScene(List<Double> vector) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("Object3View.fxml"));
        Parent root = loader.load();
        Object3Controller controller = loader.getController();

        if (vector.isEmpty()) {
            controller.showError("Помилка: Буфер обміну порожній або не містить правильних даних!");
            return new Scene(root, 500, 200);
        } else {
            List<Double> sortedVector = sortVector(vector);
            controller.showSorted(sortedVector);
            return new Scene(root, 700, 400);
        }
    }

    private List<Double> sortVector(List<Double> vector) {
        List<Double> sortedVector = new ArrayList<>(vector);
        Collections.sort(sortedVector);
        return sortedVector;
    }

    private void configureStage(Stage stage) {
        stage.setX(windowX);
        stage.setY(windowY);
        stage.setOnCloseRequest(e -> Platform.exit());
    }
    
    private List<Double> readFromClipboard() {
        List<Double> vector = new ArrayList<>();
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();

        System.out.println("Спроба читання з буфера обміну...");

        if (clipboard.isDataFlavorAvailable(DataFlavor.stringFlavor)) {
            try {
                Transferable transferable = clipboard.getContents(null);

                String data = (String) transferable.getTransferData(DataFlavor.stringFlavor);
                System.out.println("Довжина даних: " + data.length());

                if (!data.trim().isEmpty()) {
                    vector = parseClipboardData(data);
                }

            } catch (UnsupportedFlavorException | IOException e) {
                e.printStackTrace();
            }
        } else {
            System.out.println("Буфер обміну не містить текстових даних!");
        }

        return vector;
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

