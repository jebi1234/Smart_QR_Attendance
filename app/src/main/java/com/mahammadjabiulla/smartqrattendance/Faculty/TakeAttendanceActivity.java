package com.mahammadjabiulla.smartqrattendance.Faculty;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.*;
import com.mahammadjabiulla.smartqrattendance.Adapters.AttendanceAdapter;
import com.mahammadjabiulla.smartqrattendance.Models.ViewAllStudentsDetailsModel;
import com.mahammadjabiulla.smartqrattendance.R;

import java.text.SimpleDateFormat;
import java.util.*;

public class TakeAttendanceActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private AttendanceAdapter adapter;
    private List<ViewAllStudentsDetailsModel> studentList = new ArrayList<>();
    private List<ViewAllStudentsDetailsModel> filteredList = new ArrayList<>();

    private String course, batch;
    private String currentDate;
    private Button btnPresentFilter, btnAbsentFilter, btnAll;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_take_attendance);

        recyclerView = findViewById(R.id.attendanceRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        btnPresentFilter = findViewById(R.id.btnPresent);
        btnAbsentFilter = findViewById(R.id.btnAbsent);
        btnAll = findViewById(R.id.btnAll);

        currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        course = getIntent().getStringExtra("course");
        batch = getIntent().getStringExtra("batch");

        loadStudentsFromFirebase();

        ItemTouchHelper.SimpleCallback swipeCallback = new ItemTouchHelper.SimpleCallback(0,
                ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {

            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView,
                                  @NonNull RecyclerView.ViewHolder viewHolder,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int pos = viewHolder.getAdapterPosition();
                ViewAllStudentsDetailsModel student = filteredList.get(pos);

                String status = (direction == ItemTouchHelper.RIGHT) ? "Present" : "Absent";
                markAttendanceInFirebase(student, status);

                filteredList.remove(pos);
                adapter.notifyItemRemoved(pos);
            }
        };
        new ItemTouchHelper(swipeCallback).attachToRecyclerView(recyclerView);

        btnPresentFilter.setOnClickListener(v -> filterListByStatus("Present"));
        btnAbsentFilter.setOnClickListener(v -> filterListByStatus("Absent"));
        btnAll.setOnClickListener(v -> {
            filteredList.clear();
            filteredList.addAll(studentList);
            adapter.notifyDataSetChanged();
        });
    }

    private void loadStudentsFromFirebase() {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Admin")
                .child(course).child(batch);

        ref.orderByChild("rollno").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                studentList.clear();
                filteredList.clear();

                for (DataSnapshot snap : snapshot.getChildren()) {
                    ViewAllStudentsDetailsModel student = snap.getValue(ViewAllStudentsDetailsModel.class);
                    if (student != null) studentList.add(student);
                }

                Collections.sort(studentList, Comparator.comparing(ViewAllStudentsDetailsModel::getRollno));
                filteredList.addAll(studentList);

                adapter = new AttendanceAdapter(filteredList);
                recyclerView.setAdapter(adapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(TakeAttendanceActivity.this, "Failed to load students", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void markAttendanceInFirebase(ViewAllStudentsDetailsModel student, String status) {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Attendance")
                .child(course).child(batch).child(currentDate).child(student.getRollno());

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                if (snapshot.exists()) {
                    Toast.makeText(TakeAttendanceActivity.this,
                            "Attendance already marked for " + student.getStudentname(),
                            Toast.LENGTH_SHORT).show();


                    filteredList.add(student);
                    Collections.sort(filteredList, Comparator.comparing(ViewAllStudentsDetailsModel::getRollno));
                    adapter.notifyDataSetChanged();

                } else {
                    Map<String, Object> map = new HashMap<>();
                    map.put("name", student.getStudentname());
                    map.put("rollno", student.getRollno());
                    map.put("status", status);
                    map.put("gender", student.getGender());
                    map.put("date",currentDate);
                    map.put("contactno", student.getContactno());
                    map.put("email", student.getEmail());// Add gender here

                    ref.setValue(map).addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(TakeAttendanceActivity.this,
                                    "Marked " + student.getStudentname() + " as " + status,
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(TakeAttendanceActivity.this,
                        "Error saving attendance", Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void filterListByStatus(String filterStatus) {
        DatabaseReference attendanceRef = FirebaseDatabase.getInstance().getReference("Attendance")
                .child(course).child(batch).child(currentDate);

        attendanceRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                filteredList.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    String rollno = data.getKey();
                    String status = data.child("status").getValue(String.class);

                    if (filterStatus.equals(status)) {
                        for (ViewAllStudentsDetailsModel student : studentList) {
                            if (student.getRollno().equals(rollno)) {
                                filteredList.add(student);
                                break;
                            }
                        }
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(TakeAttendanceActivity.this, "Error filtering attendance", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
