package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class HomeActivity extends AppCompatActivity {

    private static final String TAG = "HomeActivity";
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        Button goToPostProjectButton = findViewById(R.id.buttonGoToPostProject);
        Button viewProjectsButton = findViewById(R.id.buttonViewProjects);
        Button myProfileButton = findViewById(R.id.buttonMyProfile);
        Button logoutButton = findViewById(R.id.buttonLogout);

        // Set visibility for the "Post a Project" button
        configurePostProjectButtonVisibility();

        goToPostProjectButton.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, ProjectPostingActivity.class);
            startActivity(intent);
        });

        viewProjectsButton.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, ProjectsActivity.class);
            startActivity(intent);
        });

        myProfileButton.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
            startActivity(intent);
        });

        logoutButton.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(HomeActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void configurePostProjectButtonVisibility() {
        Button goToPostProjectButton = findViewById(R.id.buttonGoToPostProject);
        goToPostProjectButton.setVisibility(View.GONE); // Hide by default

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            DocumentReference userRef = db.collection("users").document(currentUser.getUid());
            userRef.get().addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    DocumentSnapshot document = task.getResult();
                    if (document != null && document.exists()) {
                        String role = determineUserRole(document);
                        if (role != null && !"guidance".equalsIgnoreCase(role) && !"sponsor".equalsIgnoreCase(role)) {
                            goToPostProjectButton.setVisibility(View.VISIBLE);
                        }
                    }
                }
            });
        }
    }

    private String determineUserRole(DocumentSnapshot document) {
        String role = document.getString("role");
        if (role == null) {
            role = document.getString("userType"); // Fallback for old data
        }
        // Intelligent Role Inference
        if (role == null) {
            if (document.contains("collegeName") || document.contains("age")) {
                role = "student";
            } else if (document.contains("company") || document.contains("companyName")) {
                role = "sponsor";
            } else if (document.contains("designation")) {
                role = "guidance";
            }
        }
        return role;
    }
}
