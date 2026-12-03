
package com.archi.studentology;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class BooksActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private ListenerRegistration booksListener;

    private LinearLayout booksContainer;
    private EditText searchInput;
    private Spinner categorySpinner;

    private final int purple = Color.rgb(108, 66, 193);
    private final int background = Color.rgb(245, 243, 250);
    private final int darkText = Color.rgb(55, 45, 70);
    private final int mutedText = Color.rgb(125, 120, 135);

    private final List<Book> allBooks = new ArrayList<>();
    private final List<String> categories = new ArrayList<>();

    private static class Book {
        String title;
        String author;
        String category;
        String description;

        Book(String title, String author, String category, String description) {
            this.title = title;
            this.author = author;
            this.category = category;
            this.description = description;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        db = FirebaseFirestore.getInstance();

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
        subtitle.setText("Explore books available in your college library.");
        subtitle.setTextSize(13);
        subtitle.setTextColor(mutedText);
        subtitle.setPadding(0, 0, 0, dp(18));
        main.addView(subtitle);

        searchInput = new EditText(this);
        searchInput.setSingleLine(true);
        searchInput.setTextSize(14);
        searchInput.setHint("Search by book title or author");
        searchInput.setPadding(dp(14), dp(12), dp(14), dp(12));
        searchInput.setBackground(rounded(Color.WHITE, 13));

        LinearLayout.LayoutParams searchParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(50));
        searchParams.setMargins(0, 0, 0, dp(12));
        main.addView(searchInput, searchParams);

        categorySpinner = new Spinner(this);
        categorySpinner.setPadding(dp(8), dp(5), dp(8), dp(5));
        categorySpinner.setBackground(rounded(Color.WHITE, 13));

        LinearLayout.LayoutParams spinnerParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(48));
        spinnerParams.setMargins(0, 0, 0, dp(18));
        main.addView(categorySpinner, spinnerParams);

        TextView resultHeading = new TextView(this);
        resultHeading.setText("Available Books");
        resultHeading.setTextSize(19);
        resultHeading.setTextColor(darkText);
        resultHeading.setTypeface(null, Typeface.BOLD);
        resultHeading.setPadding(0, 0, 0, dp(12));
        main.addView(resultHeading);

        booksContainer = new LinearLayout(this);
        booksContainer.setOrientation(LinearLayout.VERTICAL);
        main.addView(booksContainer);

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterBooks();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        categorySpinner.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            android.view.View view,
                            int position,
                            long id
                    ) {
                        filterBooks();
                    }

                    @Override
                    public void onNothingSelected(android.widget.AdapterView<?> parent) { }
                }
        );

        scrollView.addView(main);
        setContentView(scrollView);
    }

    private void loadBooks() {

        booksListener = db.collection("books")
                .orderBy("title")
                .addSnapshotListener((snapshot, error) -> {

                    if (error != null) {
                        Toast.makeText(this,
                                "Unable to load books: " + error.getMessage(),
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    allBooks.clear();
                    Set<String> uniqueCategories = new LinkedHashSet<>();
                    uniqueCategories.add("All Categories");

                    if (snapshot != null) {
                        for (QueryDocumentSnapshot document : snapshot) {

                            String title = document.getString("title");
                            String author = document.getString("author");
                            String category = document.getString("category");
                            String description = document.getString("description");

                            if (title == null) title = "Untitled Book";
                            if (author == null) author = "Unknown Author";
                            if (category == null) category = "Other";
                            if (description == null) description = "";

                            allBooks.add(new Book(
                                    title, author, category, description
                            ));

                            uniqueCategories.add(category);
                        }
                    }

                    updateCategorySpinner(new ArrayList<>(uniqueCategories));
                    filterBooks();
                });
    }

    private void updateCategorySpinner(List<String> newCategories) {

        String selected = "All Categories";

        if (categorySpinner.getSelectedItem() != null) {
            selected = categorySpinner.getSelectedItem().toString();
        }

        categories.clear();
        categories.addAll(newCategories);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        categorySpinner.setAdapter(adapter);

        int selectedPosition = categories.indexOf(selected);
        categorySpinner.setSelection(
                selectedPosition >= 0 ? selectedPosition : 0
        );
    }

    private void filterBooks() {

        if (booksContainer == null) return;

        booksContainer.removeAllViews();

        String search = searchInput.getText().toString()
                .trim().toLowerCase(Locale.ROOT);

        String selectedCategory = categorySpinner.getSelectedItem() == null
                ? "All Categories"
                : categorySpinner.getSelectedItem().toString();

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

        if (count == 0) {
            TextView empty = new TextView(this);
            empty.setText(allBooks.isEmpty()
                    ? "No books are available right now."
                    : "No books match your search.");
            empty.setTextSize(14);
            empty.setTextColor(mutedText);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(15), dp(25), dp(15), dp(25));
            empty.setBackground(rounded(Color.WHITE, 14));
            booksContainer.addView(empty);
        }
    }

    private void addBookCard(Book book) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(17), dp(16), dp(17), dp(16));
        card.setBackground(rounded(Color.WHITE, 16));
        card.setElevation(dp(2));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, dp(13));
        card.setLayoutParams(params);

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

        if (!book.description.trim().isEmpty()) {
            TextView description = new TextView(this);
            description.setText(book.description);
            description.setTextSize(13);
            description.setTextColor(mutedText);
            description.setPadding(0, dp(10), 0, 0);
            card.addView(description);
        }

        booksContainer.addView(card);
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

        if (booksListener != null) {
            booksListener.remove();
            booksListener = null;
        }
    }
}
