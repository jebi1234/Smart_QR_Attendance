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
import com.mahammadjabiulla.smartqrattendance.Models.ViewAllFacultyDetailsModel;
import com.mahammadjabiulla.smartqrattendance.R;

import java.util.*;

public class ViewFacultyActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ViewAllFacultyDetailsAdapter adapter;
    private List<ViewAllFacultyDetailsModel> facultyList;

    private Spinner courseSpinner, batchSpinner;
    private List<String> courseList = new ArrayList<>();
    private List<String> batchList = new ArrayList<>();

    private DatabaseReference facultyRef;
    private String selectedCourse = "", selectedBatch = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_faculty);

        recyclerView = findViewById(R.id.facultyRecyclerView);
        courseSpinner = findViewById(R.id.facultyCourseSpinner);
        batchSpinner = findViewById(R.id.facultyBatchSpinner);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        facultyList = new ArrayList<>();
        adapter = new ViewAllFacultyDetailsAdapter(ViewFacultyActivity.this, facultyList);

        recyclerView.setAdapter(adapter);

        facultyRef = FirebaseDatabase.getInstance().getReference("Faculty");

        setupCourseSpinner();
    }

    private void setupCourseSpinner() {
        courseList.add("Select Course");
        courseList.addAll(Arrays.asList(
                "Java", "Python", "Android Development", "AI|ML", "Web Development", "SQL", "GitHub & Git",
                "Linux", "Snowflake", "Informatica(IICS)", "Jira", "Angular", "GenAI", "MongoDB", "AI Tools",
                "BigData", "Azure Cloud", "AWS Cloud", "Microsoft Fabric", "PySpark", "SAP"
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
        facultyRef.child(course).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
                batchList.clear();
                batchList.add("Select Batch");

                for (DataSnapshot batchSnap : snapshot.getChildren()) {
                    batchList.add(batchSnap.getKey());
                }
                setupBatchSpinner();
            }

            @Override public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ViewFacultyActivity.this, "Failed to load batches", Toast.LENGTH_SHORT).show();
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
                    fetchFaculty(selectedCourse, selectedBatch);
                } else {
                    facultyList.clear();
                    adapter.notifyDataSetChanged();
                }
            }

            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void fetchFaculty(String course, String batch) {
        DatabaseReference facultyRef = FirebaseDatabase.getInstance().getReference("Faculty")
                .child(course).child(batch);

        facultyRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                facultyList.clear();
                for (DataSnapshot snap : snapshot.getChildren()) {
                    ViewAllFacultyDetailsModel faculty = snap.getValue(ViewAllFacultyDetailsModel.class);
                    facultyList.add(faculty);
                }

                // 🔢 Sort by faculty ID (numeric sort if possible)
                Collections.sort(facultyList, (f1, f2) -> {
                    try {
                        return Integer.compare(Integer.parseInt(f1.getFacultyid()), Integer.parseInt(f2.getFacultyid()));
                    } catch (NumberFormatException e) {
                        return f1.getFacultyid().compareToIgnoreCase(f2.getFacultyid());
                    }
                });

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ViewFacultyActivity.this, "Failed to load faculty", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
