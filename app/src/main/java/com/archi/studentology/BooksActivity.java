package com.archi.studentology;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;

public class BooksActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private ListenerRegistration booksListener;

    private LinearLayout booksContainer;
    private EditText searchInput;
    private Spinner categorySpinner;
    private TextView resultCount;

    private boolean isUpdatingSpinner = false;

    private final int purple = Color.rgb(108, 66, 193);
    private final int background = Color.rgb(245, 243, 250);
    private final int darkText = Color.rgb(55, 45, 70);
    private final int mutedText = Color.rgb(125, 120, 135);
    private final int green = Color.rgb(35, 145, 95);
    private final int red = Color.rgb(190, 65, 65);

    private final List<Book> allBooks = new ArrayList<>();
    private final List<String> categories = new ArrayList<>();

    private String selectedCategory = "All Categories";

    private static class Book {

        String id;
        String title;
        String author;
        String category;
        String description;
        String status;
        String condition;
        String imageBase64;
        double price;

        Book(
                String id,
                String title,
                String author,
                String category,
                String description,
                String status,
                String condition,
                double price,
                String imageBase64
        ) {
            this.id = id;
            this.title = title;
            this.author = author;
            this.category = category;
            this.description = description;
            this.status = status;
            this.condition = condition;
            this.price = price;
            this.imageBase64 = imageBase64;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        buildScreen();
        loadBooks();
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
        title.setText("Books Library 📚");
        title.setTextSize(26);
        title.setTextColor(darkText);
        title.setTypeface(null, Typeface.BOLD);
        title.setPadding(0, dp(12), 0, dp(5));
        main.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Explore and borrow books from your college library.");
        subtitle.setTextSize(13);
        subtitle.setTextColor(mutedText);
        subtitle.setPadding(0, 0, 0, dp(18));
        main.addView(subtitle);

        searchInput = new EditText(this);
        searchInput.setSingleLine(true);
        searchInput.setTextSize(14);
        searchInput.setTextColor(darkText);
        searchInput.setHintTextColor(mutedText);
        searchInput.setHint("Search by book title or author");
        searchInput.setPadding(dp(14), dp(12), dp(14), dp(12));
        searchInput.setBackground(rounded(Color.WHITE, 13));

        LinearLayout.LayoutParams searchParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(50)
                );

        searchParams.setMargins(0, 0, 0, dp(12));
        main.addView(searchInput, searchParams);

        categorySpinner = new Spinner(this);
        categorySpinner.setPadding(dp(8), dp(5), dp(8), dp(5));
        categorySpinner.setBackground(rounded(Color.WHITE, 13));

        LinearLayout.LayoutParams spinnerParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(48)
                );

        spinnerParams.setMargins(0, 0, 0, dp(18));
        main.addView(categorySpinner, spinnerParams);

        LinearLayout headingRow = new LinearLayout(this);
        headingRow.setOrientation(LinearLayout.HORIZONTAL);
        headingRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView heading = new TextView(this);
        heading.setText("Available Books");
        heading.setTextSize(19);
        heading.setTextColor(darkText);
        heading.setTypeface(null, Typeface.BOLD);

        headingRow.addView(
                heading,
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                )
        );

        resultCount = new TextView(this);
        resultCount.setText("0 books");
        resultCount.setTextSize(12);
        resultCount.setTextColor(purple);

        headingRow.addView(resultCount);

        LinearLayout.LayoutParams headingParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        headingParams.setMargins(0, 0, 0, dp(12));
        main.addView(headingRow, headingParams);

        booksContainer = new LinearLayout(this);
        booksContainer.setOrientation(LinearLayout.VERTICAL);
        main.addView(booksContainer);

        searchInput.addTextChangedListener(new android.text.TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {
                filterBooks();
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });

        categorySpinner.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        if (isUpdatingSpinner) {
                            return;
                        }

                        if (position >= 0 && position < categories.size()) {
                            selectedCategory = categories.get(position);
                            filterBooks();
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                }
        );

        scrollView.addView(main);
        setContentView(scrollView);
    }

    // LOAD BOOKS FROM FIRESTORE
    private void loadBooks() {

        booksListener = db.collection("books")
                .orderBy("title")
                .addSnapshotListener((snapshot, error) -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    if (error != null) {
                        Toast.makeText(
                                this,
                                "Unable to load books: " + error.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                        return;
                    }

                    allBooks.clear();

                    TreeSet<String> uniqueCategories =
                            new TreeSet<>(String.CASE_INSENSITIVE_ORDER);

                    if (snapshot != null) {

                        for (QueryDocumentSnapshot document : snapshot) {

                            String title = document.getString("title");
                            String author = document.getString("author");
                            String category = document.getString("category");
                            String description = document.getString("description");
                            String status = document.getString("status");
                            String condition = document.getString("condition");
                            String imageBase64 = document.getString("imageBase64");

                            if (title == null || title.trim().isEmpty()) {
                                title = "Untitled Book";
                            }

                            if (author == null || author.trim().isEmpty()) {
                                author = "Unknown Author";
                            }

                            if (category == null || category.trim().isEmpty()) {
                                category = "Other";
                            }

                            if (description == null) {
                                description = "";
                            }

                            if (status == null || status.trim().isEmpty()) {
                                status = "available";
                            }

                            if (condition == null || condition.trim().isEmpty()) {
                                condition = "Not specified";
                            }

                            double price = getBookPrice(document.get("price"));

                            allBooks.add(new Book(
                                    document.getId(),
                                    title.trim(),
                                    author.trim(),
                                    category.trim(),
                                    description.trim(),
                                    status.trim(),
                                    condition.trim(),
                                    price,
                                    imageBase64
                            ));

                            uniqueCategories.add(category.trim());
                        }
                    }

                    updateCategorySpinner(uniqueCategories);
                    filterBooks();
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

    // UPDATE CATEGORY SPINNER
    private void updateCategorySpinner(TreeSet<String> uniqueCategories) {

        String previousSelection = selectedCategory;

        categories.clear();
        categories.add("All Categories");
        categories.addAll(uniqueCategories);

        if (!categories.contains(previousSelection)) {
            selectedCategory = "All Categories";
        }

        isUpdatingSpinner = true;

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        categorySpinner.setAdapter(adapter);

        int selectedPosition = categories.indexOf(selectedCategory);

        if (selectedPosition < 0) {
            selectedPosition = 0;
            selectedCategory = "All Categories";
        }

        categorySpinner.setSelection(selectedPosition, false);

        categorySpinner.post(() -> isUpdatingSpinner = false);
    }

    // SEARCH + CATEGORY FILTER
    private void filterBooks() {

        if (booksContainer == null) {
            return;
        }

        booksContainer.removeAllViews();

        String search = searchInput.getText()
                .toString()
                .trim()
                .toLowerCase(Locale.ROOT);

        int count = 0;

        for (Book book : allBooks) {

            boolean matchesSearch =
                    book.title.toLowerCase(Locale.ROOT).contains(search)
                            || book.author.toLowerCase(Locale.ROOT).contains(search);

            boolean matchesCategory =
                    selectedCategory.equals("All Categories")
                            || book.category.equalsIgnoreCase(selectedCategory);

            if (matchesSearch && matchesCategory) {
                addBookCard(book);
                count++;
            }
        }

        resultCount.setText(count + (count == 1 ? " book" : " books"));

        if (count == 0) {

            TextView empty = new TextView(this);

            if (allBooks.isEmpty()) {
                empty.setText("📚\n\nNo books are available right now.");
            } else {
                empty.setText("🔍\n\nNo books match your search or selected category.");
            }

            empty.setTextSize(14);
            empty.setTextColor(mutedText);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(15), dp(25), dp(15), dp(25));
            empty.setBackground(rounded(Color.WHITE, 14));

            booksContainer.addView(empty);
        }
    }

    // DECODE BASE64 IMAGE
    private Bitmap decodeBookImage(String imageBase64) {

        if (imageBase64 == null || imageBase64.trim().isEmpty()) {
            return null;
        }

        try {
            byte[] imageBytes = Base64.decode(
                    imageBase64,
                    Base64.DEFAULT
            );

            return BitmapFactory.decodeByteArray(
                    imageBytes,
                    0,
                    imageBytes.length
            );

        } catch (Exception e) {
            return null;
        }
    }

    // BOOK CARD
    private void addBookCard(Book book) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(17), dp(16), dp(17), dp(16));
        card.setBackground(rounded(Color.WHITE, 16));
        card.setElevation(dp(2));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 0, 0, dp(13));
        card.setLayoutParams(params);

        // BOOK IMAGE
        ImageView bookImage = new ImageView(this);
        bookImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        bookImage.setBackground(rounded(Color.rgb(241, 235, 252), 13));
        bookImage.setClipToOutline(true);

        LinearLayout.LayoutParams imageParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(185)
                );

        imageParams.setMargins(0, 0, 0, dp(13));
        card.addView(bookImage, imageParams);

        Bitmap bitmap = decodeBookImage(book.imageBase64);

        if (bitmap != null) {
            bookImage.setImageBitmap(bitmap);
        } else {
            bookImage.setImageResource(android.R.drawable.ic_menu_gallery);
            bookImage.setScaleType(ImageView.ScaleType.CENTER);
        }

        TextView title = new TextView(this);
        title.setText("📘  " + book.title);
        title.setTextSize(17);
        title.setTextColor(darkText);
        title.setTypeface(null, Typeface.BOLD);
        card.addView(title);

        TextView author = new TextView(this);
        author.setText("Author: " + book.author);
        author.setTextSize(13);
        author.setTextColor(mutedText);
        author.setPadding(0, dp(8), 0, dp(5));
        card.addView(author);

        TextView category = new TextView(this);
        category.setText("  " + book.category + "  ");
        category.setTextSize(12);
        category.setTextColor(purple);
        category.setTypeface(null, Typeface.BOLD);
        category.setPadding(dp(9), dp(5), dp(9), dp(5));
        category.setBackground(rounded(Color.rgb(241, 235, 252), 9));
        card.addView(category);

        // PRICE
        TextView price = new TextView(this);
        price.setText("Price: " + formatPrice(book.price));
        price.setTextSize(14);
        price.setTextColor(darkText);
        price.setTypeface(null, Typeface.BOLD);
        price.setPadding(0, dp(10), 0, dp(4));
        card.addView(price);

        // CONDITION
        TextView condition = new TextView(this);
        condition.setText("Condition: " + book.condition);
        condition.setTextSize(13);
        condition.setTextColor(mutedText);
        condition.setPadding(0, dp(3), 0, dp(5));
        card.addView(condition);

        if (!book.description.trim().isEmpty()) {

            TextView description = new TextView(this);
            description.setText(book.description);
            description.setTextSize(13);
            description.setTextColor(mutedText);
            description.setPadding(0, dp(8), 0, 0);

            card.addView(description);
        }

        // BOOK STATUS
        TextView status = new TextView(this);
        status.setTextSize(12);
        status.setTypeface(null, Typeface.BOLD);
        status.setPadding(0, dp(12), 0, dp(8));

        if (book.status.equalsIgnoreCase("borrowed")) {

            status.setText("● Currently Borrowed");
            status.setTextColor(red);

        } else {

            status.setText("● Available");
            status.setTextColor(green);
        }

        card.addView(status);

        // DETAILS AND RATINGS BUTTON
        Button detailsButton = new Button(this);
        detailsButton.setText("View Details & Ratings");
        detailsButton.setAllCaps(false);
        detailsButton.setTextSize(13);
        detailsButton.setTextColor(purple);
        detailsButton.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(241, 235, 252)
                )
        );

        LinearLayout.LayoutParams detailsParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(46)
                );

        detailsParams.setMargins(0, dp(10), 0, 0);
        card.addView(detailsButton, detailsParams);

        detailsButton.setOnClickListener(v -> openBookDetails(book));

        // BORROW BUTTON
        Button borrowButton = new Button(this);
        borrowButton.setAllCaps(false);
        borrowButton.setTextSize(13);

        if (book.status.equalsIgnoreCase("borrowed")) {

            borrowButton.setText("Currently Unavailable");
            borrowButton.setEnabled(false);
            borrowButton.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(Color.LTGRAY)
            );

        } else {

            borrowButton.setText("Borrow Book");
            borrowButton.setEnabled(true);
            borrowButton.setTextColor(Color.WHITE);
            borrowButton.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(purple)
            );

            borrowButton.setOnClickListener(v -> requestBorrow(book));
        }

        LinearLayout.LayoutParams buttonParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(48)
                );

        buttonParams.setMargins(0, dp(10), 0, 0);
        card.addView(borrowButton, buttonParams);

        card.setOnClickListener(v -> openBookDetails(book));

        booksContainer.addView(card);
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

      private void openBookDetails(Book book) {

        Intent intent = new Intent(
                BooksActivity.this,
                BookDetailsActivity.class
        );

        intent.putExtra("bookId", book.id);
        startActivity(intent);
    }

       private void requestBorrow(Book book) {

        FirebaseUser currentUser = auth.getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(
                    this,
                    "Please login first.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (!book.status.equalsIgnoreCase("available")) {
            Toast.makeText(
                    this,
                    "This book is not available.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        String uid = currentUser.getUid();

        db.collection("bookRequests")
                .whereEqualTo("studentId", uid)
                .whereEqualTo("bookId", book.id)
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    boolean alreadyRequested = false;

                    for (QueryDocumentSnapshot document : querySnapshot) {

                        String requestStatus = document.getString("status");

                        if (requestStatus != null &&
                                (requestStatus.equals("pending")
                                        || requestStatus.equals("issued")
                                        || requestStatus.equals("return_requested"))) {

                            alreadyRequested = true;
                            break;
                        }
                    }

                    if (alreadyRequested) {

                        Toast.makeText(
                                this,
                                "You already have an active request for this book.",
                                Toast.LENGTH_LONG
                        ).show();

                        return;
                    }

                    createBorrowRequest(book, uid);
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Unable to check requests: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

       private void createBorrowRequest(Book book, String uid) {

        db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(userDocument -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    String studentName = userDocument.getString("name");

                    if (studentName == null || studentName.trim().isEmpty()) {
                        studentName = "Student";
                    }

                    Map<String, Object> request = new HashMap<>();

                    request.put("bookId", book.id);
                    request.put("bookTitle", book.title);
                    request.put("studentId", uid);
                    request.put("studentName", studentName);
                    request.put("requestType", "borrow");
                    request.put("status", "pending");
                    request.put("requestedAt", FieldValue.serverTimestamp());

                    db.collection("bookRequests")
                            .add(request)
                            .addOnSuccessListener(documentReference -> {

                                Toast.makeText(
                                        this,
                                        "Borrow request submitted successfully!",
                                        Toast.LENGTH_LONG
                                ).show();

                            })
                            .addOnFailureListener(e -> {

                                Toast.makeText(
                                        this,
                                        "Request failed: " + e.getMessage(),
                                        Toast.LENGTH_LONG
                                ).show();
                            });
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Unable to load student profile: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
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

        if (booksListener != null) {
            booksListener.remove();
            booksListener = null;
        }
    }
}