
package com.ah.week12.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.ah.week12.model.BankTransaction;

public class TransactionDAO {

    public boolean saveTransaction(BankTransaction transaction) {

        String sql = "INSERT INTO transactions "
                + "(account_id, transaction_type, amount, transaction_date) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnections.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, transaction.getAccountId());
            statement.setString(2, transaction.getTransactionType());
            statement.setBigDecimal(3, transaction.getAmount());
            statement.setTimestamp(
                    4,
                    java.sql.Timestamp.valueOf(transaction.getTransactionDate())
            );

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<BankTransaction> getTransactions(int accountId) {

        List<BankTransaction> transactions = new ArrayList<>();

        String sql = "SELECT * FROM transactions "
                + "WHERE account_id = ? ORDER BY transaction_date DESC";

        try (Connection connection = DatabaseConnections.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, accountId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    transactions.add(new BankTransaction(
                            result.getInt("transaction_id"),
                            result.getInt("account_id"),
                            result.getString("transaction_type"),
                            result.getBigDecimal("amount"),
                            result.getTimestamp("transaction_date").toLocalDateTime()
                    ));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return transactions;
    }
}
