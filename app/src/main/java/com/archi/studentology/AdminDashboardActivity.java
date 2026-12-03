
package com.archi.studentology;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class AdminDashboardActivity extends AppCompatActivity {

    private final int purple = Color.rgb(108, 66, 193);
    private final int background = Color.rgb(245, 243, 250);
    private final int darkText = Color.rgb(55, 45, 70);
    private final int mutedText = Color.rgb(125, 120, 135);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showDashboard();
    }

    private void showDashboard() {

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackgroundColor(background);

        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setPadding(dp(22), dp(35), dp(22), dp(25));

        // APP NAME
        TextView heading = new TextView(this);
        heading.setText("Studentology");
        heading.setTextSize(15);
        heading.setTextColor(purple);
        heading.setTypeface(null, Typeface.BOLD);
        main.addView(heading);

        // DASHBOARD TITLE
        TextView title = new TextView(this);
        title.setText("Admin Dashboard");
        title.setTextSize(28);
        title.setTextColor(darkText);
        title.setTypeface(null, Typeface.BOLD);
        title.setPadding(0, dp(18), 0, dp(5));
        main.addView(title);

        // SUBTITLE
        TextView subtitle = new TextView(this);
        subtitle.setText("Manage your students, events, books and dashboard.");
        subtitle.setTextSize(14);
        subtitle.setTextColor(mutedText);
        subtitle.setPadding(0, 0, 0, dp(25));
        main.addView(subtitle);

        // MANAGEMENT SECTION
        TextView section = new TextView(this);
        section.setText("Management");
        section.setTextSize(19);
        section.setTextColor(darkText);
        section.setTypeface(null, Typeface.BOLD);
        section.setPadding(0, 0, 0, dp(15));
        main.addView(section);

        // MANAGE STUDENTS
        main.addView(createOption(
                "👩‍🎓",
                "Manage Students",
                "View and manage registered students",
                () -> startActivity(new Intent(
                        AdminDashboardActivity.this,
                        ManageStudentActivity.class
                ))
        ));

        // MANAGE EVENTS
        main.addView(createOption(
                "📅",
                "Manage Events",
                "Add and manage upcoming college events",
                () -> startActivity(new Intent(
                        AdminDashboardActivity.this,
                        ManageEventsActivity.class
                ))
        ));

        // MANAGE BOOKS
        main.addView(createOption(
                "📚",
                "Manage Books",
                "Add, edit and delete library books",
                () -> startActivity(new Intent(
                        AdminDashboardActivity.this,
                        ManageBooksActivity.class
                ))
        ));

        // MANAGE BOOK REQUESTS
        main.addView(createOption(
                "📖",
                "Manage Book Requests",
                "View borrowing requests, approve or reject requests and confirm book returns",
                () -> startActivity(new Intent(
                        AdminDashboardActivity.this,
                        ManageBookRequestsActivity.class
                ))
        ));

        // MANAGE DASHBOARD
        main.addView(createOption(
                "⚙️",
                "Manage Dashboard",
                "Control student dashboard sections and card order",
                () -> startActivity(new Intent(
                        AdminDashboardActivity.this,
                        ManageDashboardActivity.class
                ))
        ));

        // LOGOUT BUTTON
        TextView logout = new TextView(this);
        logout.setText("Logout");
        logout.setTextColor(Color.WHITE);
        logout.setTextSize(15);
        logout.setTypeface(null, Typeface.BOLD);
        logout.setGravity(Gravity.CENTER);
        logout.setPadding(0, dp(14), 0, dp(14));

        GradientDrawable logoutBg = new GradientDrawable();
        logoutBg.setColor(purple);
        logoutBg.setCornerRadius(dp(14));
        logout.setBackground(logoutBg);

        LinearLayout.LayoutParams logoutParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(52)
                );

        logoutParams.setMargins(0, dp(25), 0, 0);
        main.addView(logout, logoutParams);

        logout.setOnClickListener(v -> {

            FirebaseAuth.getInstance().signOut();

            Intent intent = new Intent(
                    AdminDashboardActivity.this,
                    loginActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
        });

        scrollView.addView(main);
        setContentView(scrollView);
    }

    // CREATE DASHBOARD OPTION CARD
    private LinearLayout createOption(
            String icon,
            String title,
            String description,
            Runnable action
    ) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(20), dp(18), dp(20), dp(18));

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.WHITE);
        bg.setCornerRadius(dp(18));
        bg.setStroke(dp(1), Color.rgb(232, 225, 243));

        card.setBackground(bg);
        card.setElevation(dp(3));

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, dp(16));
        card.setLayoutParams(cardParams);

        // ICON
        TextView iconView = new TextView(this);
        iconView.setText(icon);
        iconView.setTextSize(30);
        card.addView(iconView);

        // TITLE
        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextSize(18);
        titleView.setTextColor(darkText);
        titleView.setTypeface(null, Typeface.BOLD);
        titleView.setPadding(0, dp(10), 0, dp(5));
        card.addView(titleView);

        // DESCRIPTION
        TextView descView = new TextView(this);
        descView.setText(description);
        descView.setTextSize(13);
        descView.setTextColor(mutedText);
        card.addView(descView);

        // CLICK ACTION
        card.setClickable(true);
        card.setFocusable(true);

        card.setOnClickListener(v -> {
            try {
                action.run();
            } catch (Exception e) {
                Toast.makeText(
                        AdminDashboardActivity.this,
                        "Unable to open this section: " + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show();
            }
        });

        return card;
    }

    private int dp(int value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }
}
