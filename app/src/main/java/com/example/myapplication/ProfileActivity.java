package com.example.myapplication;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileActivity extends AppCompatActivity {

    private LinearLayout layoutSpecificDetails;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        layoutSpecificDetails = findViewById(R.id.layout_specific_details);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            loadAndPopulateUserProfile(currentUser.getUid());
        } else {
            Toast.makeText(this, "No user logged in", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void loadAndPopulateUserProfile(String userId) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        DocumentReference userRef = db.collection("users").document(userId);

        userRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                DocumentSnapshot document = task.getResult();
                if (document != null && document.exists()) {
                    String role = document.getString("role");
                    if (role == null) {
                        role = document.getString("userType"); // Fallback for old data
                    }

                    layoutSpecificDetails.removeAllViews(); // Clear previous details

                    populateCommonDetails(document);
                    if (role != null) {
                        updateProfileTitle(role);
                        switch (role.toLowerCase()) {
                            case "student":
                                populateStudentDetails(document);
                                break;
                            case "guidance":
                                populateGuidanceDetails(document);
                                break;
                            case "sponsor":
                                populateSponsorDetails(document);
                                break;
                            default:
                                // Handle unknown role
                                break;
                        }
                    }
                } else {
                    Toast.makeText(ProfileActivity.this, "User data not found.", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(ProfileActivity.this, "Failed to fetch data.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateProfileTitle(String role) {
        TextView textViewProfileTitle = findViewById(R.id.textViewProfileTitle);
        String displayRole = role.substring(0, 1).toUpperCase() + role.substring(1).toLowerCase();
        textViewProfileTitle.setText(getString(R.string.profile_title, displayRole));
    }

    private void populateCommonDetails(DocumentSnapshot document) {
        TextView textViewName = findViewById(R.id.textViewName);
        TextView textViewEmail = findViewById(R.id.textViewEmail);
        TextView textViewMobile = findViewById(R.id.textViewMobile);

        String name = document.getString("name");
        if (name == null || name.trim().isEmpty()) {
            String firstName = document.getString("firstName") != null ? document.getString("firstName") : "";
            String lastName = document.getString("lastName") != null ? document.getString("lastName") : "";
            name = (firstName + " " + lastName).trim();
        }
        textViewName.setText(name.isEmpty() ? "N/A" : name);
        textViewEmail.setText(document.getString("email") != null ? document.getString("email") : "N/A");

        String mobile = document.getString("mobile");
        if (mobile == null || mobile.trim().isEmpty()) {
            mobile = document.getString("phone"); // Fallback to "phone"
        }
        textViewMobile.setText(mobile != null ? mobile : "N/A");
    }

    private void populateStudentDetails(DocumentSnapshot document) {
        addDetailView("Age", document.getString("age"));

        String education = document.getString("education");
        if (education == null || education.trim().isEmpty()) {
            education = document.getString("educationDetails"); // Fallback
        }
        addDetailView("Education", education);

        addDetailView("College Name", document.getString("collegeName"));
    }

    private void populateGuidanceDetails(DocumentSnapshot document) {
        addDetailView("Designation", document.getString("designation"));
    }

    private void populateSponsorDetails(DocumentSnapshot document) {
        addDetailView("Company", document.getString("companyName"));
        addDetailView("Sponsored Projects", document.getString("sponsoredProjects"));
    }

    private void addDetailView(String label, String value) {
        if (value == null || value.trim().isEmpty()) {
            return; // Don't add a view if there's no data
        }

        TextView labelView = new TextView(this);
        labelView.setText(getString(R.string.profile_detail_label, label));
        labelView.setTextColor(ContextCompat.getColor(this, android.R.color.white));
        labelView.setTextSize(16);
        layoutSpecificDetails.addView(labelView);

        TextView valueView = new TextView(this);
        valueView.setText(value);
        valueView.setTextColor(ContextCompat.getColor(this, android.R.color.white));
        valueView.setTextSize(20);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 16);
        valueView.setLayoutParams(params);
        layoutSpecificDetails.addView(valueView);
    }
}
