package com.archi.studentology;

import android.content.Intent;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AdminDashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 40, 40, 40);
        layout.setGravity(Gravity.CENTER);
        layout.setBackgroundColor(Color.rgb(245, 243, 250));

        TextView title = new TextView(this);
        title.setText("Admin Dashboard");
        title.setTextSize(26);
        title.setTextColor(Color.rgb(69, 39, 138));
        title.setGravity(Gravity.CENTER);
        title.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView welcome = new TextView(this);
        welcome.setText("Welcome, Admin!");
        welcome.setTextSize(18);
        welcome.setTextColor(Color.DKGRAY);
        welcome.setGravity(Gravity.CENTER);
        welcome.setPadding(0, 20, 0, 30);

        Button btnManageStudents = new Button(this);
        btnManageStudents.setText("Manage Students");
        btnManageStudents.setAllCaps(false);

        btnManageStudents.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AdminDashboardActivity.this,
                    ManageStudentActivity.class
            );
            startActivity(intent);
        });

        layout.addView(title);
        layout.addView(welcome);

        layout.addView(btnManageStudents,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                ));

        setContentView(layout);
    }
}