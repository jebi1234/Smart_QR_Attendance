package com.mahammadjabiulla.smartqrattendance.Faculty;

import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.*;
import com.mahammadjabiulla.smartqrattendance.Models.AttendanceStatusModel;
import com.mahammadjabiulla.smartqrattendance.R;
import com.mahammadjabiulla.smartqrattendance.Adapters.AttendanceStatusAdapter;

import java.util.*;

public class ViewAttendanceActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private Spinner statusFilterSpinner, dateSpinner;
    private AttendanceStatusAdapter adapter;
    private final List<AttendanceStatusModel> studentList = new ArrayList<>();
    private final List<String> dateList = new ArrayList<>();

    private String course, batch;
    private String selectedDate = "", selectedStatus = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_attendance);

        recyclerView = findViewById(R.id.attendanceRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        statusFilterSpinner = findViewById(R.id.statusFilterSpinner);
        dateSpinner = findViewById(R.id.dateSpinner);

        course = getIntent().getStringExtra("course");
        batch = getIntent().getStringExtra("batch");

        if (course == null || batch == null) {
            Toast.makeText(this, "Missing course or batch data", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setupStatusFilter();
        loadDatesFromFirebase();
    }

    private void setupStatusFilter() {
        String[] options = {"All", "Present", "Absent"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, options);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        statusFilterSpinner.setAdapter(adapter);

        statusFilterSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedStatus = options[position];
                if (!selectedDate.isEmpty()) {
                    fetchAttendanceData(selectedDate);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void loadDatesFromFirebase() {
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("Attendance")
                .child(course)
                .child(batch);

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                dateList.clear();
                for (DataSnapshot dateSnap : snapshot.getChildren()) {
                    dateList.add(dateSnap.getKey());
                }

                if (dateList.isEmpty()) {
                    Toast.makeText(ViewAttendanceActivity.this, "No attendance records found", Toast.LENGTH_SHORT).show();
                    return;
                }

                ArrayAdapter<String> dateAdapter = new ArrayAdapter<>(ViewAttendanceActivity.this,
                        android.R.layout.simple_spinner_item, dateList);
                dateAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                dateSpinner.setAdapter(dateAdapter);

                dateSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                        selectedDate = dateList.get(position);
                        fetchAttendanceData(selectedDate);
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {}
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ViewAttendanceActivity.this, "Failed to load dates", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchAttendanceData(String date) {
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("Attendance")
                .child(course)
                .child(batch)
                .child(date);

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                studentList.clear();

                for (DataSnapshot snap : snapshot.getChildren()) {
                    String name = snap.child("name").getValue(String.class);
                    String rollno = snap.child("rollno").getValue(String.class);
                    String status = snap.child("status").getValue(String.class);
                    String gender = snap.hasChild("gender") ? snap.child("gender").getValue(String.class) : "Unknown";


                    if (name != null && rollno != null && status != null) {
                        if (selectedStatus.equals("All") || status.equalsIgnoreCase(selectedStatus)) {
                            studentList.add(new AttendanceStatusModel(name, rollno, status, gender, date,snap.child("contactno").getValue(String.class),snap.child("email").getValue(String.class)));
                        }
                    }
                }

                adapter = new AttendanceStatusAdapter(
                        ViewAttendanceActivity.this,
                        studentList,
                        model -> toggleAttendanceStatus(model),
                        "ViewAttendanceActivity" // source activity name
                );

                recyclerView.setAdapter(adapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ViewAttendanceActivity.this, "Error loading attendance", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void toggleAttendanceStatus(AttendanceStatusModel student) {
        String newStatus = student.getStatus().equalsIgnoreCase("Present") ? "Absent" : "Present";

        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("Attendance")
                .child(course)
                .child(batch)
                .child(student.getDate())
                .child(student.getRollno());

        Map<String, Object> updateMap = new HashMap<>();
        updateMap.put("status", newStatus);

        ref.updateChildren(updateMap).addOnSuccessListener(unused -> {
            Toast.makeText(this, "Marked " + student.getStudentname() + " as " + newStatus, Toast.LENGTH_SHORT).show();
            fetchAttendanceData(student.getDate());
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
        });
    }
}
