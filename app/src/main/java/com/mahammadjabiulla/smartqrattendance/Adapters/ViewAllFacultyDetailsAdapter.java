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
import com.mahammadjabiulla.smartqrattendance.Models.ViewAllFacultyDetailsModel;
import com.mahammadjabiulla.smartqrattendance.R;

import java.util.List;

public class ViewAllFacultyDetailsAdapter extends RecyclerView.Adapter<ViewAllFacultyDetailsAdapter.FacultyViewHolder> {

    private final Context context;
    private final List<ViewAllFacultyDetailsModel> facultyList;

    public ViewAllFacultyDetailsAdapter(Context context, List<ViewAllFacultyDetailsModel> facultyList) {
        this.context = context;
        this.facultyList = facultyList;
    }

    @NonNull
    @Override
    public FacultyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.faculty_card_view, parent, false);
        return new FacultyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FacultyViewHolder holder, int position) {
        ViewAllFacultyDetailsModel f = facultyList.get(position);

        holder.facultyName.setText("Name: " + f.getFacultyname());
        holder.facultyId.setText("ID: " + f.getFacultyid());
        holder.facultyContact.setText("Contact: " + f.getFacultycontactno());
        holder.facultyEmail.setText("Email: " + f.getFacultyemailid());
        holder.facultyCourse.setText("Course: " + f.getFacultycourse());
        holder.facultyBatch.setText("Batch: " + f.getFacultybatch());
        holder.gender.setText("Gender: " + f.getGender());
        holder.address.setText("Address: " + f.getFacultyaddress());
        holder.dateTime.setText("Date/Time: " + f.getDate_time());

        // Edit faculty
        holder.editIcon.setOnClickListener(v -> {
            Intent intent = new Intent(context, EditDetailsActivity.class);
            intent.putExtra("type", "faculty");
            intent.putExtra("data", f); // must implement Serializable
            context.startActivity(intent);
        });

        // Delete faculty
        holder.deleteIcon.setOnClickListener(v -> {
            int adapterPosition = holder.getAdapterPosition();
            if (adapterPosition == RecyclerView.NO_POSITION) return;

            ViewAllFacultyDetailsModel faculty = facultyList.get(adapterPosition);

            View rootView = ((AppCompatActivity) context).findViewById(android.R.id.content);

            Snackbar snackbar = Snackbar.make(rootView, "Deleting in 10 seconds...", Snackbar.LENGTH_INDEFINITE);
            snackbar.setAction("CANCEL", view -> {
                Toast.makeText(context, "Deletion cancelled", Toast.LENGTH_SHORT).show();
                snackbar.dismiss();
            });

            snackbar.show();

            new CountDownTimer(10000, 1000) {
                int secondsLeft = 10;

                @Override
                public void onTick(long millisUntilFinished) {
                    snackbar.setText("Deleting in " + secondsLeft-- + " seconds...");
                }

                @Override
                public void onFinish() {
                    snackbar.dismiss();

                    DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Faculty")
                            .child(faculty.getFacultycourse())
                            .child(faculty.getFacultybatch())
                            .child(faculty.getDate_time());

                    ref.removeValue().addOnSuccessListener(unused -> {
                        Toast.makeText(context, "Faculty deleted", Toast.LENGTH_SHORT).show();
                        facultyList.remove(adapterPosition);
                        notifyItemRemoved(adapterPosition);
                        notifyItemRangeChanged(adapterPosition, facultyList.size());
                    }).addOnFailureListener(e ->
                            Toast.makeText(context, "Delete failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                }
            }.start();
        });



    }

    @Override
    public int getItemCount() {
        return facultyList.size();
    }

    static class FacultyViewHolder extends RecyclerView.ViewHolder {
        TextView facultyName, facultyId, facultyContact, facultyEmail,
                facultyCourse, facultyBatch, gender, address, dateTime;
        ImageView editIcon, deleteIcon;

        public FacultyViewHolder(@NonNull View itemView) {
            super(itemView);
            facultyName = itemView.findViewById(R.id.NameFaculty);
            facultyId = itemView.findViewById(R.id.IdFaculty);
            facultyContact = itemView.findViewById(R.id.ContactFaculty);
            facultyEmail = itemView.findViewById(R.id.EmailFaculty);
            facultyCourse = itemView.findViewById(R.id.CourseFaculty);
            facultyBatch = itemView.findViewById(R.id.BatchFaculty);
            gender = itemView.findViewById(R.id.GenderFaculty);
            address = itemView.findViewById(R.id.AddressFaculty);
            dateTime = itemView.findViewById(R.id.dateTimeFaculty);
            editIcon = itemView.findViewById(R.id.iconfacultyEdit);
            deleteIcon = itemView.findViewById(R.id.iconfacultyDelete); // Add this in XML if not present
        }
    }
}
