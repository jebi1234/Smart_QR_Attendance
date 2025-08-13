package com.mahammadjabiulla.smartqrattendance.Admin;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.mahammadjabiulla.smartqrattendance.R;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AddFacultyActivity extends AppCompatActivity implements AdapterView.OnItemSelectedListener {

    private static final String TAG = "AddFacultyActivity"; // For logging

    private Button btnaddfaculty;
    private EditText facultyname, facultyid, facultycontactno, facultyemailid, facultybatch,facultyaddress;
    private Spinner SpinnerCourse;
    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private RadioGroup genderGroup;
    private RadioButton radioMale,radioFemale;

    // These will store the values fetched right before saving
    private String facultyName, facultyId, facultyContactNo, facultyEmailId, facultyBatch, facultyCourse,gender="",facultyAddress;

    private ArrayAdapter<String> courseAdapter;
    private ArrayList<String> courseList = new ArrayList<>();

    private DatabaseReference FacultyRef,courseRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_faculty);

        SpinnerCourse = (Spinner) findViewById(R.id.selectfacultycourse);
        facultyname = (EditText) findViewById(R.id.facultyname);
        facultyid = (EditText) findViewById(R.id.facultyid);
            facultycontactno = (EditText) findViewById(R.id.facultycontactno);
        facultyemailid = (EditText) findViewById(R.id.facultyemailid);
        facultybatch = (EditText) findViewById(R.id.facultybatch);
        facultyaddress = (EditText) findViewById(R.id.facultyaddress);
        btnaddfaculty = findViewById(R.id.btnaddfaculty);

        genderGroup = findViewById(R.id.genderGroup);
        radioMale = findViewById(R.id.radioMale);
        radioFemale = findViewById(R.id.radioFemale);

        courseAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, courseList);
        courseAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        SpinnerCourse.setAdapter(courseAdapter);
        SpinnerCourse.setOnItemSelectedListener(this); // Listener is set, good.

        // Initialize Firebase reference
        FacultyRef = FirebaseDatabase.getInstance().getReference().child("Faculty");
        courseRef = FirebaseDatabase.getInstance().getReference().child("Courses");

        courseRef.addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
            @Override
            public void onDataChange(@NonNull com.google.firebase.database.DataSnapshot snapshot) {
                courseList.clear();
                for (com.google.firebase.database.DataSnapshot childSnapshot : snapshot.getChildren()) {
                    String courseName = childSnapshot.getKey();
                    courseList.add(courseName);
                }
                courseAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull com.google.firebase.database.DatabaseError error) {
                Toast.makeText(AddFacultyActivity.this, "Failed to load courses", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Firebase error: " + error.getMessage());
            }
        });

        btnaddfaculty.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Fetch values from EditTexts and Spinner right before validation and saving
                facultyName = facultyname.getText().toString().trim();
                facultyId = facultyid.getText().toString().trim();
                facultyContactNo = facultycontactno.getText().toString().trim();
                facultyEmailId = facultyemailid.getText().toString().trim();
                facultyBatch = facultybatch.getText().toString().trim();
                facultyAddress = facultyaddress.getText().toString().trim();

                int selectedId = genderGroup.getCheckedRadioButtonId();
                if (selectedId != -1) {
                    RadioButton selectedRadioButton = findViewById(selectedId);
                    gender = selectedRadioButton.getText().toString();
                }

                if (SpinnerCourse.getSelectedItem() != null) {
                    facultyCourse = SpinnerCourse.getSelectedItem().toString();
                } else {
                    Toast.makeText(AddFacultyActivity.this, "Please select a course.", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Spinner getSelectedItem() is null.");
                    return; // Don't proceed if course is not selected
                }

                if (checkValues()) {
                    UpdateDetailsToFirebase();
                }
            }
        });
    }

    private void UpdateDetailsToFirebase() {
        Calendar calFordDate = Calendar.getInstance();
        SimpleDateFormat currentDate = new SimpleDateFormat("dd-MMM-yyyy", Locale.US);
        String saveCurrentDate = currentDate.format(calFordDate.getTime());

        Calendar calFordTime = Calendar.getInstance();
        SimpleDateFormat currentTime = new SimpleDateFormat("hh:mm:ss");
        String saveCurrentTime = currentTime.format(calFordTime.getTime());

        String postRandomName = saveCurrentDate + saveCurrentTime;

        Map<String, Object> postMap = new HashMap<>();
        postMap.put("facultyname", facultyName);
        postMap.put("facultyid", facultyId);
        postMap.put("facultycontactno", facultyContactNo);
        postMap.put("facultyemailid", facultyEmailId);
        postMap.put("facultycourse", facultyCourse);
        postMap.put("facultybatch", facultyBatch);
        postMap.put("gender",gender);
        postMap.put("facultyaddress",facultyAddress);
        postMap.put("date_time", postRandomName);


        FacultyRef.child(facultyCourse).child(facultyBatch).child(postRandomName).updateChildren(postMap)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            Toast.makeText(AddFacultyActivity.this, "Faculty Details added successfully", Toast.LENGTH_SHORT).show();
                            // Optionally clear fields or navigate
                            facultyname.setText("");
                            facultyid.setText("");
                            facultycontactno.setText("");
                            facultyemailid.setText("");
                            facultybatch.setText("");
                            facultyaddress.setText("");
                            genderGroup.clearCheck();
                            SpinnerCourse.setSelection(0); // Reset spinner
                        } else {
                            String errorMsg = "Error Occurred while updating student details";
                            if (task.getException() != null) {
                                errorMsg += ": " + task.getException().getMessage();
                                Log.e(TAG, "Firebase updateChildren failed", task.getException());
                            }
                            Toast.makeText(AddFacultyActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private boolean checkValues() {

        if (TextUtils.isEmpty(facultyName) || TextUtils.isEmpty(facultyId) || TextUtils.isEmpty(facultyContactNo) ||
                TextUtils.isEmpty(facultyEmailId) || TextUtils.isEmpty(facultyBatch) || facultyContactNo.length()!=10 ) // Also check currentCourse
        {
            Toast.makeText(this, "Enter all required fields.. ): ", Toast.LENGTH_LONG).show();
            return false;
        }

        return true;
    }

    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

    }

    @Override
    public void onNothingSelected(AdapterView<?> parent) {

    }
}