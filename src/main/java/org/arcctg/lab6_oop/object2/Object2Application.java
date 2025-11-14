package org.arcctg.lab6_oop.object2;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Object2Application extends Application {
    
    private int n;
    private double min;
    private double max;
    private double windowX = 50;
    private double windowY = 50;
    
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

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Object2View.fxml"));
            Parent root = loader.load();
            Object2Controller controller = loader.getController();
            controller.showVector(vector, n);

            Scene scene = new Scene(root, 700, 400);
            stage.setScene(scene);
        } catch (Exception ex) {
            throw new RuntimeException("Не вдалося завантажити Object2View.fxml: " + ex.getMessage(), ex);
        }

        stage.setX(windowX);
        stage.setY(windowY);

        stage.setOnCloseRequest(e -> Platform.exit());
        stage.show();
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
        Clipboard clipboard = Clipboard.getSystemClipboard();
        ClipboardContent content = new ClipboardContent();

        StringBuilder sb = new StringBuilder();
        for (Double value : vector) {
            sb.append(value).append("\n");
        }
        
        content.putString(sb.toString());
        clipboard.setContent(content);

        System.out.println("Записано в буфер обміну " + vector.size() + " чисел");
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}

