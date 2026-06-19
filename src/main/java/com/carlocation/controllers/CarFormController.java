package com.carlocation.controllers;

import com.carlocation.models.Car;
import com.carlocation.models.CarDAO;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class CarFormController {

    @FXML private Label formTitleLabel, errorLabel;
    @FXML private TextField brandField, modelField, yearField, plateField, rateField;
    @FXML private ComboBox<String> statusCombo;

    private Car car;
    private Runnable onSave;
    private String imagePath;
    private final CarDAO carDAO = new CarDAO();

    @FXML
    public void initialize() {
        statusCombo.getItems().addAll("Disponible", "Indisponible");
        statusCombo.setValue("Disponible");
    }

    public void setCar(Car car) {
        this.car = car;
        if (car != null) {
            formTitleLabel.setText("Modifier la voiture");
            brandField.setText(car.getBrand());
            modelField.setText(car.getModel());
            yearField.setText(String.valueOf(car.getYear()));
            plateField.setText(car.getPlate());
            rateField.setText(String.valueOf(car.getDailyRate()));
            statusCombo.setValue("available".equals(car.getStatus()) ? "Disponible" : "Indisponible");
            imagePath = car.getImagePath();
        } else {
            formTitleLabel.setText("Ajouter une voiture");
        }
    }

    public void setOnSave(Runnable onSave) { this.onSave = onSave; }

    @FXML
    private void handleSave() {
        if (!validate()) return;
        boolean isNew = (car == null);
        if (isNew) car = new Car();
        car.setBrand(brandField.getText().trim());
        car.setModel(modelField.getText().trim());
        car.setYear(Integer.parseInt(yearField.getText().trim()));
        car.setPlate(plateField.getText().trim().toUpperCase());
        car.setDailyRate(Double.parseDouble(rateField.getText().trim()));
        car.setStatus("Disponible".equals(statusCombo.getValue()) ? "available" : "unavailable");
        car.setImagePath(imagePath);
        if (isNew) carDAO.addCar(car); else carDAO.updateCar(car);
        if (onSave != null) onSave.run();
        closeWindow();
    }

    @FXML private void handleCancel() { closeWindow(); }

    private boolean validate() {
        errorLabel.setText("");
        if (brandField.getText().trim().isEmpty()) { errorLabel.setText("La marque est obligatoire."); return false; }
        if (modelField.getText().trim().isEmpty())  { errorLabel.setText("Le modele est obligatoire."); return false; }
        try {
            int y = Integer.parseInt(yearField.getText().trim());
            if (y < 1900 || y > 2100) throw new NumberFormatException();
        } catch (NumberFormatException e) { errorLabel.setText("Annee invalide (ex: 2022)."); return false; }
        if (plateField.getText().trim().isEmpty()) { errorLabel.setText("La plaque est obligatoire."); return false; }
        try {
            double r = Double.parseDouble(rateField.getText().trim());
            if (r < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) { errorLabel.setText("Tarif invalide (ex: 250)."); return false; }
        return true;
    }

    private void closeWindow() { ((Stage) brandField.getScene().getWindow()).close(); }
}
