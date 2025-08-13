package com.mahammadjabiulla.smartqrattendance.Admin;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.*;
import com.mahammadjabiulla.smartqrattendance.Models.ViewAllFacultyDetailsModel;
import com.mahammadjabiulla.smartqrattendance.Models.ViewAllStudentsDetailsModel;
import com.mahammadjabiulla.smartqrattendance.R;

import java.util.*;

public class EditDetailsActivity extends AppCompatActivity {

    EditText nameEdit, idEdit, contactEdit, emailEdit, addressEdit;
    Spinner courseSpinner, batchSpinner, genderSpinner;
    Button updateBtn;

    String type = "";
    String originalCourse = "", originalBatch = "", originalDateTime = "";

    List<String> courseList = new ArrayList<>();
    List<String> batchList = new ArrayList<>();
    ArrayAdapter<String> courseAdapter, batchAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_details);

        nameEdit = findViewById(R.id.editName);
        idEdit = findViewById(R.id.editID);
        contactEdit = findViewById(R.id.editContact);
        emailEdit = findViewById(R.id.editEmail);
        addressEdit = findViewById(R.id.editAddress);

        courseSpinner = findViewById(R.id.spinnerCourse);
        batchSpinner = findViewById(R.id.spinnerBatch);
        genderSpinner = findViewById(R.id.spinnerGender);

        updateBtn = findViewById(R.id.btnUpdate);

        setupGenderSpinner();
        loadCoursesFromFirebase();

        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("type")) {
            type = intent.getStringExtra("type");

            if ("student".equals(type)) {
                ViewAllStudentsDetailsModel student = (ViewAllStudentsDetailsModel) intent.getSerializableExtra("data");
                loadStudentData(student);
            } else if ("faculty".equals(type)) {
                ViewAllFacultyDetailsModel faculty = (ViewAllFacultyDetailsModel) intent.getSerializableExtra("data");
                loadFacultyData(faculty);
            }
        }

        courseSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedCourse = courseList.get(position);
                if (!selectedCourse.equals("Select Course")) {
                    loadBatchesFromFirebase(selectedCourse);
                }
            }

            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        updateBtn.setOnClickListener(v -> updateData());
    }

    private void setupGenderSpinner() {
        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, Arrays.asList("Male", "Female", "Other"));
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        genderSpinner.setAdapter(genderAdapter);
    }

    private void loadCoursesFromFirebase() {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference(type.equals("faculty") ? "Faculty" : "Admin");

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
                courseList.clear();
                courseList.add("Select Course");

                for (DataSnapshot snap : snapshot.getChildren()) {
                    courseList.add(snap.getKey());
                }

                courseAdapter = new ArrayAdapter<>(EditDetailsActivity.this,
                        android.R.layout.simple_spinner_item, courseList);
                courseAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                courseSpinner.setAdapter(courseAdapter);

                setSpinnerSelection(courseSpinner, originalCourse);
            }

            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void loadBatchesFromFirebase(String course) {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference(type.equals("faculty") ? "Faculty" : "Admin")
                .child(course);

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
                batchList.clear();
                batchList.add("Select Batch");

                for (DataSnapshot snap : snapshot.getChildren()) {
                    batchList.add(snap.getKey());
                }

                batchAdapter = new ArrayAdapter<>(EditDetailsActivity.this,
                        android.R.layout.simple_spinner_item, batchList);
                batchAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                batchSpinner.setAdapter(batchAdapter);

                setSpinnerSelection(batchSpinner, originalBatch);
            }

            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void loadStudentData(ViewAllStudentsDetailsModel student) {
        nameEdit.setText(student.getStudentname());
        idEdit.setText(student.getRollno());
        contactEdit.setText(student.getContactno());
        emailEdit.setText(student.getEmail());
        addressEdit.setText(student.getAddress());
        originalCourse = student.getCourse();
        originalBatch = student.getBatch();
        originalDateTime = student.getDate_time();
        setSpinnerSelection(genderSpinner, student.getGender());
    }

    private void loadFacultyData(ViewAllFacultyDetailsModel faculty) {
        nameEdit.setText(faculty.getFacultyname());
        idEdit.setText(faculty.getFacultyid());
        contactEdit.setText(faculty.getFacultycontactno());
        emailEdit.setText(faculty.getFacultyemailid());
        addressEdit.setText(faculty.getFacultyaddress());
        originalCourse = faculty.getFacultycourse();
        originalBatch = faculty.getFacultybatch();
        originalDateTime = faculty.getDate_time();
        setSpinnerSelection(genderSpinner, faculty.getGender());
    }

    private void updateData() {
        String name = nameEdit.getText().toString();
        String id = idEdit.getText().toString();
        String contact = contactEdit.getText().toString();
        String email = emailEdit.getText().toString();
        String address = addressEdit.getText().toString();
        String course = courseSpinner.getSelectedItem().toString();
        String batch = batchSpinner.getSelectedItem().toString();
        String gender = genderSpinner.getSelectedItem().toString();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(id)) {
            Toast.makeText(this, "Name and ID are required", Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseReference ref;
        Map<String, Object> map = new HashMap<>();

        if ("student".equals(type)) {
            ref = FirebaseDatabase.getInstance().getReference("Admin")
                    .child(originalCourse).child(originalBatch).child(originalDateTime);

            map.put("studentname", name);
            map.put("rollno", id);
            map.put("contactno", contact);
            map.put("email", email);
            map.put("address", address);
            map.put("course", course);
            map.put("batch", batch);
            map.put("gender", gender);
            map.put("date_time", originalDateTime);
        } else {
            ref = FirebaseDatabase.getInstance().getReference("Faculty")
                    .child(originalCourse).child(originalBatch).child(originalDateTime);

            map.put("facultyname", name);
            map.put("facultyid", id);
            map.put("facultycontactno", contact);
            map.put("facultyemailid", email);
            map.put("facultyaddress", address);
            map.put("facultycourse", course);
            map.put("facultybatch", batch);
            map.put("gender", gender);
            map.put("date_time", originalDateTime);
        }

        ref.updateChildren(map).addOnSuccessListener(aVoid -> {
            Toast.makeText(this, "Details updated", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void setSpinnerSelection(Spinner spinner, String value) {
        if (value == null) return;
        ArrayAdapter adapter = (ArrayAdapter) spinner.getAdapter();
        if (adapter != null) {
            int pos = adapter.getPosition(value);
            if (pos >= 0) {
                spinner.setSelection(pos);
            }
        }
    }
}
