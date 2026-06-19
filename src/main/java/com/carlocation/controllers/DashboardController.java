package com.carlocation.controllers;

import com.carlocation.models.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class DashboardController {

    @FXML private FlowPane carsContainer;
    @FXML private Label totalCarsLabel, availableCarsLabel, rentedCarsLabel, unavailableCarsLabel;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> filterCombo;

    private final CarDAO carDAO = new CarDAO();
    private final RentalDAO rentalDAO = new RentalDAO();
    private List<Car> allCars = new ArrayList<>();

    @FXML
    public void initialize() {
        filterCombo.getItems().addAll("Tous les statuts", "Disponible", "Loué", "Indisponible");
        filterCombo.setValue("Tous les statuts");
        loadCars();
    }

    public void loadCars() {
        allCars = carDAO.getAllCars();
        int avail = 0, rented = 0, unavail = 0;
        for (Car c : allCars) {
            if ("available".equals(c.getStatus()))    avail++;
            else if ("rented".equals(c.getStatus())) rented++;
            else                                     unavail++;
        }
        totalCarsLabel.setText(String.valueOf(allCars.size()));
        availableCarsLabel.setText(String.valueOf(avail));
        rentedCarsLabel.setText(String.valueOf(rented));
        unavailableCarsLabel.setText(String.valueOf(unavail));
        applyFilters();
    }

    @FXML private void handleSearch() { applyFilters(); }

    private void applyFilters() {
        String query  = searchField.getText().trim().toLowerCase();
        String filter = filterCombo.getValue();
        carsContainer.getChildren().clear();
        for (Car car : allCars) {
            boolean matchSearch = query.isEmpty()
                || car.getBrand().toLowerCase().contains(query)
                || car.getModel().toLowerCase().contains(query)
                || car.getPlate().toLowerCase().contains(query);
            boolean matchFilter =
                "Tous les statuts".equals(filter)
                || ("Disponible".equals(filter)   && "available".equals(car.getStatus()))
                || ("Loué".equals(filter)         && "rented".equals(car.getStatus()))
                || ("Indisponible".equals(filter) && "unavailable".equals(car.getStatus()));
            if (matchSearch && matchFilter) {
                Rental r = rentalDAO.getActiveRentalByCarId(car.getId());
                carsContainer.getChildren().add(buildCard(car, r));
            }
        }
        if (carsContainer.getChildren().isEmpty())
            carsContainer.getChildren().add(new Label("Aucune voiture trouvée."));
    }

    private VBox buildCard(Car car, Rental rental) {
        String status = car.getStatus();
        String statusText;
        if ("available".equals(status)) {
            statusText = "[DISPONIBLE]";
        } else if ("rented".equals(status) && rental != null) {
            long d = ChronoUnit.DAYS.between(LocalDate.now(), rental.getEndDate());
            statusText = d < 0 ? "[EN RETARD]" : "[LOUE - " + d + "j restants]";
        } else {
            statusText = "[INDISPONIBLE]";
        }

        Button editBtn   = new Button("Modifier");
        Button deleteBtn = new Button("Supprimer");
        Button actionBtn;
        editBtn.setOnAction(e -> openCarForm(car));
        deleteBtn.setOnAction(e -> confirmDelete(car));
        if ("available".equals(status)) {
            actionBtn = new Button("Louer");
            actionBtn.setOnAction(e -> openRentalForm(car, null));
        } else if ("rented".equals(status)) {
            actionBtn = new Button("Modifier location");
            actionBtn.setOnAction(e -> openRentalForm(car, rental));
        } else {
            actionBtn = new Button("Marquer disponible");
            actionBtn.setOnAction(e -> { carDAO.updateStatus(car.getId(), "available"); loadCars(); });
        }

        VBox card = new VBox(4,
            new Label(car.getBrand() + " " + car.getModel()),
            new Label(statusText),
            new Label("Annee: " + car.getYear() + "  |  Plaque: " + car.getPlate()),
            new Label(String.format("%.0f MAD/jour", car.getDailyRate())),
            new HBox(6, editBtn, actionBtn, deleteBtn)
        );
        card.setStyle("-fx-border-color: #aaaaaa; -fx-border-width: 1; -fx-padding: 8;");
        card.setPrefWidth(270);
        return card;
    }

    @FXML private void openAddCarForm() { openCarForm(null); }

    private void openCarForm(Car car) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/carlocation/views/car_form.fxml"));
            Parent root = loader.load();
            CarFormController ctrl = loader.getController();
            ctrl.setCar(car);
            ctrl.setOnSave(() -> loadCars());
            showStage(root, car == null ? "Ajouter une voiture" : "Modifier la voiture");
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void openRentalForm(Car car, Rental rental) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/carlocation/views/rental_form.fxml"));
            Parent root = loader.load();
            RentalFormController ctrl = loader.getController();
            ctrl.setCar(car);
            ctrl.setRental(rental);
            ctrl.setOnSave(() -> loadCars());
            showStage(root, rental == null ? "Louer une voiture" : "Modifier la location");
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void showStage(Parent root, String title) {
        Stage stage = new Stage();
        stage.setTitle(title);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setScene(new Scene(root));
        stage.show();
    }

    private void confirmDelete(Car car) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
            "Supprimer " + car.getBrand() + " " + car.getModel() + " ?");
        alert.setHeaderText(null);
        if (alert.showAndWait().orElse(null) == ButtonType.OK) {
            carDAO.deleteCar(car.getId());
            loadCars();
        }
    }
}
