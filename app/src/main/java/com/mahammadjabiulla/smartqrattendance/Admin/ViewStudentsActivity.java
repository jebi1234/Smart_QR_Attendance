package com.mahammadjabiulla.smartqrattendance.Admin;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.*;
import com.mahammadjabiulla.smartqrattendance.Adapters.ViewAllFacultyDetailsAdapter;
import com.mahammadjabiulla.smartqrattendance.Adapters.ViewAllStudentsDetailsAdapter;
import com.mahammadjabiulla.smartqrattendance.Models.ViewAllStudentsDetailsModel;
import com.mahammadjabiulla.smartqrattendance.R;

import java.util.*;

public class ViewStudentsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ViewAllStudentsDetailsAdapter adapter;
    private List<ViewAllStudentsDetailsModel> studentList;

    private Spinner courseSpinner, batchSpinner;
    private List<String> courseList = new ArrayList<>();
    private List<String> batchList = new ArrayList<>();

    private DatabaseReference adminRef;
    private String selectedCourse = "", selectedBatch = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_students);

        recyclerView = findViewById(R.id.studentRecyclerView);
        courseSpinner = findViewById(R.id.courseSpinner);
        batchSpinner = findViewById(R.id.batchSpinner);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        studentList = new ArrayList<>();
        adapter = new ViewAllStudentsDetailsAdapter(ViewStudentsActivity.this, studentList);

        recyclerView.setAdapter(adapter);

        adminRef = FirebaseDatabase.getInstance().getReference("Admin");

        setupCourseSpinner();
    }

    private void setupCourseSpinner() {
        courseList.add("Select Course");
        courseList.addAll(Arrays.asList(
                "Java", "Python", "Android Development", "AI|ML", "MS Office","C","C++","Tally","Graphic Designing"
        ));

        ArrayAdapter<String> courseAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, courseList);
        courseAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        courseSpinner.setAdapter(courseAdapter);

        courseSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedCourse = courseList.get(position);
                if (!selectedCourse.equals("Select Course")) {
                    loadBatchesForCourse(selectedCourse);
                } else {
                    batchList.clear();
                    batchList.add("Select Batch");
                    setupBatchSpinner();
                }
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void loadBatchesForCourse(String course) {
        adminRef.child(course).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
                batchList.clear();
                batchList.add("Select Batch");

                for (DataSnapshot batchSnap : snapshot.getChildren()) {
                    batchList.add(batchSnap.getKey());
                }
                setupBatchSpinner();
            }

            @Override public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ViewStudentsActivity.this, "Failed to load batches", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupBatchSpinner() {
        ArrayAdapter<String> batchAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, batchList);
        batchAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        batchSpinner.setAdapter(batchAdapter);

        batchSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedBatch = batchList.get(position);
                if (!selectedBatch.equals("Select Batch") && !selectedCourse.equals("Select Course")) {
                    fetchStudents(selectedCourse, selectedBatch);
                } else {
                    studentList.clear();
                    adapter.notifyDataSetChanged();
                }
            }

            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void fetchStudents(String course, String batch) {
        DatabaseReference studentRef = FirebaseDatabase.getInstance().getReference("Admin")
                .child(course).child(batch);

        studentRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                studentList.clear();
                for (DataSnapshot snap : snapshot.getChildren()) {
                    ViewAllStudentsDetailsModel student = snap.getValue(ViewAllStudentsDetailsModel.class);
                    studentList.add(student);
                }

                // 🔢 Sort by roll number
                Collections.sort(studentList, (s1, s2) -> {
                    try {
                        return Integer.compare(Integer.parseInt(s1.getRollno()), Integer.parseInt(s2.getRollno()));
                    } catch (NumberFormatException e) {
                        return s1.getRollno().compareToIgnoreCase(s2.getRollno());
                    }
                });

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ViewStudentsActivity.this, "Failed to load students", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
