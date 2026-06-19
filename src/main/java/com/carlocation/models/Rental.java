package com.carlocation.models;

import java.time.LocalDate;

public class Rental {

    private int id;
    private int carId;
    private String clientCin;
    private String permisId;
    private String paymentMethod;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate actualReturnDate;

    public Rental() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCarId() { return carId; }
    public void setCarId(int carId) { this.carId = carId; }
    public String getClientCin() { return clientCin; }
    public void setClientCin(String clientCin) { this.clientCin = clientCin; }
    public String getPermisId() { return permisId; }
    public void setPermisId(String permisId) { this.permisId = permisId; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public LocalDate getActualReturnDate() { return actualReturnDate; }
    public void setActualReturnDate(LocalDate actualReturnDate) { this.actualReturnDate = actualReturnDate; }
}
