package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class GuidanceRegistrationActivity extends AppCompatActivity {

    private TextInputLayout textFieldFirstName, textFieldLastName, textFieldDesignation, textFieldMobile, textFieldEmail, textFieldPassword, textFieldConfirmPassword;
    private CheckBox checkboxTerms;
    private Button buttonRegister;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_guidance_registration);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        textFieldFirstName = findViewById(R.id.textFieldFirstName);
        textFieldLastName = findViewById(R.id.textFieldLastName);
        textFieldDesignation = findViewById(R.id.textFieldDesignation);
        textFieldMobile = findViewById(R.id.textFieldMobile);
        textFieldEmail = findViewById(R.id.textFieldEmail);
        textFieldPassword = findViewById(R.id.textFieldPassword);
        textFieldConfirmPassword = findViewById(R.id.textFieldConfirmPassword);
        checkboxTerms = findViewById(R.id.checkboxTerms);
        buttonRegister = findViewById(R.id.buttonRegister);

        buttonRegister.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        String firstName = Objects.requireNonNull(textFieldFirstName.getEditText()).getText().toString().trim();
        String lastName = Objects.requireNonNull(textFieldLastName.getEditText()).getText().toString().trim();
        String designation = Objects.requireNonNull(textFieldDesignation.getEditText()).getText().toString().trim();
        String mobile = Objects.requireNonNull(textFieldMobile.getEditText()).getText().toString().trim();
        String email = Objects.requireNonNull(textFieldEmail.getEditText()).getText().toString().trim();
        String password = Objects.requireNonNull(textFieldPassword.getEditText()).getText().toString().trim();
        String confirmPassword = Objects.requireNonNull(textFieldConfirmPassword.getEditText()).getText().toString().trim();

        if (firstName.isEmpty() || lastName.isEmpty() || designation.isEmpty() || mobile.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(GuidanceRegistrationActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            textFieldConfirmPassword.setError("Passwords do not match");
            return;
        }

        if (!checkboxTerms.isChecked()) {
            Toast.makeText(GuidanceRegistrationActivity.this, "Please agree to the Terms of Service", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            String userId = user.getUid();
                            Map<String, Object> userMap = new LinkedHashMap<>();
                            userMap.put("firstName", firstName);
                            userMap.put("lastName", lastName);
                            userMap.put("designation", designation);
                            userMap.put("mobile", mobile);
                            userMap.put("email", email);
                            userMap.put("role", "guidance"); // Corrected key to 'role'

                            db.collection("users").document(userId).set(userMap)
                                    .addOnSuccessListener(aVoid -> {
                                        Toast.makeText(GuidanceRegistrationActivity.this, "Registration successful", Toast.LENGTH_SHORT).show();
                                        // Redirect to login or home
                                        Intent intent = new Intent(GuidanceRegistrationActivity.this, LoginActivity.class);
                                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                                        startActivity(intent);
                                        finish();
                                    })
                                    .addOnFailureListener(e -> Toast.makeText(GuidanceRegistrationActivity.this, "Error saving user data.", Toast.LENGTH_SHORT).show());
                        }
                    } else {
                        Toast.makeText(GuidanceRegistrationActivity.this, "Authentication failed: " + Objects.requireNonNull(task.getException()).getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}
