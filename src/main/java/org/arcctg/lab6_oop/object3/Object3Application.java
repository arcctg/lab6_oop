package org.arcctg.lab6_oop.object3;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.Clipboard;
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
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Object3View.fxml"));
            Parent root = loader.load();
            Object3Controller controller = loader.getController();

            if (vector.isEmpty()) {
                controller.showError("Помилка: Буфер обміну порожній або не містить правильних даних!");
                Scene scene = new Scene(root, 500, 200);
                stage.setScene(scene);
            } else {
                List<Double> sortedVector = new ArrayList<>(vector);
                Collections.sort(sortedVector);
                controller.showSorted(sortedVector);
                Scene scene = new Scene(root, 700, 400);
                stage.setScene(scene);
            }
        } catch (Exception ex) {
            throw new RuntimeException("Не вдалося завантажити Object3View.fxml: " + ex.getMessage(), ex);
        }

        stage.setX(windowX);
        stage.setY(windowY);

        stage.setOnCloseRequest(e -> Platform.exit());
        stage.show();
    }
    
    private List<Double> readFromClipboard() {
        List<Double> vector = new ArrayList<>();
        Clipboard clipboard = Clipboard.getSystemClipboard();
        
        System.out.println("Спроба читання з буфера обміну...");
        
        if (clipboard.hasString()) {
            String data = clipboard.getString();
            System.out.println("Довжина даних: " + (data != null ? data.length() : 0));
            
            if (data != null && !data.trim().isEmpty()) {
                // Парсинг рядків: кожне число з нового рядка
                String[] lines = data.split("\n");
                System.out.println("Кількість рядків: " + lines.length);
                
                for (String line : lines) {
                    line = line.trim();
                    if (!line.isEmpty()) {
                        try {
                            double value = Double.parseDouble(line);
                            vector.add(value);
                        } catch (NumberFormatException e) {
                            // Ігноруємо некоректні рядки
                            System.err.println("Некоректне число: " + line);
                        }
                    }
                }
                System.out.println("Успішно прочитано " + vector.size() + " чисел");
            }
        } else {
            System.out.println("Буфер обміну не містить текстових даних!");
        }
        
        return vector;
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}

