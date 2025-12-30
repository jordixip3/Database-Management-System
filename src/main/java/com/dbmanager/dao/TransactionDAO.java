package com.dbmanager.dao;

import com.dbmanager.model.Transaction;
import com.dbmanager.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    public List<Transaction> findAll() throws SQLException {
        String sql = "SELECT t.*, p.name as product_name, pr.name as provider_name, " +
                "r.name as reseller_name, u.username as created_by_username " +
                "FROM transactions t " +
                "LEFT JOIN products p ON t.product_id = p.id " +
                "LEFT JOIN providers pr ON t.provider_id = pr.id " +
                "LEFT JOIN resellers r ON t.reseller_id = r.id " +
                "LEFT JOIN users u ON t.created_by = u.id " +
                "ORDER BY t.transaction_date DESC";

        List<Transaction> transactions = new ArrayList<>();

        try (Connection conn = DatabaseManager.getInstance().getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                transactions.add(mapResultSetToTransaction(rs));
            }
        }
        return transactions;
    }

    public List<Transaction> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) throws SQLException {
        String sql = "SELECT t.*, p.name as product_name, pr.name as provider_name, " +
                "r.name as reseller_name, u.username as created_by_username " +
                "FROM transactions t " +
                "LEFT JOIN products p ON t.product_id = p.id " +
                "LEFT JOIN providers pr ON t.provider_id = pr.id " +
                "LEFT JOIN resellers r ON t.reseller_id = r.id " +
                "LEFT JOIN users u ON t.created_by = u.id " +
                "WHERE t.transaction_date BETWEEN ? AND ? " +
                "ORDER BY t.transaction_date DESC";

        List<Transaction> transactions = new ArrayList<>();

        try (Connection conn = DatabaseManager.getInstance().getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setTimestamp(1, Timestamp.valueOf(startDate));
            stmt.setTimestamp(2, Timestamp.valueOf(endDate));

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                transactions.add(mapResultSetToTransaction(rs));
            }
        }
        return transactions;
    }

    public Transaction create(Transaction transaction) throws SQLException {
        String sql = "INSERT INTO transactions (transaction_type, product_id, quantity, unit_price, " +
                "total_amount, provider_id, reseller_id, transaction_date, status, notes, created_by) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.getInstance().getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, transaction.getTransactionType().name());
            stmt.setLong(2, transaction.getProductId());
            stmt.setInt(3, transaction.getQuantity());
            stmt.setDouble(4, transaction.getUnitPrice());
            stmt.setDouble(5, transaction.getTotalAmount());

            if (transaction.getProviderId() != null) {
                stmt.setLong(6, transaction.getProviderId());
            } else {
                stmt.setNull(6, Types.INTEGER);
            }

            if (transaction.getResellerId() != null) {
                stmt.setLong(7, transaction.getResellerId());
            } else {
                stmt.setNull(7, Types.INTEGER);
            }

            stmt.setTimestamp(8, Timestamp.valueOf(transaction.getTransactionDate()));
            stmt.setString(9, transaction.getStatus().name());
            stmt.setString(10, transaction.getNotes());

            if (transaction.getCreatedBy() != null) {
                stmt.setLong(11, transaction.getCreatedBy());
            } else {
                stmt.setNull(11, Types.INTEGER);
            }

            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                transaction.setId(rs.getLong(1));
            }

            return transaction;
        }
    }

    public void update(Transaction transaction) throws SQLException {
        String sql = "UPDATE transactions SET transaction_type = ?, product_id = ?, quantity = ?, " +
                "unit_price = ?, total_amount = ?, provider_id = ?, reseller_id = ?, " +
                "transaction_date = ?, status = ?, notes = ?, updated_at = CURRENT_TIMESTAMP " +
                "WHERE id = ?";

        try (Connection conn = DatabaseManager.getInstance().getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, transaction.getTransactionType().name());
            stmt.setLong(2, transaction.getProductId());
            stmt.setInt(3, transaction.getQuantity());
            stmt.setDouble(4, transaction.getUnitPrice());
            stmt.setDouble(5, transaction.getTotalAmount());

            if (transaction.getProviderId() != null) {
                stmt.setLong(6, transaction.getProviderId());
            } else {
                stmt.setNull(6, Types.INTEGER);
            }

            if (transaction.getResellerId() != null) {
                stmt.setLong(7, transaction.getResellerId());
            } else {
                stmt.setNull(7, Types.INTEGER);
            }

            stmt.setTimestamp(8, Timestamp.valueOf(transaction.getTransactionDate()));
            stmt.setString(9, transaction.getStatus().name());
            stmt.setString(10, transaction.getNotes());
            stmt.setLong(11, transaction.getId());

            stmt.executeUpdate();
        }
    }

    public void delete(Long id) throws SQLException {
        String sql = "DELETE FROM transactions WHERE id = ?";

        try (Connection conn = DatabaseManager.getInstance().getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            stmt.executeUpdate();
        }
    }

    private Transaction mapResultSetToTransaction(ResultSet rs) throws SQLException {
        Transaction transaction = new Transaction();
        transaction.setId(rs.getLong("id"));
        transaction.setTransactionType(Transaction.TransactionType.valueOf(rs.getString("transaction_type")));
        transaction.setProductId(rs.getLong("product_id"));
        transaction.setProductName(rs.getString("product_name"));
        transaction.setQuantity(rs.getInt("quantity"));
        transaction.setUnitPrice(rs.getDouble("unit_price"));
        transaction.setTotalAmount(rs.getDouble("total_amount"));

        long providerId = rs.getLong("provider_id");
        if (!rs.wasNull()) {
            transaction.setProviderId(providerId);
            transaction.setProviderName(rs.getString("provider_name"));
        }

        long resellerId = rs.getLong("reseller_id");
        if (!rs.wasNull()) {
            transaction.setResellerId(resellerId);
            transaction.setResellerName(rs.getString("reseller_name"));
        }

        Timestamp transactionDate = rs.getTimestamp("transaction_date");
        if (transactionDate != null) {
            transaction.setTransactionDate(transactionDate.toLocalDateTime());
        }

        transaction.setStatus(Transaction.TransactionStatus.valueOf(rs.getString("status")));
        transaction.setNotes(rs.getString("notes"));

        long createdBy = rs.getLong("created_by");
        if (!rs.wasNull()) {
            transaction.setCreatedBy(createdBy);
            transaction.setCreatedByUsername(rs.getString("created_by_username"));
        }

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            transaction.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            transaction.setUpdatedAt(updatedAt.toLocalDateTime());
        }

        return transaction;
    }
}
