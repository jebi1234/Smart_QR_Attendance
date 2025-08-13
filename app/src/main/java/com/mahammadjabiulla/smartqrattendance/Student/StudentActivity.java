package com.mahammadjabiulla.smartqrattendance.Student;

import android.app.DatePickerDialog;
import android.content.SharedPreferences;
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
import com.mahammadjabiulla.smartqrattendance.*;

import java.util.*;

public class StudentActivity extends AppCompatActivity {

    private EditText editTextRollNo;
    private Spinner spinnerCourse, spinnerBatch;
    private TextView textViewFromDate, textViewToDate;
    private TextView textViewCounts;
    private Button btnFetchAttendance,btnlogoout,btnmonthattedance;

    private RecyclerView recyclerView;
    private AttendanceStatusAdapter adapter;
    SharedPreferences sharedPreferences;

    private final List<AttendanceStatusModel> attendanceList = new ArrayList<>();
    private String selectedCourse = "", selectedBatch = "";
    private String fromDate = "", toDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student);

        editTextRollNo = findViewById(R.id.editTextRollNo);
        spinnerCourse = findViewById(R.id.spinnerstdCourse);
        spinnerBatch = findViewById(R.id.spinnerstdBatch);
        textViewFromDate = findViewById(R.id.textViewFromDate);
        textViewToDate = findViewById(R.id.textViewToDate);
        textViewCounts = findViewById(R.id.textViewCounts);
        btnFetchAttendance = findViewById(R.id.btnFetchAttendance);
        recyclerView = findViewById(R.id.recyclerViewAttendance);
        btnlogoout = findViewById(R.id.btnlogout);


        btnmonthattedance = findViewById(R.id.btnmonthattendance);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AttendanceStatusAdapter(
                this,
                attendanceList,
                model -> {
                    String msg = "Date: " + model.getDate() + "\nStatus: " + model.getStatus();
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                },
                "StudentActivity" // <-- Pass source activity string
        );

        recyclerView.setAdapter(adapter);

        loadCourses();

        textViewFromDate.setOnClickListener(v -> showDatePickerDialog(true));
        textViewToDate.setOnClickListener(v -> showDatePickerDialog(false));

        btnFetchAttendance.setOnClickListener(v -> {
            fetchAttendanceData();

        });

        btnlogoout.setOnClickListener(v -> {
            LoginActivity.logoutUser(StudentActivity.this);
        });
        btnmonthattedance.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(StudentActivity.this, "Month attendace", Toast.LENGTH_SHORT).show();

            }
        });

    }
    private void showDatePickerDialog(boolean isFromDate) {
        final Calendar calendar = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    String selected = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                    if (isFromDate) {
                        fromDate = selected;
                        textViewFromDate.setText(selected);
                    } else {
                        toDate = selected;
                        textViewToDate.setText(selected);
                    }
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private void loadCourses() {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Admin");
        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Set<String> courses = new HashSet<>();
                for (DataSnapshot snap : snapshot.getChildren()) {
                    courses.add(snap.getKey());
                }
                ArrayAdapter<String> courseAdapter = new ArrayAdapter<>(StudentActivity.this,
                        android.R.layout.simple_spinner_item, new ArrayList<>(courses));
                courseAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerCourse.setAdapter(courseAdapter);

                spinnerCourse.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                        selectedCourse = parent.getItemAtPosition(position).toString();
                        loadBatches(selectedCourse);
                    }
                    @Override public void onNothingSelected(AdapterView<?> parent) {}
                });
            }

            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void loadBatches(String course) {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Admin").child(course);
        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
                Set<String> batches = new HashSet<>();
                for (DataSnapshot snap : snapshot.getChildren()) {
                    batches.add(snap.getKey());
                }
                ArrayAdapter<String> batchAdapter = new ArrayAdapter<>(StudentActivity.this,
                        android.R.layout.simple_spinner_item, new ArrayList<>(batches));
                batchAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerBatch.setAdapter(batchAdapter);

                spinnerBatch.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                        selectedBatch = parent.getItemAtPosition(position).toString();
                    }
                    @Override public void onNothingSelected(AdapterView<?> parent) {}
                });
            }

            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void fetchAttendanceData() {
        String rollNo = editTextRollNo.getText().toString().trim();
        if (rollNo.isEmpty() || selectedCourse.isEmpty() || selectedBatch.isEmpty()
                || fromDate.isEmpty() || toDate.isEmpty()) {
            Toast.makeText(this, "Please enter all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        attendanceList.clear();
        adapter.notifyDataSetChanged();
        textViewCounts.setText(""); // clear count

        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("Attendance")
                .child(selectedCourse)
                .child(selectedBatch);

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int presentCount = 0;
                int absentCount = 0;

                for (DataSnapshot dateSnap : snapshot.getChildren()) {
                    String dateKey = dateSnap.getKey();
                    if (isDateInRange(dateKey, fromDate, toDate)) {
                        DataSnapshot studentSnap = dateSnap.child(rollNo);
                        if (studentSnap.exists()) {
                            String name = studentSnap.child("name").getValue(String.class);
                            String status = studentSnap.child("status").getValue(String.class);
                            String gender = studentSnap.hasChild("gender") ?
                                    studentSnap.child("gender").getValue(String.class) : "Unknown";

                            if (status != null) {
                                if (status.equalsIgnoreCase("Present")) presentCount++;
                                else if (status.equalsIgnoreCase("Absent")) absentCount++;
                            }

                            attendanceList.add(new AttendanceStatusModel(name, rollNo, status, gender, dateKey, studentSnap.child("contactno").getValue(String.class), studentSnap.child("email").getValue(String.class)));
                        }
                    }
                }

                if (attendanceList.isEmpty()) {
                    Toast.makeText(StudentActivity.this, "No records present", Toast.LENGTH_SHORT).show();
                }

                String summary = "Total Class Present: " + presentCount + " | Absent: " + absentCount;
                textViewCounts.setText(summary);
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(StudentActivity.this, "Failed to load attendance", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private boolean isDateInRange(String date, String from, String to) {
        return date.compareTo(from) >= 0 && date.compareTo(to) <= 0;
    }
}
