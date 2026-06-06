package com.example.lab05_ex;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.os.BundleCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab05_ex.adapter.AlarmAdapter;
import com.example.lab05_ex.model.Alarm;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvAlarms;
    private AlarmAdapter alarmAdapter;
    private final List<Alarm> alarmList = new ArrayList<>();
    private ActivityResultLauncher<Intent> addAlarmLauncher;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setupAddAlarmLauncher();
        setupToolbar();
        setupRecyclerView();
        setupFab();
        loadSampleAlarms();
    }

    private void setupAddAlarmLauncher() {
        addAlarmLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() != RESULT_OK || result.getData() == null) {
                        return;
                    }

                    Alarm newAlarm = extractAlarmFromResult(result.getData());
                    if (newAlarm != null) {
                        alarmList.add(0, newAlarm);
                        alarmAdapter.notifyItemInserted(0);
                        rvAlarms.scrollToPosition(0);
                    }
                }
        );
    }

    private void setupToolbar() {
        MaterialToolbar toolbarMain = findViewById(R.id.toolbarMain);
        setSupportActionBar(toolbarMain);
    }

    private void setupRecyclerView() {
        rvAlarms = findViewById(R.id.rvAlarms);
        rvAlarms.setLayoutManager(new LinearLayoutManager(this));

        alarmAdapter = new AlarmAdapter(this, alarmList);
        rvAlarms.setAdapter(alarmAdapter);
        rvAlarms.setHasFixedSize(true);
    }

    private void setupFab() {
        FloatingActionButton fabAddAlarm = findViewById(R.id.fabAddAlarm);
        fabAddAlarm.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, AddAlarmActivity.class);
            addAlarmLauncher.launch(intent);
        });
    }

    private void loadSampleAlarms() {
        alarmList.clear();
        alarmList.add(new Alarm(3, 4, "PM", "A New Alarm!",
                new boolean[]{true, true, true, true, true, true, true}, true));
        alarmList.add(new Alarm(6, 15, "AM", "Morning workout",
                new boolean[]{true, true, true, true, true, false, false}, true));
        alarmList.add(new Alarm(9, 45, "PM", "Read a book",
                new boolean[]{false, false, false, false, false, true, true}, false));

        alarmAdapter.notifyDataSetChanged();
    }

    @Nullable
    private Alarm extractAlarmFromResult(Intent data) {
        Bundle extras = data.getExtras();
        if (extras == null) {
            return null;
        }
        return BundleCompat.getSerializable(extras, AddAlarmActivity.EXTRA_NEW_ALARM, Alarm.class);
    }
}
