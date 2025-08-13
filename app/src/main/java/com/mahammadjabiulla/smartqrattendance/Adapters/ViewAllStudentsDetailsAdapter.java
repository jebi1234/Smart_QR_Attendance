package com.mahammadjabiulla.smartqrattendance.Adapters;

import android.content.Context;
import android.content.Intent;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.mahammadjabiulla.smartqrattendance.Admin.EditDetailsActivity;
import com.mahammadjabiulla.smartqrattendance.Models.ViewAllStudentsDetailsModel;
import com.mahammadjabiulla.smartqrattendance.R;

import java.util.List;

public class ViewAllStudentsDetailsAdapter extends RecyclerView.Adapter<ViewAllStudentsDetailsAdapter.StudentViewHolder> {

    private final Context context;
    private final List<ViewAllStudentsDetailsModel> studentList;

    public ViewAllStudentsDetailsAdapter(Context context, List<ViewAllStudentsDetailsModel> studentList) {
        this.context = context;
        this.studentList = studentList;
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.student_card_view, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        ViewAllStudentsDetailsModel s = studentList.get(position);

        holder.nameText.setText("Name: " + s.getStudentname());
        holder.rollnoText.setText("Roll No: " + s.getRollno());
        holder.courseText.setText("Course: " + s.getCourse());
        holder.batchText.setText("Batch: " + s.getBatch());
        holder.contactText.setText("Contact: " + s.getContactno());
        holder.emailText.setText("Email: " + s.getEmail());
        holder.addressText.setText("Address: " + s.getAddress());
        holder.dateTimeText.setText("Added On: " + s.getDate_time());

        // EDIT
        holder.editIcon.setOnClickListener(v -> {
            Intent intent = new Intent(context, EditDetailsActivity.class);
            intent.putExtra("type", "student");
            intent.putExtra("data", s); // model must implement Serializable
            context.startActivity(intent);
        });

        // DELETE
        holder.deleteIcon.setOnClickListener(v -> {
            int adapterPosition = holder.getAdapterPosition();
            if (adapterPosition == RecyclerView.NO_POSITION) return;

            ViewAllStudentsDetailsModel student = studentList.get(adapterPosition);

            // Use the root view for Snackbar
            View rootView = ((AppCompatActivity) context).findViewById(android.R.id.content);

            // Initialize snackbar with cancel action
            Snackbar snackbar = Snackbar.make(rootView, "Deleting in 10 seconds...", Snackbar.LENGTH_INDEFINITE);
            snackbar.setAction("CANCEL", view -> {
                // Cancel deletion
                Toast.makeText(context, "Deletion cancelled", Toast.LENGTH_SHORT).show();
                snackbar.dismiss();
            });

            snackbar.show();

            // Start countdown
            new CountDownTimer(10000, 1000) {
                int secondsLeft = 10;

                @Override
                public void onTick(long millisUntilFinished) {
                    snackbar.setText("Deleting in " + secondsLeft-- + " seconds...");
                }

                @Override
                public void onFinish() {
                    snackbar.dismiss();

                    DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Admin")
                            .child(student.getCourse())
                            .child(student.getBatch())
                            .child(student.getDate_time());

                    ref.removeValue().addOnSuccessListener(unused -> {
                        Toast.makeText(context, "Student deleted", Toast.LENGTH_SHORT).show();
                        studentList.remove(adapterPosition);
                        notifyItemRemoved(adapterPosition);
                        notifyItemRangeChanged(adapterPosition, studentList.size());
                    }).addOnFailureListener(e ->
                            Toast.makeText(context, "Delete failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                }
            }.start();
        });


    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    static class StudentViewHolder extends RecyclerView.ViewHolder {
        TextView nameText, rollnoText, courseText, batchText, contactText, emailText, addressText, dateTimeText;
        ImageView editIcon, deleteIcon;

        public StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.nameText);
            rollnoText = itemView.findViewById(R.id.rollnoText);
            courseText = itemView.findViewById(R.id.courseText);
            batchText = itemView.findViewById(R.id.batchText);
            contactText = itemView.findViewById(R.id.contactText);
            emailText = itemView.findViewById(R.id.emailText);
            addressText = itemView.findViewById(R.id.addressText);
            dateTimeText = itemView.findViewById(R.id.dateTimeText);
            editIcon = itemView.findViewById(R.id.iconstudentEdit);
            deleteIcon = itemView.findViewById(R.id.iconstudentDelete); // 🔁 Add this in your XML
        }
    }
}
