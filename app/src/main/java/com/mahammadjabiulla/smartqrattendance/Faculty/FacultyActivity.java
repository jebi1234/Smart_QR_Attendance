package com.mahammadjabiulla.smartqrattendance.Faculty;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.mahammadjabiulla.smartqrattendance.Adapters.AttendanceStatusAdapter;
import com.mahammadjabiulla.smartqrattendance.LoginActivity;
import com.mahammadjabiulla.smartqrattendance.R;

import com.google.firebase.database.*;
import com.mahammadjabiulla.smartqrattendance.Faculty.TakeAttendanceActivity;
import com.mahammadjabiulla.smartqrattendance.Faculty.ViewAttendanceActivity;
import com.mahammadjabiulla.smartqrattendance.Student.StudentActivity;

import java.util.*;

public class FacultyActivity extends AppCompatActivity {

    private Spinner courseSpinner, batchSpinner;
    private EditText facultyIdEditText;
    private Button buttonTakeAttendance, buttonViewAttendance,btnlogoout;

    private DatabaseReference databaseReference;
    private ArrayAdapter<String> courseAdapter, batchAdapter;
    private AttendanceStatusAdapter adapter;

    private List<String> courseList = new ArrayList<>();
    private List<String> batchList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_faculty);

        courseSpinner = findViewById(R.id.courseSpinner);
        batchSpinner = findViewById(R.id.batchSpinner);
        facultyIdEditText = findViewById(R.id.facultyIdEditText);
        buttonTakeAttendance = findViewById(R.id.buttonTakeAttendance);
        buttonViewAttendance = findViewById(R.id.buttonViewAttendance);
        btnlogoout = findViewById(R.id.btnlogout1);

        databaseReference = FirebaseDatabase.getInstance().getReference();

        courseAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, courseList);
        courseAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        courseSpinner.setAdapter(courseAdapter);

        batchAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, batchList);
        batchAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        batchSpinner.setAdapter(batchAdapter);

        loadCourses();

        courseSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedCourse = courseList.get(position);
                loadBatches(selectedCourse);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        buttonTakeAttendance.setOnClickListener(v -> checkFacultyAndProceed(true));
        buttonViewAttendance.setOnClickListener(v -> checkFacultyAndProceed(false));
        btnlogoout.setOnClickListener(v -> {
            LoginActivity.logoutUser(FacultyActivity.this);
        });
    }

    private void loadCourses() {
        databaseReference.child("Faculty").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                courseList.clear();
                for (DataSnapshot courseSnap : snapshot.getChildren()) {
                    courseList.add(courseSnap.getKey());
                }
                courseAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(FacultyActivity.this, "Failed to load courses", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadBatches(String course) {
        databaseReference.child("Faculty").child(course).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                batchList.clear();
                for (DataSnapshot batchSnap : snapshot.getChildren()) {
                    batchList.add(batchSnap.getKey());
                }
                batchAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(FacultyActivity.this, "Failed to load batches", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void checkFacultyAndProceed(boolean isTakeAttendance) {
        String course = courseSpinner.getSelectedItem().toString();
        String batch = batchSpinner.getSelectedItem().toString();
        String facultyId = facultyIdEditText.getText().toString().trim();

        if (facultyId.isEmpty()) {
            facultyIdEditText.setError("Faculty ID required");
            facultyIdEditText.requestFocus();
            return;
        }

        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("Faculty").child(course).child(batch);

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                boolean found = false;
                for (DataSnapshot snap : snapshot.getChildren()) {
                    String id = snap.child("facultyid").getValue(String.class);
                    if (facultyId.equals(id)) {
                        found = true;
                        break;
                    }
                }

                if (found) {
                    Intent intent;
                    if (isTakeAttendance) {
                        intent = new Intent(FacultyActivity.this, TakeAttendanceActivity.class);
                    } else {
                        intent = new Intent(FacultyActivity.this, ViewAttendanceActivity.class);
                    }
                    intent.putExtra("course", course);
                    intent.putExtra("batch", batch);
                    startActivity(intent);
                } else {
                    Toast.makeText(FacultyActivity.this, "Faculty ID not found for selected Course/Batch", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(FacultyActivity.this, "Database error", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
