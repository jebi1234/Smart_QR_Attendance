package com.mahammadjabiulla.smartqrattendance;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences; // ✅ Added
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.firebase.database.*;
import com.mahammadjabiulla.smartqrattendance.Admin.AdminActivity;
import com.mahammadjabiulla.smartqrattendance.Faculty.FacultyActivity;
import com.mahammadjabiulla.smartqrattendance.Student.StudentActivity;

public class LoginActivity extends AppCompatActivity implements AdapterView.OnItemSelectedListener {

    private String[] roles = {"Select your role", "admin", "faculty", "student"};

    private EditText usernameEditText, passwordEditText;
    private Spinner roleSpinner;
    private Button loginButton;

    private String selectedRole = "";

    // ✅ SharedPreferences for storing login
    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "LoginPrefs";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        usernameEditText = findViewById(R.id.username);
        passwordEditText = findViewById(R.id.password);
        roleSpinner = findViewById(R.id.login_spinner);
        loginButton = findViewById(R.id.continuee);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, roles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        roleSpinner.setAdapter(adapter);
        roleSpinner.setOnItemSelectedListener(this);

        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE); // ✅
        checkAutoLogin(); // ✅ auto-login if previously saved

        loginButton.setOnClickListener(v -> {
            if (!isConnected()) {
                Toast.makeText(this, "No internet connection", Toast.LENGTH_SHORT).show();
            } else {
                validateLogin();
            }
        });

        ensureAccountFolderExists();
    }

    private void checkAutoLogin() {  // ✅
        String savedUsername = sharedPreferences.getString("username", null);
        String savedPassword = sharedPreferences.getString("password", null);
        String savedRole = sharedPreferences.getString("role", null);

        if (savedUsername != null && savedPassword != null && savedRole != null) {
            usernameEditText.setText(savedUsername);
            passwordEditText.setText(savedPassword);
            selectedRole = savedRole;

            navigateToDashboard(savedRole);
        }
    }

    private void saveLogin(String username, String password, String role) {  // ✅
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("username", username);
        editor.putString("password", password);
        editor.putString("role", role);
        editor.apply();
    }

    private void ensureAccountFolderExists() {
        DatabaseReference accountRef = FirebaseDatabase.getInstance().getReference("account");
        accountRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    accountRef.setValue("").addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(LoginActivity.this, "'account' folder created. Add users manually.", Toast.LENGTH_LONG).show();
                        }
                    });
                }
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "Account folder check failed: " + error.getMessage());
            }
        });
    }

    private void validateLogin() {
        String username = usernameEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Enter both username and password", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedRole.equals("Select your role") || selectedRole.isEmpty()) {
            Toast.makeText(this, "Please select your role", Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseReference userRef = FirebaseDatabase.getInstance()
                .getReference("Accounts")
                .child(selectedRole)
                .child(username);

        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    Toast.makeText(LoginActivity.this, "User not found", Toast.LENGTH_SHORT).show();
                    return;
                }

                String dbPassword = snapshot.child("password").getValue(String.class);
                if (password.equals(dbPassword)) {
                    saveLogin(username, password, selectedRole);  // ✅ save login on success
                    navigateToDashboard(selectedRole);
                } else {
                    Toast.makeText(LoginActivity.this, "Incorrect password", Toast.LENGTH_SHORT).show();
                }
            }

            @Override public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(LoginActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void navigateToDashboard(String role) {
        Intent intent;
        switch (role) {
            case "admin":
                intent = new Intent(this, AdminActivity.class);
                break;
            case "faculty":
                intent = new Intent(this, FacultyActivity.class);
                break;
            case "student":
                intent = new Intent(this, StudentActivity.class);
                break;
            default:
                Toast.makeText(this, "Invalid role selected", Toast.LENGTH_SHORT).show();
                return;
        }

        startActivity(intent);
        finish();
    }

    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
        selectedRole = roles[position];
    }

    @Override
    public void onNothingSelected(AdapterView<?> parent) {
        selectedRole = "";
    }
    public static void logoutUser(Context context) {
        SharedPreferences preferences = context.getSharedPreferences("LoginPrefs", MODE_PRIVATE);
        preferences.edit().clear().apply();

        // Navigate back to LoginActivity
        Intent intent = new Intent(context, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
    }

    private boolean isConnected() {
        try {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkInfo nInfo = cm.getActiveNetworkInfo();
            return nInfo != null && nInfo.isConnected();
        } catch (Exception e) {
            Log.e("Connectivity", "Check failed: " + e.getMessage());
            return false;
        }
    }
}
