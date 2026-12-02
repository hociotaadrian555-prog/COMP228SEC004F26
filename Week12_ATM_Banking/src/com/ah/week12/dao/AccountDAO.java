
package com.ah.week12.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.ah.week12.model.AccountClass;

public class AccountDAO {

    public AccountClass getAccount(String accountNumber) {

        String sql = "SELECT * FROM accounts WHERE account_number = ?";

        try (Connection connection = DatabaseConnections.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, accountNumber);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return new AccountClass(
                            result.getInt("account_id"),
                            result.getString("account_number"),
                            result.getString("customer_name"),
                            result.getBigDecimal("balance")
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public AccountClass getAccountById(int accountId) {

        String sql = "SELECT * FROM accounts WHERE account_id = ?";

        try (Connection connection = DatabaseConnections.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, accountId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return new AccountClass(
                            result.getInt("account_id"),
                            result.getString("account_number"),
                            result.getString("customer_name"),
                            result.getBigDecimal("balance")
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean updateBalance(int accountId, BigDecimal newBalance) {

        String sql = "UPDATE accounts SET balance = ? WHERE account_id = ?";

        try (Connection connection = DatabaseConnections.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setBigDecimal(1, newBalance);
            statement.setInt(2, accountId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
