package com.example.lab05_ex.model;

import java.io.Serializable;

public class Alarm implements Serializable {
    private static final long serialVersionUID = 1L;

    private int hour;
    private int minute;
    private String meridiem;
    private String label;
    private boolean[] selectedDays;
    private boolean enabled;

    public Alarm(int hour, int minute, String meridiem, String label, boolean[] selectedDays, boolean enabled) {
        this.hour = hour;
        this.minute = minute;
        this.meridiem = meridiem;
        this.label = label;
        this.selectedDays = selectedDays != null ? selectedDays.clone() : new boolean[0];
        this.enabled = enabled;
    }

    public int getHour() {
        return hour;
    }

    public void setHour(int hour) {
        this.hour = hour;
    }

    public int getMinute() {
        return minute;
    }

    public void setMinute(int minute) {
        this.minute = minute;
    }

    public String getMeridiem() {
        return meridiem;
    }

    public void setMeridiem(String meridiem) {
        this.meridiem = meridiem;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public boolean[] getSelectedDays() {
        return selectedDays.clone();
    }

    public void setSelectedDays(boolean[] selectedDays) {
        this.selectedDays = selectedDays != null ? selectedDays.clone() : new boolean[0];
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getFormattedTime() {
        return String.format("%d:%02d %s", hour, minute, meridiem);
    }
}
