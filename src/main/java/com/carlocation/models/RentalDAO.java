package com.carlocation.models;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RentalDAO {

    public void addRental(Rental rental) {
        String sql = """
            INSERT INTO rentals (car_id, client_cin, permis_id, payment_method, start_date, end_date)
            VALUES (?,?,?,?,?,?)
            """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, rental.getCarId());
            ps.setString(2, rental.getClientCin());
            ps.setString(3, rental.getPermisId());
            ps.setString(4, rental.getPaymentMethod());
            ps.setString(5, rental.getStartDate().toString());
            ps.setString(6, rental.getEndDate().toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Rental getActiveRentalByCarId(int carId) {
        String sql = """
            SELECT * FROM rentals
            WHERE car_id = ? AND actual_return_date IS NULL
            ORDER BY id DESC LIMIT 1
            """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, carId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void updateRental(Rental rental) {
        String sql = """
            UPDATE rentals
            SET client_cin=?, permis_id=?, payment_method=?, start_date=?, end_date=?, actual_return_date=?
            WHERE id=?
            """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rental.getClientCin());
            ps.setString(2, rental.getPermisId());
            ps.setString(3, rental.getPaymentMethod());
            ps.setString(4, rental.getStartDate().toString());
            ps.setString(5, rental.getEndDate().toString());
            ps.setString(6, rental.getActualReturnDate() != null ? rental.getActualReturnDate().toString() : null);
            ps.setInt(7, rental.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Rental> getAllRentals() {
        List<Rental> list = new ArrayList<>();
        String sql = "SELECT * FROM rentals ORDER BY id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private Rental map(ResultSet rs) throws SQLException {
        Rental r = new Rental();
        r.setId(rs.getInt("id"));
        r.setCarId(rs.getInt("car_id"));
        r.setClientCin(rs.getString("client_cin"));
        r.setPermisId(rs.getString("permis_id"));
        r.setPaymentMethod(rs.getString("payment_method"));
        r.setStartDate(LocalDate.parse(rs.getString("start_date")));
        r.setEndDate(LocalDate.parse(rs.getString("end_date")));
        String ret = rs.getString("actual_return_date");
        if (ret != null) r.setActualReturnDate(LocalDate.parse(ret));
        return r;
    }
}
