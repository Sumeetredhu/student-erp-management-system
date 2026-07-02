package com.example.domain;


public class SettingGetSet {
    private String settingId;
    private String key;
    private String value;


    public SettingGetSet() {
    }

    public SettingGetSet(String settingId, String key, String value) {
        this.settingId = settingId;
        this.key = key;
        this.value = value;
    }

    // Getters and Setters

    public String getSettingId() {
        return settingId;
    }

    public void setSettingId(String settingId) {
        this.settingId = settingId;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}