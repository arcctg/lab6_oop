package org.arcctg.lab6_oop.object2;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;

import java.util.List;

public class Object2Controller {

    @FXML private Label titleLabel;
    @FXML private TextArea displayArea;
    @FXML private Label statusLabel;

    public void showVector(List<Double> vector, int n) {
        titleLabel.setText("Object2: Згенерований вектор (" + n + " чисел)");

        setDisplay(vector);

        statusLabel.setText("✓ Дані згенеровано та записано в буфер обміну");
        statusLabel.setStyle("-fx-text-fill: green; -fx-font-size: 12px; -fx-font-family: 'Segoe UI','Arial',sans-serif;");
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
