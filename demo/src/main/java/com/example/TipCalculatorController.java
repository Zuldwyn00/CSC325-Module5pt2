package com.example;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;

public class TipCalculatorController {

    private static final NumberFormat currency = NumberFormat.getCurrencyInstance();
    private static final NumberFormat percent = NumberFormat.getPercentInstance();

    @FXML private TextField amountTextField;
    @FXML private Label tipPercentageLabel;
    @FXML private Slider tipPercentageSlider;
    @FXML private TextField tipTextField;
    @FXML private TextField totalTextField;

    public void initialize() {
        currency.setRoundingMode(RoundingMode.HALF_UP);

        // Property binding: label always reflects the current slider value as a formatted percentage
        tipPercentageLabel.textProperty().bind(
            Bindings.createStringBinding(
                () -> percent.format(tipPercentageSlider.getValue() / 100.0),
                tipPercentageSlider.valueProperty()
            )
        );

        // Property listener: recalculate whenever the bill amount text changes
        amountTextField.textProperty().addListener(
            (observable, oldValue, newValue) -> calculateTip()
        );

        // Property listener: recalculate whenever the custom tip percentage changes
        tipPercentageSlider.valueProperty().addListener(
            (observable, oldValue, newValue) -> calculateTip()
        );
    }

    private void calculateTip() {
        try {
            BigDecimal amount = new BigDecimal(amountTextField.getText());
            BigDecimal tipPercentage = BigDecimal.valueOf(tipPercentageSlider.getValue() / 100.0);
            BigDecimal tip = amount.multiply(tipPercentage);
            BigDecimal total = amount.add(tip);

            tipTextField.setText(currency.format(tip));
            totalTextField.setText(currency.format(total));
        } catch (NumberFormatException ex) {
            // Clear outputs silently when the amount field is not yet a valid number
            tipTextField.setText("");
            totalTextField.setText("");
        }
    }
}
