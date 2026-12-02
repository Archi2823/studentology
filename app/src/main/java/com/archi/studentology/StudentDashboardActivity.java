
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
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.Timestamp;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class StudentDashboardActivity extends AppCompatActivity {

    private FrameLayout root;
    private FrameLayout contentContainer;
    private LinearLayout bottomNavigation;
    private LinearLayout eventsContainer;

    private FirebaseFirestore db;

    private String studentName = "Student";

    private final int purple = Color.rgb(108, 66, 193);
    private final int background = Color.rgb(245, 243, 250);
    private final int darkText = Color.rgb(55, 45, 70);
    private final int mutedText = Color.rgb(125, 120, 135);

    private boolean isHomeScreen = true;

    // Firebase dashboard configuration
    private ListenerRegistration dashboardConfigListener;

    private final Map<String, Boolean> dashboardVisibility = new HashMap<>();

    private final List<String> dashboardCardOrder = new ArrayList<>(
            Arrays.asList(
                    "courses",
                    "studyMaterial",
                    "assignments",
                    "examinations",
                    "timetable",
                    "results"
            )
    );

    private final String[] dashboardKeys = {
            "courses",
            "studyMaterial",
            "assignments",
            "examinations",
            "timetable",
            "results",
            "upcomingEvents"
    };

    private static class EventItem {
        String id;
        String title;
        String description;
        String venue;
        Date date;

        EventItem(String id, String title, String description,
                  String venue, Date date) {
            this.id = id;
            this.title = title;
            this.description = description;
            this.venue = venue;
            this.date = date;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        db = FirebaseFirestore.getInstance();

        root = new FrameLayout(this);
        root.setBackgroundColor(background);

        contentContainer = new FrameLayout(this);

        FrameLayout.LayoutParams contentParams =
                new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT
                );

        contentParams.bottomMargin = dp(75);
        root.addView(contentContainer, contentParams);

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

        addNavItem("⌂", "Home", this::showHome);
        addNavItem("📚", "Courses", this::showCourses);
        addNavItem("🔔", "Notifications", this::showNotifications);
        addNavItem("👤", "Profile", this::openProfile);

        ImageView profileIcon = new ImageView(this);
        profileIcon.setImageResource(
                android.R.drawable.ic_menu_myplaces
        );
        profileIcon.setColorFilter(Color.WHITE);
        profileIcon.setBackground(rounded(purple, 16));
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

        // Load Firebase dashboard settings
        loadDashboardConfiguration();

        loadStudentName();
        showHome();

        getOnBackPressedDispatcher().addCallback(
                this,
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {

                        if (!isHomeScreen) {
                            showHome();
                        } else {
                            setEnabled(false);
                            getOnBackPressedDispatcher().onBackPressed();
                        }
                    }
                }
        );
    }

    // ---------------------------------------------------------
    // FIREBASE DASHBOARD CONFIGURATION
    // ---------------------------------------------------------

    private void loadDashboardConfiguration() {

        // Default: all sections visible
        for (String key : dashboardKeys) {
            dashboardVisibility.put(key, true);
        }

        dashboardConfigListener = db.collection("dashboardConfig")
                .document("studentDashboard")
                .addSnapshotListener((document, error) -> {

                    if (error != null) {
                        return;
                    }

                    if (document != null && document.exists()) {

                        // Load section visibility
                        for (String key : dashboardKeys) {

                            Boolean value =
                                    document.getBoolean("show_" + key);

                            if (value != null) {
                                dashboardVisibility.put(key, value);
                            }
                        }

                        // Load card order
                        Object orderObject = document.get("cardOrder");

                        if (orderObject instanceof List<?>) {

                            List<?> savedOrder = (List<?>) orderObject;

                            if (!savedOrder.isEmpty()) {

                                dashboardCardOrder.clear();

                                for (Object item : savedOrder) {

                                    if (item instanceof String) {

                                        String key = (String) item;

                                        if (Arrays.asList(dashboardKeys).contains(key)
                                                && !key.equals("upcomingEvents")
                                                && !dashboardCardOrder.contains(key)) {

                                            dashboardCardOrder.add(key);
                                        }
                                    }
                                }

                                // Add any missing cards at the end
                                for (String key : dashboardKeys) {

                                    if (!key.equals("upcomingEvents")
                                            && !dashboardCardOrder.contains(key)) {

                                        dashboardCardOrder.add(key);
                                    }
                                }
                            }
                        }
                    }

                    // Refresh only if student is currently on Home
                    if (contentContainer != null && isHomeScreen) {
                        showHome();
                    }
                });
    }

    private boolean isDashboardSectionVisible(String key) {

        Boolean visible = dashboardVisibility.get(key);

        // If no setting exists, show section by default
        return visible == null || visible;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (dashboardConfigListener != null) {
            dashboardConfigListener.remove();
            dashboardConfigListener = null;
        }
    }

    // ---------------------------------------------------------
    // STUDENT PROFILE NAME
    // ---------------------------------------------------------

    private void loadStudentName() {

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            return;
        }

        db.collection("users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(document -> {

                    if (document.exists()) {

                        String name = document.getString("name");

                        if (name != null && !name.trim().isEmpty()) {

                            studentName = name.trim();

                            if (isHomeScreen) {
                                showHome();
                            }
                        }
                    }
                });
    }

    private String getGreeting() {

        int hour = java.util.Calendar.getInstance()
                .get(java.util.Calendar.HOUR_OF_DAY);

        if (hour >= 5 && hour < 12) {
            return "Good Morning";
        } else if (hour >= 12 && hour < 17) {
            return "Good Afternoon";
        } else {
            return "Good Evening";
        }
    }

    // ---------------------------------------------------------
    // STUDENT HOME DASHBOARD
    // ---------------------------------------------------------

    private void showHome() {

        isHomeScreen = true;
        contentContainer.removeAllViews();

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);

        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(dp(20), dp(25), dp(20), dp(25));

        // Brand
        TextView brand = new TextView(this);
        brand.setText("STUDENTOLOGY");
        brand.setTextSize(13);
        brand.setTextColor(purple);
        brand.setLetterSpacing(0.12f);
        brand.setTypeface(null, Typeface.BOLD);
        mainLayout.addView(brand);

        // Dashboard title
        TextView title = new TextView(this);
        title.setText("Student Dashboard");
        title.setTextSize(24);
        title.setTextColor(darkText);
        title.setTypeface(null, Typeface.BOLD);
        title.setPadding(0, dp(7), dp(50), 0);
        mainLayout.addView(title);

        // Personalized greeting card
        LinearLayout greetingCard = new LinearLayout(this);
        greetingCard.setOrientation(LinearLayout.VERTICAL);
        greetingCard.setPadding(dp(20), dp(20), dp(20), dp(20));
        greetingCard.setBackground(rounded(purple, 20));
        greetingCard.setElevation(dp(4));

        LinearLayout.LayoutParams greetingParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        greetingParams.setMargins(0, dp(20), 0, dp(24));
        greetingCard.setLayoutParams(greetingParams);

        TextView greeting = new TextView(this);
        greeting.setText(getGreeting() + ",");
        greeting.setTextSize(17);
        greeting.setTextColor(Color.rgb(235, 225, 255));
        greetingCard.addView(greeting);

        TextView name = new TextView(this);
        name.setText(studentName + " 👋");
        name.setTextSize(25);
        name.setTextColor(Color.WHITE);
        name.setTypeface(null, Typeface.BOLD);
        name.setPadding(0, dp(5), 0, dp(5));
        greetingCard.addView(name);

        TextView welcome = new TextView(this);
        welcome.setText(
                "Welcome back! Ready to learn something new today?"
        );
        welcome.setTextSize(13);
        welcome.setTextColor(Color.WHITE);
        greetingCard.addView(welcome);

        TextView currentDate = new TextView(this);
        currentDate.setText(
                new SimpleDateFormat(
                        "EEEE, dd MMMM yyyy",
                        Locale.getDefault()
                ).format(new Date())
        );

        currentDate.setTextSize(12);
        currentDate.setTextColor(Color.rgb(235, 225, 255));
        currentDate.setPadding(0, dp(14), 0, 0);
        greetingCard.addView(currentDate);

        mainLayout.addView(greetingCard);

        // Upcoming Events - controlled by Firebase
        if (isDashboardSectionVisible("upcomingEvents")) {

            LinearLayout eventHeadingRow = new LinearLayout(this);
            eventHeadingRow.setOrientation(LinearLayout.HORIZONTAL);
            eventHeadingRow.setGravity(Gravity.CENTER_VERTICAL);

            TextView eventTitle = new TextView(this);
            eventTitle.setText("Upcoming Events");
            eventTitle.setTextSize(20);
            eventTitle.setTextColor(darkText);
            eventTitle.setTypeface(null, Typeface.BOLD);

            eventHeadingRow.addView(eventTitle);
            mainLayout.addView(eventHeadingRow);

            TextView eventSubtitle = new TextView(this);
            eventSubtitle.setText(
                    "Don't miss what's happening at your college"
            );
            eventSubtitle.setTextSize(12);
            eventSubtitle.setTextColor(mutedText);
            eventSubtitle.setPadding(0, dp(4), 0, dp(12));
            mainLayout.addView(eventSubtitle);

            eventsContainer = new LinearLayout(this);
            eventsContainer.setOrientation(LinearLayout.VERTICAL);
            mainLayout.addView(eventsContainer);

            loadUpcomingEvents();

        } else {
            eventsContainer = null;
        }

        // Dashboard cards heading
        TextView sectionTitle = new TextView(this);
        sectionTitle.setText("Explore Your Dashboard");
        sectionTitle.setTextSize(20);
        sectionTitle.setTextColor(darkText);
        sectionTitle.setTypeface(null, Typeface.BOLD);
        sectionTitle.setPadding(0, dp(23), 0, dp(15));

        mainLayout.addView(sectionTitle);

        // Create all dashboard cards
        Map<String, LinearLayout> cardViews = new HashMap<>();

        cardViews.put("courses", createDashboardCard(
                "📚",
                "My Courses",
                "View enrolled courses",
                () -> showFeature("My Courses")
        ));

        cardViews.put("studyMaterial", createDashboardCard(
                "📖",
                "Study Material",
                "Access notes and resources",
                () -> showFeature("Study Material")
        ));

        cardViews.put("assignments", createDashboardCard(
                "📝",
                "Assignments",
                "View and submit assignments",
                () -> showFeature("Assignments")
        ));

        cardViews.put("examinations", createDashboardCard(
                "🎓",
                "Examinations",
                "Exam details and schedules",
                () -> showFeature("Examinations")
        ));

        cardViews.put("timetable", createDashboardCard(
                "📅",
                "Timetable",
                "View your class schedule",
                () -> showFeature("Timetable")
        ));

        cardViews.put("results", createDashboardCard(
                "🏆",
                "Results",
                "Check academic results",
                () -> showFeature("Results")
        ));

        // Add cards according to Firebase order and visibility
        LinearLayout currentRow = null;
        int cardsInCurrentRow = 0;
        int visibleCardCount = 0;

        for (String key : dashboardCardOrder) {

            if (!isDashboardSectionVisible(key)) {
                continue;
            }

            LinearLayout card = cardViews.get(key);

            if (card == null) {
                continue;
            }

            if (currentRow == null || cardsInCurrentRow == 2) {

                currentRow = createCardRow();
                cardsInCurrentRow = 0;

                mainLayout.addView(currentRow);
            }

            currentRow.addView(card, createCardParams());

            cardsInCurrentRow++;
            visibleCardCount++;
        }

        // Show message if admin has hidden every card
        if (visibleCardCount == 0) {

            TextView emptyDashboard = new TextView(this);
            emptyDashboard.setText(
                    "Dashboard sections are currently unavailable."
            );
            emptyDashboard.setTextSize(13);
            emptyDashboard.setTextColor(mutedText);
            emptyDashboard.setGravity(Gravity.CENTER);
            emptyDashboard.setPadding(
                    dp(15), dp(25), dp(15), dp(25)
            );
            emptyDashboard.setBackground(rounded(Color.WHITE, 15));

            mainLayout.addView(emptyDashboard);
        }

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

    // ---------------------------------------------------------
    // UPCOMING EVENTS FROM FIRESTORE
    // ---------------------------------------------------------

    private void loadUpcomingEvents() {

        if (eventsContainer == null) {
            return;
        }

        eventsContainer.removeAllViews();

        db.collection("events")
                .whereEqualTo("isActive", true)
                .get()
                .addOnSuccessListener(snapshot -> {

                    if (eventsContainer == null) {
                        return;
                    }

                    List<EventItem> eventList = new ArrayList<>();

                    Date now = new Date();

                    for (QueryDocumentSnapshot document : snapshot) {

                        Timestamp timestamp =
                                document.getTimestamp("eventDate");

                        if (timestamp == null) {
                            continue;
                        }

                        Date eventDate = timestamp.toDate();

                        if (!eventDate.after(now)) {
                            continue;
                        }

                        String title = document.getString("title");
                        String description =
                                document.getString("description");
                        String venue = document.getString("venue");

                        eventList.add(new EventItem(
                                document.getId(),
                                title == null ? "College Event" : title,
                                description == null ? "" : description,
                                venue == null ? "" : venue,
                                eventDate
                        ));
                    }

                    Collections.sort(
                            eventList,
                            Comparator.comparing(event -> event.date)
                    );

                    if (eventList.isEmpty()) {
                        showNoEvents();
                        return;
                    }

                    for (EventItem event : eventList) {
                        addStudentEventCard(event);
                    }
                })
                .addOnFailureListener(e -> showEventsError());
    }

    private void showNoEvents() {

        if (eventsContainer == null) {
            return;
        }

        TextView empty = new TextView(this);
        empty.setText(
                "🎉  No upcoming events right now.\n" +
                        "Check back later for new updates!"
        );
        empty.setTextSize(13);
        empty.setTextColor(mutedText);
        empty.setPadding(dp(16), dp(18), dp(16), dp(18));
        empty.setBackground(rounded(Color.WHITE, 15));

        eventsContainer.addView(empty);
    }

    private void showEventsError() {

        if (eventsContainer == null) {
            return;
        }

        TextView error = new TextView(this);
        error.setText(
                "Unable to load events. Please try again later."
        );
        error.setTextSize(13);
        error.setTextColor(mutedText);
        error.setPadding(dp(12), dp(15), dp(12), dp(15));

        eventsContainer.addView(error);
    }

    private void addStudentEventCard(EventItem event) {

        if (eventsContainer == null) {
            return;
        }

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setPadding(dp(13), dp(14), dp(13), dp(14));
        card.setBackground(rounded(Color.WHITE, 16));
        card.setElevation(dp(2));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 0, 0, dp(12));
        card.setLayoutParams(params);

        // Date block
        LinearLayout dateBlock = new LinearLayout(this);
        dateBlock.setOrientation(LinearLayout.VERTICAL);
        dateBlock.setGravity(Gravity.CENTER);
        dateBlock.setPadding(dp(10), dp(10), dp(10), dp(10));
        dateBlock.setBackground(
                rounded(Color.rgb(240, 233, 252), 12)
        );

        SimpleDateFormat dayFormat =
                new SimpleDateFormat("dd", Locale.getDefault());

        SimpleDateFormat monthFormat =
                new SimpleDateFormat("MMM", Locale.getDefault());

        TextView day = new TextView(this);
        day.setText(dayFormat.format(event.date));
        day.setTextSize(23);
        day.setTextColor(purple);
        day.setTypeface(null, Typeface.BOLD);
        dateBlock.addView(day);

        TextView month = new TextView(this);
        month.setText(
                monthFormat.format(event.date)
                        .toUpperCase(Locale.getDefault())
        );
        month.setTextSize(11);
        month.setTextColor(purple);
        month.setTypeface(null, Typeface.BOLD);
        dateBlock.addView(month);

        card.addView(dateBlock);

        // Event details
        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);
        details.setPadding(dp(13), 0, 0, 0);

        TextView title = new TextView(this);
        title.setText(event.title);
        title.setTextSize(15);
        title.setTextColor(darkText);
        title.setTypeface(null, Typeface.BOLD);
        details.addView(title);

        TextView description = new TextView(this);
        description.setText(event.description);
        description.setTextSize(12);
        description.setTextColor(mutedText);
        description.setMaxLines(2);
        description.setPadding(0, dp(4), 0, dp(5));
        details.addView(description);

        SimpleDateFormat timeFormat =
                new SimpleDateFormat("hh:mm a", Locale.getDefault());

        TextView venue = new TextView(this);
        venue.setText("📍 " + event.venue);
        venue.setTextSize(11);
        venue.setTextColor(mutedText);
        details.addView(venue);

        TextView time = new TextView(this);
        time.setText("🕒 " + timeFormat.format(event.date));
        time.setTextSize(11);
        time.setTextColor(purple);
        time.setTypeface(null, Typeface.BOLD);
        time.setPadding(0, dp(5), 0, 0);
        details.addView(time);

        card.addView(
                details,
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                )
        );

        eventsContainer.addView(card);
    }

    // ---------------------------------------------------------
    // DASHBOARD CARD UI
    // ---------------------------------------------------------

    private LinearLayout createCardRow() {

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 0, 0, dp(14));
        row.setLayoutParams(params);

        return row;
    }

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

        card.setBackground(rounded(Color.WHITE, 16));
        card.setElevation(dp(3));
        card.setClickable(true);
        card.setFocusable(true);

        TextView iconView = new TextView(this);
        iconView.setText(icon);
        iconView.setTextSize(30);
        card.addView(iconView);

        TextView titleView = new TextView(this);
        titleView.setText(heading);
        titleView.setTextSize(15);
        titleView.setTextColor(darkText);
        titleView.setTypeface(null, Typeface.BOLD);
        titleView.setPadding(0, dp(8), 0, dp(4));
        card.addView(titleView);

        TextView descriptionView = new TextView(this);
        descriptionView.setText(description);
        descriptionView.setTextSize(11);
        descriptionView.setTextColor(mutedText);
        card.addView(descriptionView);

        card.setOnClickListener(v -> action.run());

        return card;
    }

    // ---------------------------------------------------------
    // BOTTOM NAVIGATION
    // ---------------------------------------------------------

    private void showCourses() {
        showFeature("Courses");
    }

    private void showNotifications() {
        showFeature("Notifications");
    }

    // ---------------------------------------------------------
    // OTHER FEATURE SCREENS
    // ---------------------------------------------------------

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

    // ---------------------------------------------------------
    // PROFILE
    // ---------------------------------------------------------

    private void openProfile() {

        Intent intent = new Intent(
                StudentDashboardActivity.this,
                MyProfileActivity.class
        );

        startActivity(intent);
    }

    // ---------------------------------------------------------
    // NAVIGATION ITEM
    // ---------------------------------------------------------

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

    // ---------------------------------------------------------
    // LOGOUT
    // ---------------------------------------------------------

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

    // ---------------------------------------------------------
    // COMMON UI HELPERS
    // ---------------------------------------------------------

    private GradientDrawable rounded(int color, int radius) {

        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));

        return drawable;
    }

    private int dp(int value) {

        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }
}
