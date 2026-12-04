package com.archi.studentology;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class BookDetailsActivity extends AppCompatActivity {

    private final int purple = Color.rgb(108, 66, 193);
    private final int background = Color.rgb(245, 243, 250);
    private final int darkText = Color.rgb(55, 45, 70);
    private final int muted = Color.rgb(125, 120, 135);
    private final int gold = Color.rgb(245, 170, 35);
    private final int green = Color.rgb(35, 145, 95);
    private final int red = Color.rgb(190, 65, 65);

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private String bookId;
    private String bookTitle = "Book";
    private String bookStatus = "available";

    private int selectedRating = 0;

    private boolean saving = false;
    private boolean canReview = false;
    private boolean eligibilityChecked = false;
    private boolean myReviewLoaded = false;

    private ImageView ivBookImage;

    private TextView tvTitle;
    private TextView tvAuthor;
    private TextView tvCategory;
    private TextView tvPrice;
    private TextView tvCondition;
    private TextView tvDescription;
    private TextView tvStatus;

    private TextView tvAverage;
    private TextView tvCount;
    private TextView tvStarHint;
    private TextView tvReviewAccess;

    private LinearLayout starsLayout;
    private LinearLayout reviewsLayout;
    private LinearLayout reviewForm;

    private EditText etReview;

    private Button btnSaveReview;
    private Button btnBorrow;

    private ListenerRegistration bookListener;
    private ListenerRegistration reviewsListener;
    private ListenerRegistration eligibilityListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        bookId = getIntent().getStringExtra("bookId");

        if (bookId == null || bookId.trim().isEmpty()) {
            Toast.makeText(
                    this,
                    "Book details not found.",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        buildScreen();
        loadBook();
        loadReviews();
        checkReviewEligibility();
    }

    private void buildScreen() {

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(background);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(25), dp(20), dp(30));

        TextView brand = text("STUDENTOLOGY", 13, purple, true);
        brand.setLetterSpacing(.12f);
        root.addView(brand);

        TextView heading = text("Book Details", 25, darkText, true);
        heading.setPadding(0, dp(12), 0, dp(18));
        root.addView(heading);


        LinearLayout info = card();

        ivBookImage = new ImageView(this);
        ivBookImage.setScaleType(ImageView.ScaleType.FIT_CENTER);
        ivBookImage.setBackground(
                rounded(Color.rgb(241, 235, 252), 13)
        );
        ivBookImage.setClipToOutline(true);
        ivBookImage.setImageResource(android.R.drawable.ic_menu_gallery);

        LinearLayout.LayoutParams imageParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(250)
                );

        imageParams.setMargins(0, 0, 0, dp(12));
        info.addView(ivBookImage, imageParams);

        tvTitle = text("Loading...", 22, darkText, true);
        tvTitle.setGravity(Gravity.CENTER);
        tvTitle.setPadding(0, dp(12), 0, dp(7));
        info.addView(tvTitle);

        tvAuthor = text("", 14, muted, false);
        tvAuthor.setGravity(Gravity.CENTER);
        info.addView(tvAuthor);

        tvCategory = text("", 13, purple, true);
        tvCategory.setGravity(Gravity.CENTER);
        tvCategory.setPadding(0, dp(12), 0, dp(10));
        info.addView(tvCategory);


        tvPrice = text("", 16, darkText, true);
        tvPrice.setGravity(Gravity.CENTER);
        tvPrice.setPadding(0, dp(5), 0, dp(7));
        info.addView(tvPrice);


        tvCondition = text("", 14, muted, true);
        tvCondition.setGravity(Gravity.CENTER);
        tvCondition.setPadding(0, dp(4), 0, dp(10));
        info.addView(tvCondition);

        tvStatus = text("", 13, green, true);
        tvStatus.setGravity(Gravity.CENTER);
        info.addView(tvStatus);

        root.addView(info);


        addSection(root, "About this book");

        LinearLayout descriptionCard = card();

        tvDescription = text(
                "Loading description...",
                14,
                muted,
                false
        );

        tvDescription.setLineSpacing(dp(3), 1f);

        descriptionCard.addView(tvDescription);
        root.addView(descriptionCard);


        addSection(root, "Student Ratings & Reviews");

        LinearLayout summary = card();
        summary.setGravity(Gravity.CENTER);

        tvAverage = text("—", 34, darkText, true);
        tvAverage.setGravity(Gravity.CENTER);
        summary.addView(tvAverage);

        TextView outOf = text("out of 5", 13, muted, false);
        outOf.setGravity(Gravity.CENTER);
        summary.addView(outOf);

        tvCount = text("No ratings yet", 13, muted, false);
        tvCount.setGravity(Gravity.CENTER);
        tvCount.setPadding(0, dp(5), 0, 0);
        summary.addView(tvCount);

        root.addView(summary);


        addSection(root, "Write your review");

        reviewForm = card();

        tvReviewAccess = text(
                "Checking your borrowing history...",
                13,
                muted,
                false
        );

        reviewForm.addView(tvReviewAccess);

        tvStarHint = text("Select a rating", 13, muted, true);
        tvStarHint.setPadding(0, dp(10), 0, 0);
        reviewForm.addView(tvStarHint);

        starsLayout = new LinearLayout(this);
        starsLayout.setGravity(Gravity.CENTER_VERTICAL);
        starsLayout.setPadding(0, dp(8), 0, dp(12));

        reviewForm.addView(starsLayout);

        drawStars();

        etReview = new EditText(this);
        etReview.setHint("Write your experience with this book (optional)");
        etReview.setTextSize(14);
        etReview.setMinLines(3);
        etReview.setMaxLines(5);
        etReview.setGravity(Gravity.TOP | Gravity.START);
        etReview.setPadding(dp(12), dp(12), dp(12), dp(12));
        etReview.setBackground(
                rounded(Color.rgb(248, 247, 251), 12)
        );

        reviewForm.addView(etReview);

        btnSaveReview = new Button(this);
        btnSaveReview.setText("Submit Rating & Review");
        btnSaveReview.setAllCaps(false);
        btnSaveReview.setTextColor(Color.WHITE);

        btnSaveReview.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(purple)
        );

        LinearLayout.LayoutParams saveParams =
                new LinearLayout.LayoutParams(-1, dp(48));

        saveParams.setMargins(0, dp(12), 0, 0);

        reviewForm.addView(btnSaveReview, saveParams);

        btnSaveReview.setOnClickListener(v -> saveReview());

        reviewForm.setVisibility(View.GONE);
        root.addView(reviewForm);

        // STUDENT REVIEWS
        addSection(root, "Reviews from students");

        reviewsLayout = new LinearLayout(this);
        reviewsLayout.setOrientation(LinearLayout.VERTICAL);

        root.addView(reviewsLayout);

        // BORROW BUTTON
        btnBorrow = new Button(this);
        btnBorrow.setText("Borrow Book");
        btnBorrow.setAllCaps(false);
        btnBorrow.setTextSize(15);
        btnBorrow.setTextColor(Color.WHITE);

        btnBorrow.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(purple)
        );

        LinearLayout.LayoutParams borrowParams =
                new LinearLayout.LayoutParams(-1, dp(52));

        borrowParams.setMargins(0, dp(20), 0, 0);

        root.addView(btnBorrow, borrowParams);

        btnBorrow.setOnClickListener(v -> requestBorrow());

        scroll.addView(root);
        setContentView(scroll);
    }

    // LOAD BOOK DETAILS FROM FIRESTORE
    private void loadBook() {

        bookListener = db.collection("books")
                .document(bookId)
                .addSnapshotListener((doc, error) -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    if (error != null) {
                        toast("Unable to load book: " + error.getMessage());
                        return;
                    }

                    if (doc == null || !doc.exists()) {
                        toast("This book no longer exists.");
                        finish();
                        return;
                    }

                    bookTitle = value(
                            doc.getString("title"),
                            "Untitled Book"
                    );

                    tvTitle.setText(bookTitle);

                    tvAuthor.setText("by " + value(
                            doc.getString("author"),
                            "Unknown Author"
                    ));

                    tvCategory.setText(value(
                            doc.getString("category"),
                            "Other"
                    ));

                    // PRICE
                    double price = getBookPrice(doc.get("price"));
                    tvPrice.setText("Price: " + formatPrice(price));

                    // CONDITION
                    tvCondition.setText(
                            "Condition: " + value(
                                    doc.getString("condition"),
                                    "Not specified"
                            )
                    );

                    // IMAGE
                    String imageBase64 = doc.getString("imageBase64");
                    displayBookImage(imageBase64);

                    tvDescription.setText(value(
                            doc.getString("description"),
                            "No description has been added for this book."
                    ));

                    bookStatus = value(
                            doc.getString("status"),
                            "available"
                    );

                    if (bookStatus.equalsIgnoreCase("borrowed")) {

                        tvStatus.setText("● Currently Borrowed");
                        tvStatus.setTextColor(red);

                        btnBorrow.setText("Currently Unavailable");
                        btnBorrow.setEnabled(false);

                        btnBorrow.setBackgroundTintList(
                                android.content.res.ColorStateList.valueOf(
                                        Color.LTGRAY
                                )
                        );

                    } else {

                        tvStatus.setText("● Available");
                        tvStatus.setTextColor(green);

                        btnBorrow.setText("Borrow Book");
                        btnBorrow.setEnabled(true);

                        btnBorrow.setBackgroundTintList(
                                android.content.res.ColorStateList.valueOf(
                                        purple
                                )
                        );
                    }
                });
    }

    private double getBookPrice(Object value) {

        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }

        if (value instanceof String) {
            try {
                return Double.parseDouble((String) value);
            } catch (NumberFormatException ignored) {
                return 0;
            }
        }

        return 0;
    }

    private String formatPrice(double price) {

        if (price == Math.floor(price)) {
            return String.format(
                    Locale.getDefault(),
                    "₹%.0f",
                    price
            );
        }

        return String.format(
                Locale.getDefault(),
                "₹%.2f",
                price
        );
    }

    // DISPLAY FIRESTORE BASE64 IMAGE
    private void displayBookImage(String imageBase64) {

        if (ivBookImage == null) {
            return;
        }

        if (imageBase64 == null || imageBase64.trim().isEmpty()) {
            ivBookImage.setImageResource(
                    android.R.drawable.ic_menu_gallery
            );
            ivBookImage.setScaleType(ImageView.ScaleType.CENTER);
            return;
        }

        try {

            byte[] imageBytes = Base64.decode(
                    imageBase64,
                    Base64.DEFAULT
            );

            Bitmap bitmap = BitmapFactory.decodeByteArray(
                    imageBytes,
                    0,
                    imageBytes.length
            );

            if (bitmap != null) {
                ivBookImage.setImageBitmap(bitmap);
                ivBookImage.setScaleType(ImageView.ScaleType.FIT_CENTER);
            } else {
                showDefaultBookImage();
            }

        } catch (Exception e) {
            showDefaultBookImage();
        }
    }

    private void showDefaultBookImage() {

        if (ivBookImage != null) {
            ivBookImage.setImageResource(
                    android.R.drawable.ic_menu_gallery
            );
            ivBookImage.setScaleType(ImageView.ScaleType.CENTER);
        }
    }

    // DRAW SELECTABLE STARS
    private void drawStars() {

        if (starsLayout == null) {
            return;
        }

        starsLayout.removeAllViews();

        for (int i = 1; i <= 5; i++) {

            final int value = i;

            TextView star = text(
                    i <= selectedRating ? "★" : "☆",
                    35,
                    gold,
                    true
            );

            star.setPadding(dp(5), 0, dp(5), 0);

            star.setOnClickListener(v -> {

                selectedRating = value;

                tvStarHint.setText(
                        "Your rating: " + selectedRating + " / 5"
                );

                drawStars();
            });

            starsLayout.addView(star);
        }
    }

    // CHECK REVIEW ELIGIBILITY
    private void checkReviewEligibility() {

        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {

            eligibilityChecked = true;
            canReview = false;

            reviewForm.setVisibility(View.GONE);

            return;
        }

        eligibilityListener = db.collection("books")
                .document(bookId)
                .collection("reviewEligibleStudents")
                .document(user.getUid())
                .addSnapshotListener((snapshot, error) -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    if (error != null) {

                        eligibilityChecked = false;
                        canReview = false;

                        reviewForm.setVisibility(View.GONE);

                        // Keep the form hidden until eligibility is verified.
                        return;
                    }

                    eligibilityChecked = true;

                    canReview = snapshot != null && snapshot.exists();

                    if (canReview) {

                        reviewForm.setVisibility(View.VISIBLE);

                        tvReviewAccess.setText(
                                "You have borrowed this book. You can rate and review it."
                        );

                        if (!myReviewLoaded) {
                            loadMyReview();
                        }

                    } else {

                        reviewForm.setVisibility(View.GONE);
                    }
                });
    }

    // LOAD ALL REVIEWS
    private void loadReviews() {

        reviewsListener = db.collection("books")
                .document(bookId)
                .collection("reviews")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshot, error) -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    if (error != null) {
                        toast("Unable to load reviews: " + error.getMessage());
                        return;
                    }

                    reviewsLayout.removeAllViews();

                    if (snapshot == null || snapshot.isEmpty()) {

                        tvAverage.setText("—");
                        tvCount.setText("No ratings yet");

                        reviewsLayout.addView(text(
                                "Be the first eligible student to rate this book.",
                                13,
                                muted,
                                false
                        ));

                        return;
                    }

                    double total = 0;
                    int count = 0;

                    for (QueryDocumentSnapshot review : snapshot) {

                        Object raw = review.get("rating");

                        if (raw instanceof Number) {

                            int rating = ((Number) raw).intValue();

                            if (rating >= 1 && rating <= 5) {
                                total += rating;
                                count++;
                            }
                        }

                        addReview(review);
                    }

                    if (count > 0) {

                        tvAverage.setText(String.format(
                                Locale.getDefault(),
                                "%.1f ★",
                                total / count
                        ));

                        tvCount.setText(
                                count + (count == 1
                                        ? " student rating"
                                        : " student ratings")
                        );

                    } else {

                        tvAverage.setText("—");
                        tvCount.setText("No ratings yet");
                    }
                });
    }

    // DISPLAY INDIVIDUAL REVIEW
    private void addReview(DocumentSnapshot review) {

        LinearLayout item = card();

        TextView name = text(
                value(review.getString("studentName"), "Student"),
                14,
                darkText,
                true
        );

        item.addView(name);

        Object raw = review.get("rating");

        int rating = raw instanceof Number
                ? ((Number) raw).intValue()
                : 0;

        StringBuilder stars = new StringBuilder();

        for (int i = 1; i <= 5; i++) {
            stars.append(i <= rating ? "★" : "☆");
        }

        TextView starText = text(
                stars.toString(),
                17,
                gold,
                true
        );

        starText.setPadding(0, dp(4), 0, dp(5));

        item.addView(starText);

        String bodyText = value(
                review.getString("review"),
                ""
        );

        if (!bodyText.isEmpty()) {
            item.addView(text(bodyText, 13, muted, false));
        }

        FirebaseUser current = auth.getCurrentUser();

        if (current != null
                && review.getId().equals(current.getUid())) {

            TextView yours = text(
                    "Your review",
                    11,
                    purple,
                    true
            );

            yours.setPadding(0, dp(6), 0, 0);

            item.addView(yours);
        }

        reviewsLayout.addView(item);
    }

    // LOAD CURRENT STUDENT'S REVIEW
    private void loadMyReview() {

        FirebaseUser user = auth.getCurrentUser();

        if (user == null || !canReview) {
            return;
        }

        db.collection("books")
                .document(bookId)
                .collection("reviews")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(doc -> {

                    if (isFinishing() || isDestroyed() || !canReview) {
                        return;
                    }

                    myReviewLoaded = true;

                    if (!doc.exists()) {
                        return;
                    }

                    Object raw = doc.get("rating");

                    if (raw instanceof Number) {

                        selectedRating = ((Number) raw).intValue();

                        tvStarHint.setText(
                                "Your rating: " + selectedRating + " / 5"
                        );

                        drawStars();
                    }

                    etReview.setText(
                            value(doc.getString("review"), "")
                    );

                    btnSaveReview.setText("Update Rating & Review");
                })
                .addOnFailureListener(e ->
                        toast("Unable to load your review: " + e.getMessage())
                );
    }

    // SAVE OR UPDATE REVIEW
    private void saveReview() {

        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            toast("Please login to submit a rating.");
            return;
        }

        if (!eligibilityChecked || !canReview) {

            toast("Only students who have borrowed this book can rate it.");

            return;
        }

        if (selectedRating < 1 || selectedRating > 5) {

            toast("Please select 1 to 5 stars.");

            return;
        }

        String reviewText = etReview.getText().toString().trim();

        if (reviewText.length() > 1000) {

            toast("Review must be 1000 characters or less.");

            return;
        }

        if (saving) {
            return;
        }

        saving = true;
        btnSaveReview.setEnabled(false);

        String uid = user.getUid();

        // Re-check eligibility immediately before saving.
        db.collection("books")
                .document(bookId)
                .collection("reviewEligibleStudents")
                .document(uid)
                .get()
                .addOnSuccessListener(eligibility -> {

                    if (!eligibility.exists()) {

                        canReview = false;
                        reviewForm.setVisibility(View.GONE);

                        reviewFailed(
                                "You are not eligible to review this book."
                        );

                        return;
                    }

                    db.collection("users")
                            .document(uid)
                            .get()
                            .addOnSuccessListener(profile -> {

                                String studentName = value(
                                        profile.getString("name"),
                                        "Student"
                                );

                                db.collection("books")
                                        .document(bookId)
                                        .collection("reviews")
                                        .document(uid)
                                        .get()
                                        .addOnSuccessListener(old -> {

                                            Map<String, Object> data =
                                                    new HashMap<>();

                                            data.put("studentId", uid);
                                            data.put("studentName", studentName);
                                            data.put("rating", selectedRating);
                                            data.put("review", reviewText);

                                            data.put(
                                                    "updatedAt",
                                                    FieldValue.serverTimestamp()
                                            );

                                            data.put(
                                                    "createdAt",
                                                    old.exists()
                                                            && old.get("createdAt") != null
                                                            ? old.get("createdAt")
                                                            : FieldValue.serverTimestamp()
                                            );

                                            db.collection("books")
                                                    .document(bookId)
                                                    .collection("reviews")
                                                    .document(uid)
                                                    .set(data)
                                                    .addOnSuccessListener(unused -> {

                                                        saving = false;

                                                        btnSaveReview.setEnabled(true);

                                                        btnSaveReview.setText(
                                                                "Update Rating & Review"
                                                        );

                                                        myReviewLoaded = true;

                                                        toast(
                                                                "Your rating has been saved!"
                                                        );
                                                    })
                                                    .addOnFailureListener(e ->
                                                            reviewFailed(e.getMessage())
                                                    );

                                        })
                                        .addOnFailureListener(e ->
                                                reviewFailed(e.getMessage())
                                        );

                            })
                            .addOnFailureListener(e ->
                                    reviewFailed(e.getMessage())
                            );

                })
                .addOnFailureListener(e ->
                        reviewFailed(e.getMessage())
                );
    }

    private void reviewFailed(String message) {

        saving = false;

        if (btnSaveReview != null) {
            btnSaveReview.setEnabled(true);
        }

        toast("Could not save review: " + message);
    }

    // BORROW REQUEST
    private void requestBorrow() {

        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            toast("Please login first.");
            return;
        }

        if (!bookStatus.equalsIgnoreCase("available")) {
            toast("This book is not available.");
            return;
        }

        String uid = user.getUid();

        db.collection("bookRequests")
                .whereEqualTo("studentId", uid)
                .whereEqualTo("bookId", bookId)
                .get()
                .addOnSuccessListener(snapshot -> {

                    for (QueryDocumentSnapshot doc : snapshot) {

                        String status = doc.getString("status");

                        if ("pending".equals(status)
                                || "issued".equals(status)
                                || "return_requested".equals(status)) {

                            toast(
                                    "You already have an active request for this book."
                            );

                            return;
                        }
                    }

                    createBorrowRequest(uid);
                })
                .addOnFailureListener(e ->
                        toast("Unable to check requests: " + e.getMessage())
                );
    }


    private void createBorrowRequest(String uid) {

        db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(profile -> {

                    Map<String, Object> request = new HashMap<>();

                    request.put("bookId", bookId);
                    request.put("bookTitle", bookTitle);
                    request.put("studentId", uid);

                    request.put(
                            "studentName",
                            value(profile.getString("name"), "Student")
                    );

                    request.put("requestType", "borrow");
                    request.put("status", "pending");

                    request.put(
                            "requestedAt",
                            FieldValue.serverTimestamp()
                    );

                    db.collection("bookRequests")
                            .add(request)
                            .addOnSuccessListener(ref ->
                                    toast("Borrow request submitted successfully!")
                            )
                            .addOnFailureListener(e ->
                                    toast("Request failed: " + e.getMessage())
                            );

                })
                .addOnFailureListener(e ->
                        toast("Unable to load student profile: " + e.getMessage())
                );
    }


    private void addSection(LinearLayout parent, String label) {

        TextView heading = text(label, 18, darkText, true);

        heading.setPadding(0, dp(20), 0, dp(11));

        parent.addView(heading);
    }


    private LinearLayout card() {

        LinearLayout layout = new LinearLayout(this);

        layout.setOrientation(LinearLayout.VERTICAL);

        layout.setPadding(
                dp(16),
                dp(15),
                dp(16),
                dp(15)
        );

        layout.setBackground(rounded(Color.WHITE, 16));
        layout.setElevation(dp(2));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, -2);

        params.setMargins(0, 0, 0, dp(13));

        layout.setLayoutParams(params);

        return layout;
    }

    private TextView text(
            String value,
            int size,
            int color,
            boolean bold
    ) {

        TextView view = new TextView(this);

        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);

        if (bold) {
            view.setTypeface(null, Typeface.BOLD);
        }

        return view;
    }

    // SAFE STRING VALUE
    private String value(String value, String fallback) {

        return value == null || value.trim().isEmpty()
                ? fallback
                : value.trim();
    }


    private GradientDrawable rounded(int color, int radius) {

        GradientDrawable drawable = new GradientDrawable();

        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));

        return drawable;
    }


    private int dp(int value) {

        return (int) (
                value * getResources().getDisplayMetrics().density
        );
    }

    // TOAST
    private void toast(String message) {

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
        ).show();
    }

    @Override
    protected void onDestroy() {

        super.onDestroy();

        if (bookListener != null) {
            bookListener.remove();
        }

        if (reviewsListener != null) {
            reviewsListener.remove();
        }

        if (eligibilityListener != null) {
            eligibilityListener.remove();
        }
    }
}