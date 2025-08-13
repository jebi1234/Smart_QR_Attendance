package com.mahammadjabiulla.smartqrattendance.Student;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mahammadjabiulla.smartqrattendance.R;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

class CalendarAdapter extends RecyclerView.Adapter<CalendarAdapter.DayViewHolder> {

    private List<LocalDate> days;
    private Set<LocalDate> presentDays;
    private Set<LocalDate> absentDays;

    public CalendarAdapter(List<LocalDate> days, Set<LocalDate> presentDays, Set<LocalDate> absentDays) {
        this.days = days;
        this.presentDays = presentDays;
        this.absentDays = absentDays;
    }

    @NonNull
    @Override
    public DayViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_day, parent, false);
        return new DayViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DayViewHolder holder, int position) {
        LocalDate date = days.get(position);
        holder.txtDay.setText(String.valueOf(date.getDayOfMonth()));

        if (presentDays.contains(date)) {
            holder.txtDay.setTextColor(Color.GREEN);
            holder.icon.setText("✓");
        } else if (absentDays.contains(date)) {
            holder.txtDay.setTextColor(Color.RED);
            holder.icon.setText("✗");
        } else {
            holder.txtDay.setTextColor(Color.BLACK);
            holder.icon.setText("");
        }
    }

    @Override
    public int getItemCount() {
        return days.size();
    }

    static class DayViewHolder extends RecyclerView.ViewHolder {
        TextView txtDay, icon;
        DayViewHolder(View itemView) {
            super(itemView);
            txtDay = itemView.findViewById(R.id.txtDay);
            icon = itemView.findViewById(R.id.icon);
        }
    }
}
