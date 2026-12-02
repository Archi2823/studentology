
package com.archi.studentology;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class StudentDashboardActivity extends AppCompatActivity {

    private FrameLayout root;
    private FrameLayout contentContainer;
    private LinearLayout bottomNavigation;

    private final int purple = Color.rgb(108, 66, 193);
    private final int background = Color.rgb(245, 243, 250);
    private final int darkText = Color.rgb(55, 45, 70);
    private final int mutedText = Color.rgb(125, 120, 135);

    // Track which screen is currently open
    private boolean isHomeScreen = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        root = new FrameLayout(this);
        root.setBackgroundColor(background);

        // Main content
        contentContainer = new FrameLayout(this);

        FrameLayout.LayoutParams contentParams =
                new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT
                );

        contentParams.bottomMargin = dp(75);

        root.addView(contentContainer, contentParams);

        // Bottom Navigation
        bottomNavigation = new LinearLayout(this);
        bottomNavigation.setOrientation(LinearLayout.HORIZONTAL);
        bottomNavigation.setGravity(Gravity.CENTER);
        bottomNavigation.setBackgroundColor(Color.WHITE);
        bottomNavigation.setElevation(dp(8));

        FrameLayout.LayoutParams navParams =
                new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        dp(75),
                        Gravity.BOTTOM
                );

        root.addView(bottomNavigation, navParams);

        // Navigation items
        addNavItem("⌂", "Home", this::showHome);
        addNavItem("📚", "Courses", this::showCourses);
        addNavItem("🔔", "Notifications", this::showNotifications);
        addNavItem("👤", "Profile", this::openProfile);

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

        FrameLayout.LayoutParams profileParams =
                new FrameLayout.LayoutParams(
                        dp(48),
                        dp(48),
                        Gravity.TOP | Gravity.END
                );

        profileParams.setMargins(0, dp(18), dp(18), 0);
        root.addView(profileIcon, profileParams);

        profileIcon.setOnClickListener(v -> openProfile());

        setContentView(root);

        // Initial dashboard
        showHome();

        // Handle Android Back button and gesture
        getOnBackPressedDispatcher().addCallback(
                this,
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {

                        if (!isHomeScreen) {
                            showHome();
                        } else {
                            // Allow normal Android back behavior on Home
                            setEnabled(false);
                            getOnBackPressedDispatcher().onBackPressed();
                        }
                    }
                }
        );
    }

    // HOME DASHBOARD
    private void showHome() {

        isHomeScreen = true;
        contentContainer.removeAllViews();

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);

        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(dp(20), dp(25), dp(20), dp(25));

        // Header
        TextView title = new TextView(this);
        title.setText("Student Dashboard");
        title.setTextSize(25);
        title.setTextColor(Color.rgb(69, 39, 138));
        title.setTypeface(null, Typeface.BOLD);

        mainLayout.addView(title);

        // Welcome text
        TextView welcome = new TextView(this);
        welcome.setText("Welcome, Student!");
        welcome.setTextSize(17);
        welcome.setTextColor(mutedText);
        welcome.setPadding(0, dp(8), 0, dp(25));

        mainLayout.addView(welcome);

        // Section heading
        TextView sectionTitle = new TextView(this);
        sectionTitle.setText("Explore Your Dashboard");
        sectionTitle.setTextSize(19);
        sectionTitle.setTextColor(darkText);
        sectionTitle.setTypeface(null, Typeface.BOLD);
        sectionTitle.setPadding(0, 0, 0, dp(15));

        mainLayout.addView(sectionTitle);

        // First row
        LinearLayout row1 = createCardRow();

        row1.addView(createDashboardCard(
                "📚",
                "My Courses",
                "View enrolled courses",
                () -> showFeature("My Courses")
        ), createCardParams());

        row1.addView(createDashboardCard(
                "📖",
                "Study Material",
                "Access notes and resources",
                () -> showFeature("Study Material")
        ), createCardParams());

        mainLayout.addView(row1);

        // Second row
        LinearLayout row2 = createCardRow();

        row2.addView(createDashboardCard(
                "📝",
                "Assignments",
                "View and submit assignments",
                () -> showFeature("Assignments")
        ), createCardParams());

        row2.addView(createDashboardCard(
                "🎓",
                "Examinations",
                "Exam details and schedules",
                () -> showFeature("Examinations")
        ), createCardParams());

        mainLayout.addView(row2);

        // Third row
        LinearLayout row3 = createCardRow();

        row3.addView(createDashboardCard(
                "📅",
                "Timetable",
                "View your class schedule",
                () -> showFeature("Timetable")
        ), createCardParams());

        row3.addView(createDashboardCard(
                "🏆",
                "Results",
                "Check academic results",
                () -> showFeature("Results")
        ), createCardParams());

        mainLayout.addView(row3);

        // Logout button
        Button btnLogout = new Button(this);
        btnLogout.setText("Logout");
        btnLogout.setAllCaps(false);

        LinearLayout.LayoutParams logoutParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(50)
                );

        logoutParams.setMargins(0, dp(25), 0, dp(10));

        mainLayout.addView(btnLogout, logoutParams);

        btnLogout.setOnClickListener(v -> logout());

        scrollView.addView(mainLayout);
        contentContainer.addView(scrollView);
    }

    // CREATE CARD ROW
    private LinearLayout createCardRow() {

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout.LayoutParams rowParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        rowParams.setMargins(0, 0, 0, dp(14));
        row.setLayoutParams(rowParams);

        return row;
    }

    // CARD LAYOUT PARAMETERS
    private LinearLayout.LayoutParams createCardParams() {

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        0,
                        dp(155),
                        1
                );

        params.setMargins(dp(5), 0, dp(5), 0);

        return params;
    }

    // CREATE DASHBOARD CARD
    private LinearLayout createDashboardCard(
            String icon,
            String heading,
            String description,
            Runnable action
    ) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(14), dp(12), dp(10), dp(12));

        GradientDrawable cardBackground = new GradientDrawable();
        cardBackground.setColor(Color.WHITE);
        cardBackground.setCornerRadius(dp(16));
        cardBackground.setStroke(dp(1), Color.rgb(235, 229, 245));

        card.setBackground(cardBackground);
        card.setElevation(dp(3));
        card.setClickable(true);
        card.setFocusable(true);

        // Icon
        TextView iconView = new TextView(this);
        iconView.setText(icon);
        iconView.setTextSize(30);

        card.addView(iconView);

        // Card title
        TextView titleView = new TextView(this);
        titleView.setText(heading);
        titleView.setTextSize(15);
        titleView.setTextColor(darkText);
        titleView.setTypeface(null, Typeface.BOLD);
        titleView.setPadding(0, dp(8), 0, dp(4));

        card.addView(titleView);

        // Description
        TextView descriptionView = new TextView(this);
        descriptionView.setText(description);
        descriptionView.setTextSize(11);
        descriptionView.setTextColor(mutedText);

        card.addView(descriptionView);

        card.setOnClickListener(v -> action.run());

        return card;
    }

    // COURSES SCREEN
    private void showCourses() {
        showFeature("Courses");
    }

    // NOTIFICATIONS SCREEN
    private void showNotifications() {
        showFeature("Notifications");
    }

    // FEATURE PLACEHOLDER SCREEN
    private void showFeature(String featureName) {

        isHomeScreen = false;
        contentContainer.removeAllViews();

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(dp(25), dp(25), dp(25), dp(25));

        TextView title = new TextView(this);
        title.setText(featureName);
        title.setTextSize(25);
        title.setTextColor(purple);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);

        TextView message = new TextView(this);
        message.setText("This section will be available soon.");
        message.setTextSize(15);
        message.setTextColor(mutedText);
        message.setGravity(Gravity.CENTER);
        message.setPadding(0, dp(15), 0, 0);

        layout.addView(title);
        layout.addView(message);

        contentContainer.addView(layout);
    }

    // OPEN PROFILE
    private void openProfile() {

        Intent intent = new Intent(
                StudentDashboardActivity.this,
                MyProfileActivity.class
        );

        startActivity(intent);
    }

    // ADD BOTTOM NAVIGATION ITEM
    private void addNavItem(
            String icon,
            String label,
            Runnable action
    ) {

        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER);
        item.setClickable(true);
        item.setFocusable(true);

        TextView iconView = new TextView(this);
        iconView.setText(icon);
        iconView.setTextSize(21);
        iconView.setGravity(Gravity.CENTER);

        TextView labelView = new TextView(this);
        labelView.setText(label);
        labelView.setTextSize(11);
        labelView.setTextColor(darkText);
        labelView.setGravity(Gravity.CENTER);

        item.addView(iconView);
        item.addView(labelView);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        1
                );

        bottomNavigation.addView(item, params);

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

    // DP TO PIXELS
    private int dp(int value) {

        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }
}
