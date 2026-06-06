package com.example.lab05_ex;

import android.content.Intent;
import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.NumberPicker;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.lab05_ex.model.Alarm;

public class AddAlarmActivity extends AppCompatActivity {

    public static final String EXTRA_NEW_ALARM = "com.example.lab05_ex.EXTRA_NEW_ALARM";

    private NumberPicker pickerHour;
    private NumberPicker pickerMinute;
    private NumberPicker pickerMeridiem;
    private EditText etAlarmLabel;
    private CheckBox[] dayCheckBoxes;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_alarm);

        bindViews();
        setupPickers();
        setupListeners();
    }

    private void bindViews() {
        pickerHour = findViewById(R.id.pickerHour);
        pickerMinute = findViewById(R.id.pickerMinute);
        pickerMeridiem = findViewById(R.id.pickerMeridiem);
        etAlarmLabel = findViewById(R.id.etAlarmLabel);
        dayCheckBoxes = new CheckBox[]{
                findViewById(R.id.cbMonday),
                findViewById(R.id.cbTuesday),
                findViewById(R.id.cbWednesday),
                findViewById(R.id.cbThursday),
                findViewById(R.id.cbFriday),
                findViewById(R.id.cbSaturday),
                findViewById(R.id.cbSunday)
        };
    }

    private void setupPickers() {
        pickerHour.setMinValue(1);
        pickerHour.setMaxValue(12);
        pickerHour.setValue(7);
        pickerHour.setWrapSelectorWheel(true);

        String[] minuteValues = new String[60];
        for (int minute = 0; minute < minuteValues.length; minute++) {
            minuteValues[minute] = String.format("%02d", minute);
        }
        pickerMinute.setMinValue(0);
        pickerMinute.setMaxValue(59);
        pickerMinute.setDisplayedValues(minuteValues);
        pickerMinute.setValue(0);
        pickerMinute.setWrapSelectorWheel(true);

        pickerMeridiem.setMinValue(0);
        pickerMeridiem.setMaxValue(1);
        pickerMeridiem.setDisplayedValues(new String[]{"AM", "PM"});
        pickerMeridiem.setValue(0);
        pickerMeridiem.setWrapSelectorWheel(false);

        dayCheckBoxes[0].setChecked(true);
        dayCheckBoxes[1].setChecked(true);
        dayCheckBoxes[2].setChecked(true);
        dayCheckBoxes[3].setChecked(true);
        dayCheckBoxes[4].setChecked(true);
    }

    private void setupListeners() {
        ImageButton btnBack = findViewById(R.id.btnBack);
        ImageButton btnSave = findViewById(R.id.btnSave);
        ImageButton btnDelete = findViewById(R.id.btnDelete);

        btnBack.setOnClickListener(view -> finish());
        btnDelete.setOnClickListener(view -> {
            setResult(RESULT_CANCELED);
            finish();
        });
        btnSave.setOnClickListener(view -> saveAlarmAndReturn());
    }

    private void saveAlarmAndReturn() {
        int hour = pickerHour.getValue();
        int minute = pickerMinute.getValue();
        String meridiem = pickerMeridiem.getDisplayedValues()[pickerMeridiem.getValue()];

        String label = etAlarmLabel.getText().toString().trim();
        if (label.isEmpty()) {
            label = getString(R.string.default_alarm_label);
        }

        boolean[] selectedDays = new boolean[dayCheckBoxes.length];
        for (int index = 0; index < dayCheckBoxes.length; index++) {
            selectedDays[index] = dayCheckBoxes[index].isChecked();
        }

        Alarm newAlarm = new Alarm(hour, minute, meridiem, label, selectedDays, true);

        Intent resultIntent = new Intent();
        resultIntent.putExtra(EXTRA_NEW_ALARM, newAlarm);
        setResult(RESULT_OK, resultIntent);
        finish();
    }
}
