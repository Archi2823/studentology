
package com.archi.studentology;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class ManageDashboardActivity extends AppCompatActivity {

    private final int purple = Color.rgb(108, 66, 193);
    private final int darkText = Color.rgb(55, 45, 70);
    private final int mutedText = Color.rgb(125, 120, 135);

    private FirebaseFirestore db;
    private LinearLayout settingsContainer;
    private LinearLayout orderContainer;

    private final String[] keys = {
            "courses", "studyMaterial", "assignments",
            "examinations", "timetable", "results"
    };

    private final String[] labels = {
            "My Courses", "Study Material", "Assignments",
            "Examinations", "Timetable", "Results"
    };

    private final Map<String, Boolean> visibility = new HashMap<>();
    private final List<String> cardOrder = new ArrayList<>();

    private final Map<String, Switch> switches = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        db = FirebaseFirestore.getInstance();

        for (String key : keys) {
            visibility.put(key, true);
        }
        visibility.put("upcomingEvents", true);

        cardOrder.addAll(Arrays.asList(keys));

        buildScreen();
        loadConfiguration();
    }

    private void buildScreen() {

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Color.rgb(245, 243, 250));

        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setPadding(dp(20), dp(28), dp(20), dp(30));

        TextView heading = new TextView(this);
        heading.setText("Dashboard Settings");
        heading.setTextSize(25);
        heading.setTextColor(darkText);
        heading.setTypeface(null, Typeface.BOLD);
        main.addView(heading);

        TextView subtitle = new TextView(this);
        subtitle.setText("Control what students see on their dashboard.");
        subtitle.setTextSize(14);
        subtitle.setTextColor(mutedText);
        subtitle.setPadding(0, dp(6), 0, dp(22));
        main.addView(subtitle);

        addSectionTitle(main, "Visible Sections");

        settingsContainer = new LinearLayout(this);
        settingsContainer.setOrientation(LinearLayout.VERTICAL);
        main.addView(settingsContainer);

        addSectionTitle(main, "Dashboard Card Order");

        TextView orderHint = new TextView(this);
        orderHint.setText("Use the arrows to change the order of cards.");
        orderHint.setTextSize(12);
        orderHint.setTextColor(mutedText);
        orderHint.setPadding(0, 0, 0, dp(12));
        main.addView(orderHint);

        orderContainer = new LinearLayout(this);
        orderContainer.setOrientation(LinearLayout.VERTICAL);
        main.addView(orderContainer);

        Button save = new Button(this);
        save.setText("Save Dashboard Settings");
        save.setAllCaps(false);
        save.setTextColor(Color.WHITE);
        save.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(purple)
        );

        LinearLayout.LayoutParams saveParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(52)
                );
        saveParams.setMargins(0, dp(22), 0, 0);
        main.addView(save, saveParams);

        save.setOnClickListener(v -> saveConfiguration());

        scroll.addView(main);
        setContentView(scroll);
    }

    private void addSectionTitle(LinearLayout parent, String text) {
        TextView title = new TextView(this);
        title.setText(text);
        title.setTextSize(18);
        title.setTextColor(darkText);
        title.setTypeface(null, Typeface.BOLD);
        title.setPadding(0, dp(10), 0, dp(12));
        parent.addView(title);
    }

    private void loadConfiguration() {

        db.collection("dashboardConfig")
                .document("studentDashboard")
                .get()
                .addOnSuccessListener(document -> {

                    if (document.exists()) {

                        for (String key : keys) {
                            Boolean value = document.getBoolean("show_" + key);
                            if (value != null) {
                                visibility.put(key, value);
                            }
                        }

                        Boolean events = document.getBoolean("show_upcomingEvents");
                        if (events != null) {
                            visibility.put("upcomingEvents", events);
                        }

                        List<String> savedOrder =
                                (List<String>) document.get("cardOrder");

                        if (savedOrder != null && !savedOrder.isEmpty()) {
                            cardOrder.clear();

                            for (String key : savedOrder) {
                                if (Arrays.asList(keys).contains(key)
                                        && !cardOrder.contains(key)) {
                                    cardOrder.add(key);
                                }
                            }

                            for (String key : keys) {
                                if (!cardOrder.contains(key)) {
                                    cardOrder.add(key);
                                }
                            }
                        }
                    }

                    renderSettings();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this,
                            "Could not load settings: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                    renderSettings();
                });
    }

    private void renderSettings() {

        settingsContainer.removeAllViews();
        switches.clear();

        for (int i = 0; i < keys.length; i++) {
            final String key = keys[i];

            Switch setting = new Switch(this);
            setting.setText(labels[i]);
            setting.setTextSize(15);
            setting.setTextColor(darkText);
            setting.setPadding(dp(14), dp(10), dp(14), dp(10));
            setting.setChecked(Boolean.TRUE.equals(visibility.get(key)));

            styleCard(setting);
            settingsContainer.addView(setting);
            switches.put(key, setting);
        }

        Switch eventSwitch = new Switch(this);
        eventSwitch.setText("Upcoming Events");
        eventSwitch.setTextSize(15);
        eventSwitch.setTextColor(darkText);
        eventSwitch.setPadding(dp(14), dp(10), dp(14), dp(10));
        eventSwitch.setChecked(
                Boolean.TRUE.equals(visibility.get("upcomingEvents"))
        );

        styleCard(eventSwitch);
        settingsContainer.addView(eventSwitch);
        switches.put("upcomingEvents", eventSwitch);

        renderOrder();
    }

    private void styleCard(android.view.View view) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.WHITE);
        bg.setCornerRadius(dp(14));
        bg.setStroke(dp(1), Color.rgb(232, 225, 243));
        view.setBackground(bg);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
        params.setMargins(0, 0, 0, dp(10));
        view.setLayoutParams(params);
    }

    private void renderOrder() {

        orderContainer.removeAllViews();

        for (int i = 0; i < cardOrder.size(); i++) {

            final int position = i;
            String key = cardOrder.get(i);

            int labelIndex = Arrays.asList(keys).indexOf(key);
            if (labelIndex < 0) continue;

            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(14), dp(8), dp(8), dp(8));
            row.setBackgroundColor(Color.WHITE);

            LinearLayout.LayoutParams rowParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            dp(55)
                    );
            rowParams.setMargins(0, 0, 0, dp(7));
            row.setLayoutParams(rowParams);

            TextView name = new TextView(this);
            name.setText((i + 1) + ". " + labels[labelIndex]);
            name.setTextColor(darkText);
            name.setTextSize(14);
            name.setTypeface(null, Typeface.BOLD);

            row.addView(name, new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1
            ));

            Button up = new Button(this);
            up.setText("↑");
            up.setTextSize(16);
            up.setMinWidth(dp(42));
            up.setEnabled(i > 0);
            up.setOnClickListener(v -> {
                String item = cardOrder.remove(position);
                cardOrder.add(position - 1, item);
                renderOrder();
            });

            Button down = new Button(this);
            down.setText("↓");
            down.setTextSize(16);
            down.setMinWidth(dp(42));
            down.setEnabled(i < cardOrder.size() - 1);
            down.setOnClickListener(v -> {
                String item = cardOrder.remove(position);
                cardOrder.add(position + 1, item);
                renderOrder();
            });

            row.addView(up);
            row.addView(down);
            orderContainer.addView(row);
        }
    }

    private void saveConfiguration() {

        Map<String, Object> config = new HashMap<>();

        for (String key : keys) {
            Switch setting = switches.get(key);
            config.put("show_" + key,
                    setting != null && setting.isChecked());
        }

        Switch eventSwitch = switches.get("upcomingEvents");
        config.put("show_upcomingEvents",
                eventSwitch != null && eventSwitch.isChecked());

        config.put("cardOrder", new ArrayList<>(cardOrder));
        config.put("updatedAt",
                com.google.firebase.firestore.FieldValue.serverTimestamp());

        db.collection("dashboardConfig")
                .document("studentDashboard")
                .set(config, SetOptions.merge())
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this,
                            "Dashboard settings saved!",
                            Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Save failed: " + e.getMessage(),
                                Toast.LENGTH_LONG).show()
                );
    }

    private int dp(int value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }
}
