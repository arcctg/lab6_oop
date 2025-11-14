package org.arcctg.lab6_oop.lab6;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class InputDialogController {

    @FXML private TextField nField;
    @FXML private TextField minField;
    @FXML private TextField maxField;

    @FXML private Label nLabel;
    @FXML private Label minLabel;
    @FXML private Label maxLabel;

    InputParameters buildResult() {
        try {
            int n = Integer.parseInt(nField.getText());
            double min = Double.parseDouble(minField.getText());
            double max = Double.parseDouble(maxField.getText());

            if (n <= 0) throw new IllegalArgumentException("n має бути додатнім числом!");
            if (min >= max) throw new IllegalArgumentException("Min має бути менше Max!");

            return new InputParameters(String.valueOf(n), String.valueOf(min), String.valueOf(max));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некоректний формат даних!");
        }
    }
}