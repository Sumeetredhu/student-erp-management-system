package com.example.data;

import com.example.domain.SettingGetSet;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages all database operations for the 'settings' table.
 */
public class SettingDBCon {

    /**
     * Fetches a single setting by its key.
     */
    public SettingGetSet getSettingByKey(String key) throws SQLException {
        String sql = "SELECT * FROM settings WHERE key_data = ?";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, key);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new SettingGetSet(
                        rs.getString("setting_id"),
                        rs.getString("key_data"),
                        rs.getString("value_data")
                );
            }
        }
        return null;
    }

    /**
     * Updates a setting's value based on its key.
     */
    public boolean updateSettingByKey(String key, String value) throws SQLException {
        String sql = "UPDATE settings SET value_data = ? WHERE key_data = ?";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, value);
            stmt.setString(2, key);
            int rowsUpdated = stmt.executeUpdate();
            return rowsUpdated > 0;
        }
    }

    /**
     * Fetches all settings from the database.
     */
    public List<SettingGetSet> getAllSettings() throws SQLException {
        List<SettingGetSet> settings = new ArrayList<>();
        String sql = "SELECT * FROM settings";

        try (Connection conn = DbHelpingService.getErpConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                SettingGetSet s = new SettingGetSet(
                        rs.getString("setting_id"),
                        rs.getString("key_data"),
                        rs.getString("value_data")
                );
                settings.add(s);
            }
        }
        return settings;
    }

    /**
     * Adds a new setting to the database.
     */
    public void addSetting(SettingGetSet setting) throws SQLException {
        String sql = "INSERT INTO settings(setting_id, key_data, value_data) VALUES (?, ?, ?)";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, setting.getSettingId());
            stmt.setString(2, setting.getKey());
            stmt.setString(3, setting.getValue());
            stmt.executeUpdate();
        }
    }

    /**
     * Updates an existing setting by its ID.
     */
    public boolean updateSetting(SettingGetSet setting) throws SQLException {
        String sql = "UPDATE settings SET key_data=?, value_data=? WHERE setting_id=?";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, setting.getKey());
            stmt.setString(2, setting.getValue());
            stmt.setString(3, setting.getSettingId());

            int rowsUpdated = stmt.executeUpdate();
            return rowsUpdated > 0;
        }
    }


}