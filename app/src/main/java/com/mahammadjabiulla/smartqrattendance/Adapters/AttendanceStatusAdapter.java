package com.mahammadjabiulla.smartqrattendance.Adapters;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mahammadjabiulla.smartqrattendance.Models.AttendanceStatusModel;
import com.mahammadjabiulla.smartqrattendance.R;

import java.util.List;

public class AttendanceStatusAdapter extends RecyclerView.Adapter<AttendanceStatusAdapter.ViewHolder> {

    private Context context;
    private List<AttendanceStatusModel> studentList;
    private OnItemClickListener listener;
    private String sourceActivity;

    public interface OnItemClickListener {
        void onItemClick(AttendanceStatusModel model);
    }

    public AttendanceStatusAdapter(Context context, List<AttendanceStatusModel> studentList, OnItemClickListener listener, String sourceActivity) {
        this.context = context;
        this.studentList = studentList;
        this.listener = listener;
        this.sourceActivity = sourceActivity;
    }

    @NonNull
    @Override
    public AttendanceStatusAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_attendance_status, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AttendanceStatusAdapter.ViewHolder holder, int position) {
        AttendanceStatusModel student = studentList.get(position);

        holder.nameTextView.setText(student.getStudentname());
        holder.rollNoTextView.setText("Roll No: " + student.getRollno());
        holder.dateTextView.setText(student.getDate());

        if (student.getGender() != null && student.getGender().equalsIgnoreCase("Male")) {
            holder.profileImageView.setImageResource(R.drawable.male);
        } else {
            holder.profileImageView.setImageResource(R.drawable.female);
        }

        if (student.getStatus() != null) {
            holder.statusTextView.setText(student.getStatus());

            // ====== NEW LOGIC ADDED HERE ======
            if (student.getStatus().equalsIgnoreCase("Present")) {
                holder.statusTextView.setTextColor(context.getResources().getColor(R.color.green));
            } else if (student.getStatus().equalsIgnoreCase("Absent")) {
                holder.statusTextView.setTextColor(context.getResources().getColor(R.color.red));
            } else {
                holder.statusTextView.setTextColor(context.getResources().getColor(R.color.black));
            }
            // ====== END NEW LOGIC ======
        } else {
            holder.statusTextView.setText("Unknown");
            holder.statusTextView.setTextColor(context.getResources().getColor(R.color.black));
        }

        if (sourceActivity.equals("StudentActivity")) {
            holder.contactLayout.setVisibility(View.GONE);
        } else {
            holder.contactLayout.setVisibility(View.VISIBLE);
        }

        holder.iconCall.setOnClickListener(v -> {
            String phone = student.getContactno();
            if (phone != null && !phone.isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + phone));
                context.startActivity(intent);
            } else {
                Toast.makeText(context, "Contact number not available", Toast.LENGTH_SHORT).show();
            }
        });

        holder.iconWhatsapp.setOnClickListener(v -> {
            String phone = student.getContactno();
            String msg = "Hi " + student.getStudentname() + ", your attendance status is: " + student.getStatus();
            if (phone != null && !phone.isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse("https://wa.me/91" + phone + "?text=" + Uri.encode(msg)));
                context.startActivity(intent);
            } else {
                Toast.makeText(context, "WhatsApp number not available", Toast.LENGTH_SHORT).show();
            }
        });

        holder.iconMail.setOnClickListener(v -> {
            String email = student.getEmail();
            if (email != null && !email.isEmpty()) {
                Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
                emailIntent.setData(Uri.parse("mailto:" + email));
                emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Attendance Report");
                emailIntent.putExtra(Intent.EXTRA_TEXT, "Hi " + student.getStudentname() + ",\nYour attendance status is: " + student.getStatus());
                context.startActivity(Intent.createChooser(emailIntent, "Send Email"));
            } else {
                Toast.makeText(context, "Email not available", Toast.LENGTH_SHORT).show();
            }
        });

        holder.itemView.setOnClickListener(v -> listener.onItemClick(student));
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView, rollNoTextView, statusTextView, dateTextView;
        ImageView profileImageView;
        ImageView iconCall, iconMail, iconWhatsapp;
        LinearLayout contactLayout;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.tvName);
            rollNoTextView = itemView.findViewById(R.id.tvRollNo);
            statusTextView = itemView.findViewById(R.id.tvStatus);
            profileImageView = itemView.findViewById(R.id.imageViewProfilestatus);
            dateTextView = itemView.findViewById(R.id.tvDate);
            iconCall = itemView.findViewById(R.id.iconCall);
            iconMail = itemView.findViewById(R.id.iconMail);
            iconWhatsapp = itemView.findViewById(R.id.iconWhatsapp);
            contactLayout = itemView.findViewById(R.id.contactLayout);
        }
    }
}
