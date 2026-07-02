// Save as: com/example/service/SettingService.java
package com.example.service;

import com.example.data.SettingDBCon;
import com.example.domain.SettingGetSet;
import java.sql.SQLException;
import java.util.List;

public class SettingHelpingServ {

    public static final String MAINTENANCE_KEY = "maintenance";
    private SettingDBCon settingDao;

    public SettingHelpingServ() {
        this.settingDao = new SettingDBCon();
    }

    /**
     * Checks if maintenance mode is currently active.
     * This is the method other services will call.
     * return true if mode is ON, false otherwise.
     */
    public boolean isMaintenanceModeOn() throws SQLException {
        SettingGetSet maintenanceSetting = settingDao.getSettingByKey(MAINTENANCE_KEY);
        if (maintenanceSetting != null) {
            return "ON".equalsIgnoreCase(maintenanceSetting.getValue());
        }
        // Default to OFF
        return false;
    }

    /**
     * toggles the maintenance mode setting.
     * returns a message indicating the new status.
     */
    public String toggleMaintenanceMode() throws SQLException {
        SettingGetSet currentSetting = settingDao.getSettingByKey(MAINTENANCE_KEY);
        if (currentSetting == null) {
            // if Setting doesn't exist
            SettingGetSet newSetting = new SettingGetSet("S001", MAINTENANCE_KEY, "ON");
            settingDao.addSetting(newSetting);
            return "Maintenance setting created and switched to: ON";
        }

        String newValue = "ON".equalsIgnoreCase(currentSetting.getValue()) ? "OFF" : "ON";
        settingDao.updateSettingByKey(MAINTENANCE_KEY, newValue);
        return "Maintenance Mode switched to: " + newValue;
    }


    public List<SettingGetSet> getAllSettings() throws SQLException {
        return settingDao.getAllSettings();
    }

    public void addSetting(String settingId, String key, String value) throws Exception {
        if (settingId == null || settingId.trim().isEmpty() || key == null || key.trim().isEmpty()) {
            throw new IllegalArgumentException("Setting ID and Key cannot be empty.");
        }
        SettingGetSet setting = new SettingGetSet(settingId, key, value);
        settingDao.addSetting(setting);
    }

    public boolean updateSetting(String settingId, String key, String value) throws Exception {
        if (settingId == null || settingId.trim().isEmpty() || key == null || key.trim().isEmpty()) {
            throw new IllegalArgumentException("Setting ID and Key cannot be empty.");
        }
        SettingGetSet setting = new SettingGetSet(settingId, key, value);
        return settingDao.updateSetting(setting);
    }
}