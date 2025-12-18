package com.example.myapplication;

import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ProjectDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project_detail);

        TextView textViewProjectTitleDetail = findViewById(R.id.textViewProjectTitleDetail);
        TextView textViewAuthor = findViewById(R.id.textViewAuthor);
        TextView textViewProjectDescriptionDetail = findViewById(R.id.textViewProjectDescriptionDetail);

        Project project = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            project = getIntent().getSerializableExtra("project", Project.class);
        } else {
            project = (Project) getIntent().getSerializableExtra("project");
        }

        if (project != null) {
            textViewProjectTitleDetail.setText(project.getTitle());
            textViewAuthor.setText("by " + project.getUserName());
            textViewProjectDescriptionDetail.setText(project.getDescription());
        }
    }
}
