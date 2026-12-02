
package com.archi.studentology;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ManageEventsActivity extends AppCompatActivity {

    private final int purple = Color.rgb(108, 66, 193);
    private final int darkText = Color.rgb(55, 45, 70);
    private final int mutedText = Color.rgb(125, 120, 135);

    private FirebaseFirestore db;

    private EditText etTitle, etDescription, etVenue;
    private TextView tvDate, tvTime;
    private Button btnSave;

    private Calendar selectedDate = Calendar.getInstance();
    private boolean dateSelected = false;
    private boolean timeSelected = false;

    private LinearLayout eventsContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        db = FirebaseFirestore.getInstance();

        buildScreen();
        loadEvents();
    }

    private void buildScreen() {

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.rgb(245, 243, 250));

        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setPadding(dp(20), dp(25), dp(20), dp(25));

        TextView title = new TextView(this);
        title.setText("Manage Events");
        title.setTextSize(27);
        title.setTextColor(darkText);
        title.setTypeface(null, Typeface.BOLD);
        main.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Create and manage college events");
        subtitle.setTextSize(14);
        subtitle.setTextColor(mutedText);
        subtitle.setPadding(0, dp(5), 0, dp(22));
        main.addView(subtitle);

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(17), dp(18), dp(17), dp(18));
        form.setBackground(rounded(Color.WHITE, 18));
        form.setElevation(dp(3));

        TextView formTitle = new TextView(this);
        formTitle.setText("Add New Event");
        formTitle.setTextSize(19);
        formTitle.setTextColor(darkText);
        formTitle.setTypeface(null, Typeface.BOLD);
        form.addView(formTitle);

        etTitle = createInput("Event title");
        etDescription = createInput("Event description");
        etVenue = createInput("Event venue");

        form.addView(etTitle);
        form.addView(etDescription);
        form.addView(etVenue);

        tvDate = createPickerText("📅  Select event date");
        tvTime = createPickerText("🕒  Select event time");

        form.addView(tvDate);
        form.addView(tvTime);

        tvDate.setOnClickListener(v -> openDatePicker());
        tvTime.setOnClickListener(v -> openTimePicker());

        btnSave = new Button(this);
        btnSave.setText("Save Event");
        btnSave.setAllCaps(false);
        btnSave.setTextColor(Color.WHITE);
        btnSave.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(purple)
        );

        LinearLayout.LayoutParams saveParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(50)
                );
        saveParams.setMargins(0, dp(15), 0, 0);
        form.addView(btnSave, saveParams);

        btnSave.setOnClickListener(v -> saveEvent());

        main.addView(form);

        TextView listTitle = new TextView(this);
        listTitle.setText("Your Events");
        listTitle.setTextSize(20);
        listTitle.setTextColor(darkText);
        listTitle.setTypeface(null, Typeface.BOLD);
        listTitle.setPadding(0, dp(25), 0, dp(12));
        main.addView(listTitle);

        eventsContainer = new LinearLayout(this);
        eventsContainer.setOrientation(LinearLayout.VERTICAL);
        main.addView(eventsContainer);

        scroll.addView(main);
        setContentView(scroll);
    }

    private EditText createInput(String hint) {

        EditText editText = new EditText(this);
        editText.setHint(hint);
        editText.setTextSize(14);
        editText.setSingleLine(false);
        editText.setPadding(dp(12), dp(10), dp(12), dp(10));
        editText.setBackground(rounded(
                Color.rgb(248, 246, 252), 12
        ));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
        params.setMargins(0, dp(12), 0, 0);
        editText.setLayoutParams(params);

        return editText;
    }

    private TextView createPickerText(String text) {

        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(14);
        view.setTextColor(darkText);
        view.setPadding(dp(13), dp(15), dp(13), dp(15));
        view.setBackground(rounded(
                Color.rgb(248, 246, 252), 12
        ));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
        params.setMargins(0, dp(12), 0, 0);
        view.setLayoutParams(params);

        return view;
    }

    private void openDatePicker() {

        Calendar now = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, day) -> {
                    selectedDate.set(Calendar.YEAR, year);
                    selectedDate.set(Calendar.MONTH, month);
                    selectedDate.set(Calendar.DAY_OF_MONTH, day);
                    dateSelected = true;

                    SimpleDateFormat sdf =
                            new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

                    tvDate.setText("📅  " + sdf.format(selectedDate.getTime()));
                },
                now.get(Calendar.YEAR),
                now.get(Calendar.MONTH),
                now.get(Calendar.DAY_OF_MONTH)
        );

        dialog.getDatePicker().setMinDate(System.currentTimeMillis());
        dialog.show();
    }

    private void openTimePicker() {

        Calendar now = Calendar.getInstance();

        TimePickerDialog dialog = new TimePickerDialog(
                this,
                (view, hour, minute) -> {
                    selectedDate.set(Calendar.HOUR_OF_DAY, hour);
                    selectedDate.set(Calendar.MINUTE, minute);
                    selectedDate.set(Calendar.SECOND, 0);
                    selectedDate.set(Calendar.MILLISECOND, 0);
                    timeSelected = true;

                    SimpleDateFormat sdf =
                            new SimpleDateFormat("hh:mm a", Locale.getDefault());

                    tvTime.setText("🕒  " + sdf.format(selectedDate.getTime()));
                },
                now.get(Calendar.HOUR_OF_DAY),
                now.get(Calendar.MINUTE),
                false
        );

        dialog.show();
    }

    private void saveEvent() {

        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String venue = etVenue.getText().toString().trim();

        if (title.isEmpty()) {
            etTitle.setError("Enter event title");
            return;
        }

        if (description.isEmpty()) {
            etDescription.setError("Enter event description");
            return;
        }

        if (venue.isEmpty()) {
            etVenue.setError("Enter event venue");
            return;
        }

        if (!dateSelected || !timeSelected) {
            Toast.makeText(this,
                    "Please select event date and time",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedDate.getTimeInMillis() <= System.currentTimeMillis()) {
            Toast.makeText(this,
                    "Please select a future date and time",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        btnSave.setEnabled(false);

        Map<String, Object> event = new HashMap<>();
        event.put("title", title);
        event.put("description", description);
        event.put("venue", venue);
        event.put("eventDate", new Timestamp(selectedDate.getTime()));
        event.put("isActive", true);
        event.put("createdAt", Timestamp.now());

        db.collection("events")
                .add(event)
                .addOnSuccessListener(documentReference -> {

                    Toast.makeText(this,
                            "Event added successfully!",
                            Toast.LENGTH_SHORT).show();

                    etTitle.setText("");
                    etDescription.setText("");
                    etVenue.setText("");

                    dateSelected = false;
                    timeSelected = false;

                    tvDate.setText("📅  Select event date");
                    tvTime.setText("🕒  Select event time");

                    btnSave.setEnabled(true);
                    loadEvents();
                })
                .addOnFailureListener(e -> {
                    btnSave.setEnabled(true);
                    Toast.makeText(this,
                            "Unable to save event: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void loadEvents() {

        eventsContainer.removeAllViews();

        db.collection("events")
                .get()
                .addOnSuccessListener(snapshot -> {

                    boolean found = false;

                    for (QueryDocumentSnapshot document : snapshot) {

                        Boolean active = document.getBoolean("isActive");

                        if (active == null || !active) {
                            continue;
                        }

                        Timestamp timestamp =
                                document.getTimestamp("eventDate");

                        if (timestamp == null ||
                                timestamp.toDate().before(new Date())) {
                            continue;
                        }

                        found = true;

                        String title = document.getString("title");
                        String description = document.getString("description");
                        String venue = document.getString("venue");

                        addEventCard(
                                document.getId(),
                                title == null ? "Untitled event" : title,
                                description == null ? "" : description,
                                venue == null ? "" : venue,
                                timestamp.toDate()
                        );
                    }

                    if (!found) {
                        TextView empty = new TextView(this);
                        empty.setText("No upcoming events added yet.");
                        empty.setTextColor(mutedText);
                        empty.setTextSize(14);
                        empty.setPadding(0, dp(10), 0, dp(10));
                        eventsContainer.addView(empty);
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Unable to load events: " + e.getMessage(),
                                Toast.LENGTH_LONG).show()
                );
    }

    private void addEventCard(
            String id,
            String title,
            String description,
            String venue,
            Date date
    ) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(15), dp(16), dp(15));
        card.setBackground(rounded(Color.WHITE, 16));
        card.setElevation(dp(2));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
        params.setMargins(0, 0, 0, dp(13));
        card.setLayoutParams(params);

        TextView name = new TextView(this);
        name.setText(title);
        name.setTextSize(17);
        name.setTextColor(darkText);
        name.setTypeface(null, Typeface.BOLD);
        card.addView(name);

        SimpleDateFormat sdf =
                new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());

        TextView details = new TextView(this);
        details.setText("📅 " + sdf.format(date) + "\n📍 " + venue);
        details.setTextSize(13);
        details.setTextColor(mutedText);
        details.setPadding(0, dp(8), 0, dp(8));
        card.addView(details);

        TextView desc = new TextView(this);
        desc.setText(description);
        desc.setTextSize(13);
        desc.setTextColor(darkText);
        card.addView(desc);

        Button deactivate = new Button(this);
        deactivate.setText("Deactivate Event");
        deactivate.setAllCaps(false);

        card.addView(deactivate);

        deactivate.setOnClickListener(v -> {

            deactivate.setEnabled(false);

            db.collection("events")
                    .document(id)
                    .update("isActive", false)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this,
                                "Event deactivated",
                                Toast.LENGTH_SHORT).show();
                        loadEvents();
                    })
                    .addOnFailureListener(e -> {
                        deactivate.setEnabled(true);
                        Toast.makeText(this,
                                "Unable to deactivate event",
                                Toast.LENGTH_SHORT).show();
                    });
        });

        eventsContainer.addView(card);
    }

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
