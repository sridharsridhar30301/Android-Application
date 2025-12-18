package com.example.myapplication;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ProjectPostingActivity extends AppCompatActivity {

    private static final String TAG = "ProjectPostingActivity";
    private EditText editTextProjectTitle;
    private EditText editTextProjectDescription;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project_posting);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        editTextProjectTitle = findViewById(R.id.editTextProjectTitle);
        editTextProjectDescription = findViewById(R.id.editTextProjectDescription);
        Button buttonPostProject = findViewById(R.id.buttonPostProject);

        buttonPostProject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String projectTitle = editTextProjectTitle.getText().toString();
                String projectDescription = editTextProjectDescription.getText().toString();
                FirebaseUser currentUser = mAuth.getCurrentUser();

                if (currentUser != null && !projectTitle.isEmpty() && !projectDescription.isEmpty()) {
                    String userId = currentUser.getUid();

                    db.collection("users").document(userId).get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                        @Override
                        public void onSuccess(DocumentSnapshot documentSnapshot) {
                            if (documentSnapshot.exists()) {
                                String userName = documentSnapshot.getString("name");

                                Map<String, Object> project = new HashMap<>();
                                project.put("title", projectTitle);
                                project.put("description", projectDescription);
                                project.put("userId", userId);
                                project.put("userName", userName);

                                db.collection("projects")
                                        .add(project)
                                        .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                                            @Override
                                            public void onSuccess(DocumentReference documentReference) {
                                                Log.d(TAG, "DocumentSnapshot added with ID: " + documentReference.getId());
                                                Toast.makeText(ProjectPostingActivity.this, "Project posted successfully!", Toast.LENGTH_SHORT).show();
                                                finish(); // Go back to the previous screen
                                            }
                                        })
                                        .addOnFailureListener(new OnFailureListener() {
                                            @Override
                                            public void onFailure(@NonNull Exception e) {
                                                Log.w(TAG, "Error adding document", e);
                                                Toast.makeText(ProjectPostingActivity.this, "Error posting project.", Toast.LENGTH_SHORT).show();
                                            }
                                        });
                            }
                        }
                    });

                } else {
                    Toast.makeText(ProjectPostingActivity.this, "Please fill out all fields.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
