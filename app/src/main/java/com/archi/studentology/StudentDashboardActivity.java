
package com.archi.studentology;

import android.content.Intent;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class StudentDashboardActivity extends AppCompatActivity {

    private FrameLayout root;
    private FrameLayout contentContainer;
    private LinearLayout bottomNavigation;

    private final int purple = Color.rgb(108, 66, 193);
    private final int background = Color.rgb(245, 243, 250);
    private final int darkText = Color.rgb(55, 45, 70);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Root layout
        root = new FrameLayout(this);
        root.setBackgroundColor(background);

        // Main content area
        contentContainer = new FrameLayout(this);

        FrameLayout.LayoutParams contentParams =
                new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT
                );

        // Leave space for bottom navigation
        contentParams.bottomMargin = dp(75);

        root.addView(contentContainer, contentParams);

        // Bottom Navigation
        bottomNavigation = new LinearLayout(this);
        bottomNavigation.setOrientation(LinearLayout.HORIZONTAL);
        bottomNavigation.setBackgroundColor(Color.WHITE);
        bottomNavigation.setElevation(dp(8));

        FrameLayout.LayoutParams navParams =
                new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        dp(75),
                        Gravity.BOTTOM
                );

        root.addView(bottomNavigation, navParams);

        // Default screen
        showHome();

        // Navigation tabs
        addNavItem("⌂", "Home", () -> showHome());
        addNavItem("📚", "Courses", () -> showCourses());
        addNavItem("🔔", "Notifications", () -> showNotifications());
        addNavItem("👤", "Profile", () -> openProfile());

        // Profile icon - top right
        ImageView profileIcon = new ImageView(this);

        profileIcon.setImageResource(
                android.R.drawable.ic_menu_myplaces
        );

        profileIcon.setColorFilter(Color.WHITE);
        profileIcon.setBackgroundColor(purple);
        profileIcon.setPadding(dp(12), dp(12), dp(12), dp(12));
        profileIcon.setClickable(true);
        profileIcon.setFocusable(true);
        profileIcon.setContentDescription("My Profile");

        int iconSize = dp(52);

        FrameLayout.LayoutParams profileParams =
                new FrameLayout.LayoutParams(
                        iconSize,
                        iconSize,
                        Gravity.TOP | Gravity.END
                );

        profileParams.setMargins(0, dp(20), dp(20), 0);

        root.addView(profileIcon, profileParams);

        profileIcon.setOnClickListener(v -> openProfile());

        setContentView(root);
    }

    // HOME SCREEN
    private void showHome() {

        contentContainer.removeAllViews();

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(dp(30), dp(30), dp(30), dp(30));

        TextView title = new TextView(this);
        title.setText("Student Dashboard");
        title.setTextSize(28);
        title.setTextColor(Color.rgb(69, 39, 138));
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);

        TextView welcome = new TextView(this);
        welcome.setText("Welcome, Student!");
        welcome.setTextSize(20);
        welcome.setTextColor(darkText);
        welcome.setGravity(Gravity.CENTER);
        welcome.setPadding(0, dp(30), 0, dp(30));

        Button btnLogout = new Button(this);
        btnLogout.setText("Logout");

        btnLogout.setOnClickListener(v -> logout());

        layout.addView(title);
        layout.addView(welcome);
        layout.addView(btnLogout);

        contentContainer.addView(layout);
    }

    // COURSES SCREEN
    private void showCourses() {

        contentContainer.removeAllViews();

        TextView coursesText = new TextView(this);
        coursesText.setText("📚\n\nCourses\n\nYour courses will appear here.");
        coursesText.setTextSize(23);
        coursesText.setTextColor(purple);
        coursesText.setGravity(Gravity.CENTER);

        contentContainer.addView(coursesText);
    }

    // NOTIFICATIONS SCREEN
    private void showNotifications() {

        contentContainer.removeAllViews();

        TextView notificationText = new TextView(this);
        notificationText.setText("🔔\n\nNotifications\n\nNo notifications yet.");
        notificationText.setTextSize(23);
        notificationText.setTextColor(purple);
        notificationText.setGravity(Gravity.CENTER);

        contentContainer.addView(notificationText);
    }

    // PROFILE SCREEN
    private void openProfile() {

        Intent intent = new Intent(
                StudentDashboardActivity.this,
                MyProfileActivity.class
        );

        startActivity(intent);
    }

    // ADD BOTTOM NAVIGATION ITEM
    private void addNavItem(String icon, String label, Runnable action) {

        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER);
        item.setClickable(true);
        item.setFocusable(true);

        TextView iconView = new TextView(this);
        iconView.setText(icon);
        iconView.setTextSize(22);
        iconView.setGravity(Gravity.CENTER);

        TextView labelView = new TextView(this);
        labelView.setText(label);
        labelView.setTextSize(12);
        labelView.setTextColor(darkText);
        labelView.setGravity(Gravity.CENTER);

        item.addView(iconView);
        item.addView(labelView);

        LinearLayout.LayoutParams itemParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        1
                );

        bottomNavigation.addView(item, itemParams);

        item.setOnClickListener(v -> action.run());
    }

    // LOGOUT
    private void logout() {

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
    }

    // Convert dp to pixels
    private int dp(int value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }
}
