package org.arcctg.lab6_oop.object3;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;

import java.util.List;

public class Object3Controller {

    @FXML private Label titleLabel;
    @FXML private TextArea displayArea;
    @FXML private Label statusLabel;

    public void showSorted(List<Double> sortedVector) {
        titleLabel.setText("Object3: Відсортований вектор (" + sortedVector.size() + " чисел)");
        setDisplay(sortedVector);
        statusLabel.setText("✓ Дані зчитано з буфера обміну та відсортовано");
        statusLabel.setStyle("-fx-text-fill: green; -fx-font-size: 12px; -fx-font-family: 'Segoe UI','Arial',sans-serif;");
    }

    public void showError(String message) {
        titleLabel.setText(message);
        displayArea.setText("");
        statusLabel.setText(message);
        statusLabel.setStyle("-fx-text-fill: red; -fx-font-size: 14px; -fx-font-family: 'Segoe UI','Arial',sans-serif;");
    }

    private void setDisplay(List<Double> vector) {
        StringBuilder sb = new StringBuilder();
        int columns = 5;
        for (int i = 0; i < vector.size(); i++) {
            sb.append(String.format("%10.4f", vector.get(i)));
            if ((i + 1) % columns == 0) sb.append("\n"); else sb.append("  ");
        }
        if (vector.size() % columns != 0) sb.append("\n");
        displayArea.setText(sb.toString());
    }
}
