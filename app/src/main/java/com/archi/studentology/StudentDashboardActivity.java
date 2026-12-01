
package com.archi.studentology;

import android.content.Intent;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class StudentDashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Root layout
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(245, 243, 250));

        // Center dashboard content
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(40, 40, 40, 40);

        // Dashboard Title
        TextView title = new TextView(this);
        title.setText("Student Dashboard");
        title.setTextSize(28);
        title.setTextColor(Color.rgb(69, 39, 138));
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setGravity(Gravity.CENTER);

        // Welcome Text
        TextView welcome = new TextView(this);
        welcome.setText("Welcome, Student!");
        welcome.setTextSize(20);
        welcome.setTextColor(Color.DKGRAY);
        welcome.setGravity(Gravity.CENTER);
        welcome.setPadding(0, 30, 0, 30);

        // Logout Button
        Button btnLogout = new Button(this);
        btnLogout.setText("Logout");

        btnLogout.setOnClickListener(v -> {

            FirebaseAuth.getInstance().signOut();

            Intent intent = new Intent(
                    StudentDashboardActivity.this,
                    loginActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
        });

        // Add center views
        layout.addView(title);
        layout.addView(welcome);
        layout.addView(btnLogout);

        // Center layout inside root
        FrameLayout.LayoutParams centerParams =
                new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT
                );

        root.addView(layout, centerParams);

        // Profile Icon - Top Right
        ImageView profileIcon = new ImageView(this);
        profileIcon.setImageResource(android.R.drawable.ic_menu_myplaces);
        profileIcon.setColorFilter(Color.WHITE);
        profileIcon.setBackgroundColor(Color.rgb(108, 66, 193));
        profileIcon.setPadding(12, 12, 12, 12);
        profileIcon.setClickable(true);
        profileIcon.setFocusable(true);
        profileIcon.setContentDescription("My Profile");

        int iconSize = (int) (52 * getResources()
                .getDisplayMetrics().density);

        FrameLayout.LayoutParams profileParams =
                new FrameLayout.LayoutParams(
                        iconSize,
                        iconSize,
                        Gravity.TOP | Gravity.END
                );

        profileParams.setMargins(0, 20, 20, 0);

        root.addView(profileIcon, profileParams);

        // Open Profile on icon click
        profileIcon.setOnClickListener(v -> {

            Intent intent = new Intent(
                    StudentDashboardActivity.this,
                    MyProfileActivity.class
            );

            startActivity(intent);
        });

        setContentView(root);
    }
}
