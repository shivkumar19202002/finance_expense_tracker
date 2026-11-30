
package com.finance.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import com.finance.model.Transaction;
import com.finance.util.DBConnection;

public class TransactionDAO {

    private Transaction mapTransaction(ResultSet rs)
            throws SQLException {

        return new Transaction(
                rs.getInt("transaction_id"),
                rs.getString("transaction_type"),
                rs.getString("category"),
                rs.getBigDecimal("amount"),
                rs.getString("description"),
                rs.getDate("transaction_date")
        );
    }


public List<Transaction> getAllTransactions(int userId)
        throws SQLException {

    List<Transaction> transactions = new ArrayList<>();

    String sql = "SELECT * FROM transactions WHERE user_id = ? "
               + "ORDER BY transaction_date DESC";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, userId);

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                transactions.add(mapTransaction(rs));
            }
        }
    }

    return transactions;
}


    public double getTotal(String type, int userId)
            throws SQLException {

        String sql = "SELECT COALESCE(SUM(amount), 0) "
                + "FROM transactions "
                + "WHERE transaction_type = ? AND user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, type);
            ps.setInt(2, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
        }

        return 0.0;
    }

    public boolean addTransaction(Transaction transaction, int userId)
            throws SQLException {

        String sql = "INSERT INTO transactions "
                + "(transaction_type, category, amount, description, "
                + "transaction_date, user_id) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, transaction.getTransactionType());
            ps.setString(2, transaction.getCategory());
            ps.setBigDecimal(3, transaction.getAmount());
            ps.setString(4, transaction.getDescription());
            ps.setDate(5, transaction.getTransactionDate());
            ps.setInt(6, userId);

            return ps.executeUpdate() > 0;
        }
    }

    public Transaction getTransactionById(int id, int userId)
            throws SQLException {

        String sql = "SELECT * FROM transactions "
                + "WHERE transaction_id = ? AND user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.setInt(2, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapTransaction(rs);
                }
            }
        }

        return null;
    }

    public boolean updateTransaction(Transaction transaction, int userId)
            throws SQLException {

        String sql = "UPDATE transactions SET "
                + "transaction_type = ?, category = ?, amount = ?, "
                + "description = ?, transaction_date = ? "
                + "WHERE transaction_id = ? AND user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, transaction.getTransactionType());
            ps.setString(2, transaction.getCategory());
            ps.setBigDecimal(3, transaction.getAmount());
            ps.setString(4, transaction.getDescription());
            ps.setDate(5, transaction.getTransactionDate());
            ps.setInt(6, transaction.getTransactionId());
            ps.setInt(7, userId);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteTransaction(int id, int userId)
            throws SQLException {

        String sql = "DELETE FROM transactions "
                + "WHERE transaction_id = ? AND user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.setInt(2, userId);

            return ps.executeUpdate() > 0;
        }
    }

    public List<Transaction> getFilteredTransactions(
            String type, String fromDate, String toDate, int userId)
            throws SQLException {

        List<Transaction> transactions = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
                "SELECT * FROM transactions WHERE user_id = ?");

        if (type != null && !type.isBlank()
                && !type.equals("ALL")) {
            sql.append(" AND transaction_type = ?");
        }

        if (fromDate != null && !fromDate.isBlank()) {
            sql.append(" AND transaction_date >= ?");
        }

        if (toDate != null && !toDate.isBlank()) {
            sql.append(" AND transaction_date <= ?");
        }

        sql.append(" ORDER BY transaction_date DESC");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(sql.toString())) {

            int index = 1;

            ps.setInt(index++, userId);

            if (type != null && !type.isBlank()
                    && !type.equals("ALL")) {
                ps.setString(index++, type);
            }

            if (fromDate != null && !fromDate.isBlank()) {
                ps.setDate(index++, Date.valueOf(fromDate));
            }

            if (toDate != null && !toDate.isBlank()) {
                ps.setDate(index++, Date.valueOf(toDate));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapTransaction(rs));
                }
            }
        }

        return transactions;
    }

    public double getMonthlyTotal(
            String type, String month, int userId)
            throws SQLException {

        YearMonth yearMonth = YearMonth.parse(month);

        Date startDate = Date.valueOf(yearMonth.atDay(1));
        Date endDate = Date.valueOf(
                yearMonth.plusMonths(1).atDay(1));

        String sql = "SELECT COALESCE(SUM(amount), 0) "
                + "FROM transactions "
                + "WHERE transaction_type = ? "
                + "AND transaction_date >= ? "
                + "AND transaction_date < ? "
                + "AND user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, type);
            ps.setDate(2, startDate);
            ps.setDate(3, endDate);
            ps.setInt(4, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
        }

        return 0.0;
    }

    public List<Transaction> getMonthlyTransactions(
            String month, int userId) throws SQLException {

        YearMonth yearMonth = YearMonth.parse(month);

        Date startDate = Date.valueOf(yearMonth.atDay(1));
        Date endDate = Date.valueOf(
                yearMonth.plusMonths(1).atDay(1));

        List<Transaction> transactions = new ArrayList<>();

        String sql = "SELECT * FROM transactions "
                + "WHERE transaction_date >= ? "
                + "AND transaction_date < ? "
                + "AND user_id = ? "
                + "ORDER BY transaction_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, startDate);
            ps.setDate(2, endDate);
            ps.setInt(3, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapTransaction(rs));
                }
            }
        }

        return transactions;
    }
}
