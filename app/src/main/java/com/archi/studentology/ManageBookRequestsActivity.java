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

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.Timestamp;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ManageBookRequestsActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private ListenerRegistration requestsListener;
    private LinearLayout requestsContainer;
    private TextView summaryText;

    private final int purple = Color.rgb(108, 66, 193);
    private final int background = Color.rgb(245, 243, 250);
    private final int darkText = Color.rgb(55, 45, 70);
    private final int mutedText = Color.rgb(125, 120, 135);
    private final int green = Color.rgb(35, 145, 95);
    private final int red = Color.rgb(190, 65, 65);
    private final int orange = Color.rgb(210, 135, 35);

    private boolean isAdmin = false;
    private final List<BookRequest> allRequests = new ArrayList<>();

    private static class BookRequest {
        String requestId, bookId, bookTitle, studentId, studentName;
        String status, requestType;
        Timestamp requestedAt, dueDate;

        BookRequest(String requestId, String bookId, String bookTitle,
                    String studentId, String studentName, String status,
                    String requestType, Timestamp requestedAt, Timestamp dueDate) {
            this.requestId = requestId;
            this.bookId = bookId;
            this.bookTitle = bookTitle;
            this.studentId = studentId;
            this.studentName = studentName;
            this.status = status;
            this.requestType = requestType;
            this.requestedAt = requestedAt;
            this.dueDate = dueDate;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        buildScreen();
        checkAdmin();
    }

    private void buildScreen() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackgroundColor(background);

        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setPadding(dp(20), dp(28), dp(20), dp(25));

        TextView brand = new TextView(this);
        brand.setText("STUDENTOLOGY");
        brand.setTextSize(13);
        brand.setTextColor(purple);
        brand.setLetterSpacing(0.12f);
        brand.setTypeface(null, Typeface.BOLD);
        main.addView(brand);

        TextView title = new TextView(this);
        title.setText("Book Requests 📚");
        title.setTextSize(26);
        title.setTextColor(darkText);
        title.setTypeface(null, Typeface.BOLD);
        title.setPadding(0, dp(12), 0, dp(5));
        main.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Manage borrowing and book return requests.");
        subtitle.setTextSize(13);
        subtitle.setTextColor(mutedText);
        subtitle.setPadding(0, 0, 0, dp(18));
        main.addView(subtitle);

        summaryText = new TextView(this);
        summaryText.setText("Loading requests...");
        summaryText.setTextSize(14);
        summaryText.setTextColor(purple);
        summaryText.setTypeface(null, Typeface.BOLD);
        summaryText.setPadding(dp(15), dp(14), dp(15), dp(14));
        summaryText.setBackground(rounded(Color.WHITE, 13));

        LinearLayout.LayoutParams summaryParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        summaryParams.setMargins(0, 0, 0, dp(18));
        main.addView(summaryText, summaryParams);

        requestsContainer = new LinearLayout(this);
        requestsContainer.setOrientation(LinearLayout.VERTICAL);
        main.addView(requestsContainer);

        scrollView.addView(main);
        setContentView(scrollView);
    }

    private void checkAdmin() {
        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "Please login first.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        String uid = auth.getCurrentUser().getUid();
        db.collection("users").document(uid).get()
                .addOnSuccessListener(document -> {
                    if (isFinishing() || isDestroyed()) return;

                    String role = document.getString("role");
                    if (!document.exists() || !"admin".equals(role)) {
                        Toast.makeText(this, "Admin access required.",
                                Toast.LENGTH_LONG).show();
                        finish();
                        return;
                    }

                    isAdmin = true;
                    loadRequests();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Unable to verify admin: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                    finish();
                });
    }

    private void loadRequests() {
        requestsListener = db.collection("bookRequests")
                .addSnapshotListener((snapshot, error) -> {
                    if (isFinishing() || isDestroyed()) return;

                    if (error != null) {
                        Toast.makeText(this, "Unable to load requests: " + error.getMessage(),
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    allRequests.clear();
                    if (snapshot != null) {
                        for (QueryDocumentSnapshot document : snapshot) {
                            String bookId = document.getString("bookId");
                            String bookTitle = document.getString("bookTitle");
                            String studentId = document.getString("studentId");
                            String studentName = document.getString("studentName");
                            String status = document.getString("status");
                            String requestType = document.getString("requestType");

                            allRequests.add(new BookRequest(
                                    document.getId(),
                                    bookId == null ? "" : bookId,
                                    bookTitle == null ? "Unknown Book" : bookTitle,
                                    studentId == null ? "" : studentId,
                                    studentName == null ? "Unknown Student" : studentName,
                                    status == null ? "pending" : status,
                                    requestType == null ? "borrow" : requestType,
                                    document.getTimestamp("requestedAt"),
                                    document.getTimestamp("dueDate")
                            ));
                        }
                    }
                    displayRequests();
                });
    }

    private void displayRequests() {
        requestsContainer.removeAllViews();
        int pending = 0, issued = 0, returnRequested = 0;

        for (BookRequest request : allRequests) {
            if ("pending".equals(request.status)) pending++;
            if ("issued".equals(request.status)) issued++;
            if ("return_requested".equals(request.status)) returnRequested++;
        }

        summaryText.setText("Pending: " + pending + "     Issued: " + issued
                + "\nReturn Requests: " + returnRequested);

        if (allRequests.isEmpty()) {
            showEmptyMessage("No book requests found.");
            return;
        }

        for (BookRequest request : allRequests) addRequestCard(request);
    }

    private void addRequestCard(BookRequest request) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        card.setBackground(rounded(Color.WHITE, 16));
        card.setElevation(dp(2));

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        cardParams.setMargins(0, 0, 0, dp(14));
        card.setLayoutParams(cardParams);

        TextView bookTitle = new TextView(this);
        bookTitle.setText("📘  " + request.bookTitle);
        bookTitle.setTextSize(17);
        bookTitle.setTextColor(darkText);
        bookTitle.setTypeface(null, Typeface.BOLD);
        card.addView(bookTitle);

        TextView student = new TextView(this);
        student.setText("Student: " + request.studentName);
        student.setTextSize(13);
        student.setTextColor(mutedText);
        student.setPadding(0, dp(9), 0, dp(5));
        card.addView(student);

        TextView studentId = new TextView(this);
        studentId.setText("Student ID: " + request.studentId);
        studentId.setTextSize(11);
        studentId.setTextColor(mutedText);
        card.addView(studentId);

        TextView status = new TextView(this);
        status.setText("Status: " + request.status.replace("_", " ")
                .toUpperCase(Locale.ROOT));
        status.setTextSize(12);
        status.setTypeface(null, Typeface.BOLD);
        status.setPadding(0, dp(10), 0, dp(8));

        if ("issued".equals(request.status) || "returned".equals(request.status)) {
            status.setTextColor(green);
        } else if ("rejected".equals(request.status)) {
            status.setTextColor(red);
        } else {
            status.setTextColor(orange);
        }
        card.addView(status);

        if (request.dueDate != null) {
            TextView due = new TextView(this);
            due.setText("Due Date: " + request.dueDate.toDate().toString());
            due.setTextSize(12);
            due.setTextColor(mutedText);
            due.setPadding(0, 0, 0, dp(8));
            card.addView(due);
        }

        if ("pending".equals(request.status)) {
            Button approve = createButton("Approve Request", green);
            Button reject = createButton("Reject Request", red);
            card.addView(approve);
            card.addView(reject);
            approve.setOnClickListener(v -> approveRequest(request));
            reject.setOnClickListener(v -> rejectRequest(request));
        } else if ("return_requested".equals(request.status)) {
            Button confirmReturn = createButton("Confirm Book Return", purple);
            card.addView(confirmReturn);
            confirmReturn.setOnClickListener(v -> confirmReturn(request));
        } else if ("issued".equals(request.status)) {
            TextView issuedInfo = new TextView(this);
            issuedInfo.setText("This book is currently issued to the student.");
            issuedInfo.setTextSize(12);
            issuedInfo.setTextColor(green);
            card.addView(issuedInfo);
        }

        requestsContainer.addView(card);
    }

    // APPROVE REQUEST: book, request and review eligibility are updated atomically.
    private void approveRequest(BookRequest request) {
        if (!isAdmin) return;

        if (request.bookId.isEmpty() || request.studentId.isEmpty()) {
            Toast.makeText(this, "Invalid book or student information.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        DocumentReference requestRef = db.collection("bookRequests")
                .document(request.requestId);
        DocumentReference bookRef = db.collection("books").document(request.bookId);
        DocumentReference eligibilityRef = bookRef.collection("reviewEligibleStudents")
                .document(request.studentId);

        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, 14);
        Timestamp dueDate = new Timestamp(calendar.getTime());

        db.runTransaction(transaction -> {
            DocumentSnapshot requestDoc = transaction.get(requestRef);
            DocumentSnapshot bookDoc = transaction.get(bookRef);

            if (!requestDoc.exists() || !bookDoc.exists()) {
                throw new IllegalStateException("Request or book not found.");
            }
            if (!"pending".equals(requestDoc.getString("status"))) {
                throw new IllegalStateException("This request is no longer pending.");
            }
            if (!"available".equals(bookDoc.getString("status"))) {
                throw new IllegalStateException("This book is no longer available.");
            }

            String studentId = requestDoc.getString("studentId");
            String actualBookId = requestDoc.getString("bookId");
            if (studentId == null || studentId.isEmpty()
                    || !request.studentId.equals(studentId)
                    || !request.bookId.equals(actualBookId)) {
                throw new IllegalStateException("Invalid student or book information.");
            }

            transaction.update(bookRef,
                    "status", "borrowed",
                    "borrowedBy", studentId,
                    "borrowedAt", FieldValue.serverTimestamp(),
                    "dueDate", dueDate);

            transaction.update(requestRef,
                    "status", "issued",
                    "dueDate", dueDate,
                    "approvedAt", FieldValue.serverTimestamp());

            Map<String, Object> eligibility = new HashMap<>();
            eligibility.put("studentId", studentId);
            eligibility.put("bookId", request.bookId);
            eligibility.put("eligibleAt", FieldValue.serverTimestamp());
            transaction.set(eligibilityRef, eligibility);

            return null;
        }).addOnSuccessListener(unused ->
                Toast.makeText(this,
                        "Book issued successfully. Student can now review this book.",
                        Toast.LENGTH_LONG).show()
        ).addOnFailureListener(e ->
                Toast.makeText(this, "Approval failed: " + e.getMessage(),
                        Toast.LENGTH_LONG).show()
        );
    }

    private void rejectRequest(BookRequest request) {
        if (!isAdmin) return;

        DocumentReference requestRef = db.collection("bookRequests")
                .document(request.requestId);

        db.runTransaction(transaction -> {
            DocumentSnapshot requestDoc = transaction.get(requestRef);
            if (!requestDoc.exists()) {
                throw new IllegalStateException("Request not found.");
            }
            if (!"pending".equals(requestDoc.getString("status"))) {
                throw new IllegalStateException("This request is no longer pending.");
            }

            transaction.update(requestRef,
                    "status", "rejected",
                    "rejectedAt", FieldValue.serverTimestamp());
            return null;
        }).addOnSuccessListener(unused ->
                Toast.makeText(this, "Borrow request rejected.",
                        Toast.LENGTH_SHORT).show()
        ).addOnFailureListener(e ->
                Toast.makeText(this, "Rejection failed: " + e.getMessage(),
                        Toast.LENGTH_LONG).show()
        );
    }

    private void confirmReturn(BookRequest request) {
        if (!isAdmin) return;

        DocumentReference requestRef = db.collection("bookRequests")
                .document(request.requestId);
        DocumentReference bookRef = db.collection("books").document(request.bookId);

        db.runTransaction(transaction -> {
            DocumentSnapshot requestDoc = transaction.get(requestRef);
            DocumentSnapshot bookDoc = transaction.get(bookRef);

            if (!requestDoc.exists() || !bookDoc.exists()) {
                throw new IllegalStateException("Request or book not found.");
            }
            if (!"return_requested".equals(requestDoc.getString("status"))) {
                throw new IllegalStateException("Return request is no longer active.");
            }
            if (!"borrowed".equals(bookDoc.getString("status"))) {
                throw new IllegalStateException("Book is not marked as borrowed.");
            }

            String borrowedBy = bookDoc.getString("borrowedBy");
            String studentId = requestDoc.getString("studentId");
            if (borrowedBy == null || !borrowedBy.equals(studentId)) {
                throw new IllegalStateException("This book belongs to another student.");
            }

            transaction.update(bookRef,
                    "status", "available",
                    "borrowedBy", null,
                    "borrowedAt", null,
                    "dueDate", null);

            transaction.update(requestRef,
                    "status", "returned",
                    "returnedAt", FieldValue.serverTimestamp());

            // Do not delete reviewEligibleStudents: returned students stay eligible.
            return null;
        }).addOnSuccessListener(unused ->
                Toast.makeText(this, "Book return confirmed. Book is now available.",
                        Toast.LENGTH_LONG).show()
        ).addOnFailureListener(e ->
                Toast.makeText(this, "Return confirmation failed: " + e.getMessage(),
                        Toast.LENGTH_LONG).show()
        );
    }

    private Button createButton(String text, int color) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(13);
        button.setAllCaps(false);
        button.setTextColor(Color.WHITE);
        button.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(color));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(46));
        params.setMargins(0, dp(6), 0, dp(4));
        button.setLayoutParams(params);
        return button;
    }

    private void showEmptyMessage(String message) {
        TextView empty = new TextView(this);
        empty.setText("📚\n\n" + message);
        empty.setTextSize(14);
        empty.setTextColor(mutedText);
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(dp(15), dp(25), dp(15), dp(25));
        empty.setBackground(rounded(Color.WHITE, 14));
        requestsContainer.addView(empty);
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (requestsListener != null) {
            requestsListener.remove();
            requestsListener = null;
        }
    }
}
