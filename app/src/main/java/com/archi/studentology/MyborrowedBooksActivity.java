
package com.archi.studentology;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MyborrowedBooksActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private String studentId;

    private LinearLayout booksContainer;
    private TextView summaryText;

    private ListenerRegistration listener;

    private final int purple = Color.rgb(108, 66, 193);
    private final int background = Color.rgb(245, 243, 250);
    private final int darkText = Color.rgb(55, 45, 70);
    private final int mutedText = Color.rgb(125, 120, 135);
    private final int green = Color.rgb(35, 145, 95);
    private final int orange = Color.rgb(210, 135, 35);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        db = FirebaseFirestore.getInstance();

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            finish();
            return;
        }

        studentId = FirebaseAuth.getInstance()
                .getCurrentUser().getUid();

        buildScreen();
        loadBorrowedBooks();
    }

    private void buildScreen() {

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackgroundColor(background);

        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setPadding(dp(20), dp(30), dp(20), dp(25));

        TextView heading = new TextView(this);
        heading.setText("STUDENTOLOGY");
        heading.setTextColor(purple);
        heading.setTextSize(13);
        heading.setTypeface(null, Typeface.BOLD);
        main.addView(heading);

        TextView title = new TextView(this);
        title.setText("My Borrowed Books 📚");
        title.setTextColor(darkText);
        title.setTextSize(26);
        title.setTypeface(null, Typeface.BOLD);
        title.setPadding(0, dp(15), 0, dp(5));
        main.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Track your borrowed books and return dates.");
        subtitle.setTextColor(mutedText);
        subtitle.setTextSize(13);
        subtitle.setPadding(0, 0, 0, dp(20));
        main.addView(subtitle);

        summaryText = new TextView(this);
        summaryText.setText("Loading your books...");
        summaryText.setTextSize(14);
        summaryText.setTextColor(purple);
        summaryText.setTypeface(null, Typeface.BOLD);
        summaryText.setPadding(dp(15), dp(15), dp(15), dp(15));
        summaryText.setBackground(rounded(Color.WHITE, 14));

        LinearLayout.LayoutParams summaryParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        summaryParams.setMargins(0, 0, 0, dp(18));
        main.addView(summaryText, summaryParams);

        booksContainer = new LinearLayout(this);
        booksContainer.setOrientation(LinearLayout.VERTICAL);
        main.addView(booksContainer);

        scrollView.addView(main);
        setContentView(scrollView);
    }

    private void loadBorrowedBooks() {

        listener = db.collection("bookRequests")
                .whereEqualTo("studentId", studentId)
                .addSnapshotListener((snapshot, error) -> {

                    if (isFinishing() || isDestroyed()) return;

                    if (error != null) {
                        Toast.makeText(
                                this,
                                "Unable to load books: " + error.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                        return;
                    }

                    booksContainer.removeAllViews();

                    int activeCount = 0;
                    int returnRequestedCount = 0;
                    int returnedCount = 0;

                    if (snapshot != null) {

                        for (DocumentSnapshot document : snapshot.getDocuments()) {

                            String status = document.getString("status");

                            if ("issued".equals(status)) {
                                activeCount++;
                                addBookCard(document);
                            } else if ("return_requested".equals(status)) {
                                returnRequestedCount++;
                                addBookCard(document);
                            } else if ("returned".equals(status)) {
                                returnedCount++;
                            }
                        }
                    }

                    summaryText.setText(
                            "Currently Borrowed: " + activeCount
                                    + "\nReturn Requested: " + returnRequestedCount
                                    + "\nReturned Books: " + returnedCount
                    );

                    if (activeCount == 0 && returnRequestedCount == 0) {
                        showEmptyMessage("You have no currently borrowed books.");
                    }

                    if (returnedCount > 0) {
                        addHistorySection(returnedCount);
                    }
                });
    }

    private void addBookCard(DocumentSnapshot document) {

        String bookTitle = document.getString("bookTitle");
        String status = document.getString("status");

        if (bookTitle == null) bookTitle = "Unknown Book";

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(17), dp(17), dp(17), dp(17));
        card.setBackground(rounded(Color.WHITE, 16));
        card.setElevation(dp(2));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 0, 0, dp(15));
        card.setLayoutParams(params);

        TextView title = new TextView(this);
        title.setText("📘  " + bookTitle);
        title.setTextColor(darkText);
        title.setTextSize(18);
        title.setTypeface(null, Typeface.BOLD);
        card.addView(title);

        TextView statusText = new TextView(this);
        statusText.setText(
                "Status: " + status.replace("_", " ").toUpperCase(Locale.ROOT)
        );
        statusText.setTextSize(13);
        statusText.setTypeface(null, Typeface.BOLD);
        statusText.setPadding(0, dp(12), 0, dp(8));

        statusText.setTextColor(
                "issued".equals(status) ? green : orange
        );

        card.addView(statusText);

        Timestamp dueDate = document.getTimestamp("dueDate");

        if (dueDate != null) {
            addInfo(card, "Due Date: " + formatDate(dueDate));
        }

        Timestamp requestedAt = document.getTimestamp("requestedAt");

        if (requestedAt != null) {
            addInfo(card, "Requested On: " + formatDate(requestedAt));
        }

        if ("issued".equals(status)) {

            Button returnButton = new Button(this);
            returnButton.setText("Request Return");
            returnButton.setTextColor(Color.WHITE);
            returnButton.setTextSize(13);
            returnButton.setAllCaps(false);
            returnButton.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(purple)
            );

            card.addView(returnButton);

            returnButton.setOnClickListener(v ->
                    requestReturn(document.getId(), returnButton)
            );

        } else if ("return_requested".equals(status)) {

            TextView message = new TextView(this);
            message.setText("Waiting for admin to confirm your return.");
            message.setTextColor(orange);
            message.setTextSize(12);
            message.setPadding(0, dp(8), 0, 0);
            card.addView(message);
        }

        booksContainer.addView(card);
    }

    private void requestReturn(String requestId, Button button) {

        button.setEnabled(false);
        button.setText("Please wait...");

        db.collection("bookRequests")
                .document(requestId)
                .get()
                .addOnSuccessListener(document -> {

                    if (!document.exists()
                            || !studentId.equals(document.getString("studentId"))
                            || !"issued".equals(document.getString("status"))) {

                        button.setEnabled(true);
                        button.setText("Request Return");

                        Toast.makeText(
                                this,
                                "This book is no longer available for return request.",
                                Toast.LENGTH_LONG
                        ).show();

                        return;
                    }

                    db.collection("bookRequests")
                            .document(requestId)
                            .update(
                                    "status", "return_requested",
                                    "returnRequestedAt", com.google.firebase.firestore.FieldValue.serverTimestamp()
                            )
                            .addOnSuccessListener(unused -> {

                                Toast.makeText(
                                        this,
                                        "Return request sent to admin.",
                                        Toast.LENGTH_SHORT
                                ).show();

                            })
                            .addOnFailureListener(e -> {

                                button.setEnabled(true);
                                button.setText("Request Return");

                                Toast.makeText(
                                        this,
                                        "Failed: " + e.getMessage(),
                                        Toast.LENGTH_LONG
                                ).show();
                            });
                })
                .addOnFailureListener(e -> {

                    button.setEnabled(true);
                    button.setText("Request Return");

                    Toast.makeText(
                            this,
                            "Error: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private void addHistorySection(int count) {

        TextView history = new TextView(this);
        history.setText("Returned Books History");
        history.setTextSize(17);
        history.setTextColor(darkText);
        history.setTypeface(null, Typeface.BOLD);
        history.setPadding(0, dp(12), 0, dp(10));

        booksContainer.addView(history);

        TextView historyInfo = new TextView(this);
        historyInfo.setText(
                count + " book(s) successfully returned."
        );
        historyInfo.setTextSize(13);
        historyInfo.setTextColor(mutedText);
        historyInfo.setPadding(dp(15), dp(15), dp(15), dp(15));
        historyInfo.setBackground(rounded(Color.WHITE, 14));

        booksContainer.addView(historyInfo);
    }

    private void addInfo(LinearLayout card, String value) {

        TextView info = new TextView(this);
        info.setText(value);
        info.setTextSize(12);
        info.setTextColor(mutedText);
        info.setPadding(0, dp(3), 0, dp(5));
        card.addView(info);
    }

    private String formatDate(Timestamp timestamp) {

        SimpleDateFormat format =
                new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

        return format.format(timestamp.toDate());
    }

    private void showEmptyMessage(String message) {

        TextView empty = new TextView(this);
        empty.setText("📚\n\n" + message);
        empty.setTextSize(14);
        empty.setTextColor(mutedText);
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(dp(20), dp(25), dp(20), dp(25));
        empty.setBackground(rounded(Color.WHITE, 15));

        booksContainer.addView(empty);
    }

    private GradientDrawable rounded(int color, int radius) {

        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));

        return drawable;
    }

    private int dp(int value) {
        return (int) (value *
                getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (listener != null) {
            listener.remove();
            listener = null;
        }
    }
}
