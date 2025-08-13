package com.mahammadjabiulla.smartqrattendance.Admin;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Log; // Good for debugging
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.mahammadjabiulla.smartqrattendance.R;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map; // Using Map interface


public class AddStudentActivity extends AppCompatActivity implements AdapterView.OnItemSelectedListener {

    private static final String TAG = "AddStudentActivity"; // For logging

    private Button btnaddstudent;
    private EditText studentname, rollno, contactno, emailid, batch,address;
    private Spinner SpinnerCourse;
    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private RadioGroup genderGroup;
    private RadioButton radioMale,radioFemale;



    // These will store the values fetched right before saving
    private String currentStudentName, currentRollNo, currentContactNo, currentEmailId, currentBatch, currentCourse,gender="",currentAddress;

    //private final String[] selectCourse = new String[]{"Java", "Python", "Android Development", "AI|ML", "Web Development","MS Office"};
    private ArrayAdapter<String> courseAdapter;
    private ArrayList<String> courseList = new ArrayList<>();

    private DatabaseReference AdminRef,courseRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_student);

        SpinnerCourse = (Spinner) findViewById(R.id.selectcourse);
        studentname = (EditText) findViewById(R.id.studentname);
        rollno = (EditText) findViewById(R.id.rollno);
        contactno = (EditText) findViewById(R.id.contactno);
        emailid = (EditText) findViewById(R.id.email);
        batch = (EditText) findViewById(R.id.batch);
        address = (EditText) findViewById(R.id.address);
        btnaddstudent = findViewById(R.id.btnaddstudent);

        genderGroup = findViewById(R.id.genderGroup);
        radioMale = findViewById(R.id.radioMale);
        radioFemale = findViewById(R.id.radioFemale);

        courseAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, courseList);
        courseAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        SpinnerCourse.setAdapter(courseAdapter);
        SpinnerCourse.setOnItemSelectedListener(this); // Listener is set, good.

        // Initialize Firebase reference
        AdminRef = FirebaseDatabase.getInstance().getReference().child("Admin");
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
                Toast.makeText(AddStudentActivity.this, "Failed to load courses", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Firebase error: " + error.getMessage());
            }
        });

        btnaddstudent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Fetch values from EditTexts and Spinner right before validation and saving
                currentStudentName = studentname.getText().toString().trim();
                currentRollNo = rollno.getText().toString().trim();
                currentContactNo = contactno.getText().toString().trim();
                currentEmailId = emailid.getText().toString().trim();
                currentBatch = batch.getText().toString().trim();
                currentAddress = address.getText().toString().trim();

                int selectedId = genderGroup.getCheckedRadioButtonId();
                if (selectedId != -1) {
                    RadioButton selectedRadioButton = findViewById(selectedId);
                    gender = selectedRadioButton.getText().toString();
                }

                if (SpinnerCourse.getSelectedItem() != null) {
                    currentCourse = SpinnerCourse.getSelectedItem().toString();
                } else {
                    Toast.makeText(AddStudentActivity.this, "Please select a course.", Toast.LENGTH_SHORT).show();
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
        postMap.put("studentname", currentStudentName);
        postMap.put("rollno", currentRollNo);
        postMap.put("contactno", currentContactNo);
        postMap.put("email", currentEmailId);
        postMap.put("course", currentCourse);
        postMap.put("batch", currentBatch);
        postMap.put("gender",gender);
        postMap.put("address",currentAddress);
        postMap.put("date_time", postRandomName);
        postMap.put("counter", 0);

        AdminRef.child(currentCourse).child(currentBatch).child(postRandomName).updateChildren(postMap)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            Toast.makeText(AddStudentActivity.this, "Student Details added successfully", Toast.LENGTH_SHORT).show();
                            // Optionally clear fields or navigate
                            studentname.setText("");
                            rollno.setText("");
                            contactno.setText("");
                            emailid.setText("");
                            batch.setText("");
                            genderGroup.clearCheck();
                            SpinnerCourse.setSelection(0); // Reset spinner
                        } else {
                            String errorMsg = "Error Occurred while updating student details";
                            if (task.getException() != null) {
                                errorMsg += ": " + task.getException().getMessage();
                                Log.e(TAG, "Firebase updateChildren failed", task.getException());
                            }
                            Toast.makeText(AddStudentActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private boolean checkValues() {
        // Values are now fetched and assigned to class members in onClick

        if (TextUtils.isEmpty(currentStudentName) || TextUtils.isEmpty(currentRollNo)
                || TextUtils.isEmpty(currentContactNo) || TextUtils.isEmpty(currentEmailId)
                || TextUtils.isEmpty(currentBatch) || TextUtils.isEmpty(currentCourse) || TextUtils.isEmpty(gender)
                || contactno.length()!=10 || TextUtils.isEmpty(currentAddress)) // Also check currentCourse
        {
            Toast.makeText(this, "Enter all required fields, including batch and ensure a course is selected.", Toast.LENGTH_LONG).show();
            return false;
        }

        return true;
    }

    @Override
    public void onItemSelected(AdapterView<?> adapterView, View view, int position, long id) {
        // This method is called when an item is selected from the spinner.
        // You can update a temporary variable here if you want immediate feedback,
        // but the definitive value for saving should be taken at the moment of the button click.
        String item = adapterView.getItemAtPosition(position).toString();
        // Toast.makeText(this, "Selected: " + item, Toast.LENGTH_SHORT).show(); // For debugging
        Log.d(TAG, "Spinner item selected: " + item);
    }

    @Override
    public void onNothingSelected(AdapterView<?> adapterView) {
        // Usually not critical to handle for a spinner with default selection
    }

}