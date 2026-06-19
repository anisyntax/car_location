package com.carlocation.controllers;

import com.carlocation.models.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class RentalFormController {

    @FXML private Label formTitleLabel, carInfoLabel, endDateLabel, returnedLabel, errorLabel;
    @FXML private TextField cinField, permisField;
    @FXML private ComboBox<String> paymentCombo;
    @FXML private DatePicker startDatePicker;
    @FXML private Spinner<Integer> durationSpinner;
    @FXML private Button returnNowBtn;

    private Car car;
    private Rental rental;
    private Runnable onSave;
    private final CarDAO carDAO = new CarDAO();
    private final RentalDAO rentalDAO = new RentalDAO();

    @FXML
    public void initialize() {
        paymentCombo.getItems().addAll("Espèces", "Carte bancaire", "Virement bancaire");
        paymentCombo.setValue("Espèces");
        startDatePicker.setValue(LocalDate.now());
        durationSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 365, 3));
        durationSpinner.setEditable(true);
        startDatePicker.valueProperty().addListener((obs, o, n) -> updateEndDate());
        durationSpinner.valueProperty().addListener((obs, o, n) -> updateEndDate());
        updateEndDate();
    }

    public void setCar(Car car) {
        this.car = car;
        carInfoLabel.setText(car.getBrand() + " " + car.getModel()
            + "  |  " + car.getPlate() + "  |  " + String.format("%.0f MAD/jour", car.getDailyRate()));
    }

    public void setRental(Rental rental) {
        this.rental = rental;
        boolean editing = (rental != null);
        returnNowBtn.setVisible(editing);
        returnedLabel.setVisible(editing);
        if (!editing) { formTitleLabel.setText("Louer la voiture"); return; }

        formTitleLabel.setText("Modifier la location");
        cinField.setText(rental.getClientCin());
        permisField.setText(rental.getPermisId());
        paymentCombo.setValue(rental.getPaymentMethod());
        startDatePicker.setValue(rental.getStartDate());
        durationSpinner.getValueFactory().setValue(
            (int) Math.max(1, ChronoUnit.DAYS.between(rental.getStartDate(), rental.getEndDate())));
        boolean returned = rental.getActualReturnDate() != null;
        returnedLabel.setText(returned ? "Retourne le : " + rental.getActualReturnDate() : "");
        returnNowBtn.setDisable(returned);
    }

    public void setOnSave(Runnable onSave) { this.onSave = onSave; }

    @FXML
    private void handleSave() {
        if (!validate()) return;
        LocalDate start = startDatePicker.getValue();
        LocalDate end   = start.plusDays(durationSpinner.getValue());
        boolean isNew = (rental == null);
        if (isNew) rental = new Rental();
        rental.setClientCin(cinField.getText().trim());
        rental.setPermisId(permisField.getText().trim());
        rental.setPaymentMethod(paymentCombo.getValue());
        rental.setStartDate(start);
        rental.setEndDate(end);
        if (isNew) { rental.setCarId(car.getId()); rentalDAO.addRental(rental); carDAO.updateStatus(car.getId(), "rented"); }
        else rentalDAO.updateRental(rental);
        if (onSave != null) onSave.run();
        closeWindow();
    }

    @FXML
    private void handleReturnNow() {
        rental.setActualReturnDate(LocalDate.now());
        rentalDAO.updateRental(rental);
        carDAO.updateStatus(car.getId(), "available");
        if (onSave != null) onSave.run();
        closeWindow();
    }

    @FXML private void handleCancel() { closeWindow(); }

    private void updateEndDate() {
        LocalDate start = startDatePicker.getValue();
        if (start != null && durationSpinner.getValue() != null)
            endDateLabel.setText("Date de retour : " + start.plusDays(durationSpinner.getValue()));
    }

    private boolean validate() {
        errorLabel.setText("");
        if (cinField.getText().trim().isEmpty())    { errorLabel.setText("La Carte Nationale est obligatoire."); return false; }
        if (permisField.getText().trim().isEmpty()) { errorLabel.setText("Le permis est obligatoire."); return false; }
        if (startDatePicker.getValue() == null)     { errorLabel.setText("La date de debut est obligatoire."); return false; }
        return true;
    }

    private void closeWindow() { ((Stage) cinField.getScene().getWindow()).close(); }
}
