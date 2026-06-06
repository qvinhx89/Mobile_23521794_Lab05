package com.example.lab05_ex.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab05_ex.R;
import com.example.lab05_ex.model.Alarm;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.util.List;

public class AlarmAdapter extends RecyclerView.Adapter<AlarmAdapter.AlarmViewHolder> {

    private final List<Alarm> alarmList;
    private final LayoutInflater inflater;
    private final int selectedDayColor;
    private final int unselectedDayColor;

    public AlarmAdapter(Context context, List<Alarm> alarmList) {
        this.alarmList = alarmList;
        this.inflater = LayoutInflater.from(context);
        this.selectedDayColor = ContextCompat.getColor(context, R.color.day_selected);
        this.unselectedDayColor = ContextCompat.getColor(context, R.color.day_unselected);
    }

    @NonNull
    @Override
    public AlarmViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = inflater.inflate(R.layout.item_alarm, parent, false);
        return new AlarmViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AlarmViewHolder holder, int position) {
        Alarm alarm = alarmList.get(position);

        holder.tvAlarmTime.setText(alarm.getFormattedTime());
        holder.tvAlarmLabel.setText(alarm.getLabel());
        holder.switchAlarm.setChecked(alarm.isEnabled());

        bindDayState(holder.dayViews, alarm.getSelectedDays());

        holder.switchAlarm.setOnCheckedChangeListener(null);
        holder.switchAlarm.setChecked(alarm.isEnabled());
        holder.switchAlarm.setOnCheckedChangeListener((buttonView, isChecked) -> alarm.setEnabled(isChecked));
    }

    @Override
    public int getItemCount() {
        return alarmList.size();
    }

    private void bindDayState(TextView[] dayViews, boolean[] selectedDays) {
        for (int index = 0; index < dayViews.length; index++) {
            boolean isSelected = selectedDays != null
                    && index < selectedDays.length
                    && selectedDays[index];
            dayViews[index].setTextColor(isSelected ? selectedDayColor : unselectedDayColor);
            dayViews[index].setAlpha(isSelected ? 1f : 0.65f);
        }
    }

    static class AlarmViewHolder extends RecyclerView.ViewHolder {
        final TextView tvAlarmTime;
        final TextView tvAlarmLabel;
        final ImageView ivAlarmIcon;
        final SwitchMaterial switchAlarm;
        final TextView[] dayViews;

        AlarmViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAlarmTime = itemView.findViewById(R.id.tvAlarmTime);
            tvAlarmLabel = itemView.findViewById(R.id.tvAlarmLabel);
            ivAlarmIcon = itemView.findViewById(R.id.ivAlarmIcon);
            switchAlarm = itemView.findViewById(R.id.switchAlarm);
            dayViews = new TextView[]{
                    itemView.findViewById(R.id.tvDayMon),
                    itemView.findViewById(R.id.tvDayTue),
                    itemView.findViewById(R.id.tvDayWed),
                    itemView.findViewById(R.id.tvDayThu),
                    itemView.findViewById(R.id.tvDayFri),
                    itemView.findViewById(R.id.tvDaySat),
                    itemView.findViewById(R.id.tvDaySun)
            };
        }
    }
}
