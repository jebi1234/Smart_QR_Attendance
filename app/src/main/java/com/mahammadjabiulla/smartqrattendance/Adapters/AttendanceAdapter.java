package com.mahammadjabiulla.smartqrattendance.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.mahammadjabiulla.smartqrattendance.Models.ViewAllStudentsDetailsModel;
import com.mahammadjabiulla.smartqrattendance.R;

import java.util.List;

public class AttendanceAdapter extends RecyclerView.Adapter<AttendanceAdapter.ViewHolder> {

    private List<ViewAllStudentsDetailsModel> studentList;

    public AttendanceAdapter(List<ViewAllStudentsDetailsModel> studentList) {
        this.studentList = studentList;
    }

    @NonNull
    @Override
    public AttendanceAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_student_attendance, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AttendanceAdapter.ViewHolder holder, int position) {
        ViewAllStudentsDetailsModel student = studentList.get(position);
        holder.nameTextView.setText( student.getStudentname());
        holder.rollNoTextView.setText("Roll No: " + student.getRollno());

        if (student.getGender() != null && student.getGender().equalsIgnoreCase("Male")) {
            holder.profileImageView.setImageResource(R.drawable.male);
        } else {
            holder.profileImageView.setImageResource(R.drawable.female);
        }
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    public void removeStudent(int position) {
        studentList.remove(position);
        notifyItemRemoved(position);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView, rollNoTextView;
        ImageView profileImageView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.textViewStudentName);
            rollNoTextView = itemView.findViewById(R.id.textViewRollNo);
            profileImageView = itemView.findViewById(R.id.imageViewProfile);
        }
    }
}
