
package com.archi.studentology;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.FieldValue;

import java.util.HashMap;
import java.util.Map;

public class ManageBooksActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private LinearLayout booksContainer;
    private ListenerRegistration booksListener;

    private final int purple = Color.rgb(108, 66, 193);
    private final int background = Color.rgb(245, 243, 250);
    private final int darkText = Color.rgb(55, 45, 70);
    private final int mutedText = Color.rgb(125, 120, 135);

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
        main.setPadding(dp(20), dp(30), dp(20), dp(25));

        // APP NAME
        TextView heading = new TextView(this);
        heading.setText("STUDENTOLOGY");
        heading.setTextSize(13);
        heading.setTextColor(purple);
        heading.setLetterSpacing(0.12f);
        heading.setTypeface(null, Typeface.BOLD);
        main.addView(heading);

        // TITLE
        TextView title = new TextView(this);
        title.setText("Manage Books");
        title.setTextSize(26);
        title.setTextColor(darkText);
        title.setTypeface(null, Typeface.BOLD);
        title.setPadding(0, dp(12), 0, dp(5));
        main.addView(title);

        // SUBTITLE
        TextView subtitle = new TextView(this);
        subtitle.setText("Add and manage books in your college library.");
        subtitle.setTextSize(13);
        subtitle.setTextColor(mutedText);
        subtitle.setPadding(0, 0, 0, dp(20));
        main.addView(subtitle);

        // ADD BOOK BUTTON
        TextView addButton = new TextView(this);
        addButton.setText("+  Add New Book");
        addButton.setTextSize(15);
        addButton.setTextColor(Color.WHITE);
        addButton.setTypeface(null, Typeface.BOLD);
        addButton.setGravity(Gravity.CENTER);
        addButton.setPadding(dp(15), dp(15), dp(15), dp(15));
        addButton.setBackground(rounded(purple, 14));

        LinearLayout.LayoutParams addParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(52)
                );

        addParams.setMargins(0, 0, 0, dp(22));
        main.addView(addButton, addParams);

        addButton.setOnClickListener(v -> showBookDialog(null, null));

        // BOOK LIST TITLE
        TextView listTitle = new TextView(this);
        listTitle.setText("All Books");
        listTitle.setTextSize(19);
        listTitle.setTextColor(darkText);
        listTitle.setTypeface(null, Typeface.BOLD);
        listTitle.setPadding(0, 0, 0, dp(12));
        main.addView(listTitle);

        booksContainer = new LinearLayout(this);
        booksContainer.setOrientation(LinearLayout.VERTICAL);
        main.addView(booksContainer);

        scrollView.addView(main);
        setContentView(scrollView);
    }

    // LOAD BOOKS
    private void loadBooks() {

        booksListener = db.collection("books")
                .orderBy("title")
                .addSnapshotListener((snapshot, error) -> {

                    if (error != null) {
                        Toast.makeText(
                                this,
                                "Unable to load books: " + error.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                        return;
                    }

                    if (snapshot == null) return;

                    booksContainer.removeAllViews();

                    if (snapshot.isEmpty()) {

                        TextView empty = new TextView(this);
                        empty.setText("No books added yet.");
                        empty.setTextColor(mutedText);
                        empty.setTextSize(14);
                        empty.setPadding(
                                dp(15), dp(20), dp(15), dp(20)
                        );
                        empty.setBackground(rounded(Color.WHITE, 14));

                        booksContainer.addView(empty);
                        return;
                    }

                    for (QueryDocumentSnapshot document : snapshot) {

                        String id = document.getId();

                        String title = document.getString("title");
                        String author = document.getString("author");
                        String category = document.getString("category");
                        String description = document.getString("description");
                        String status = document.getString("status");

                        // INITIALIZE STATUS FOR OLD BOOKS
                        if (status == null || status.trim().isEmpty()) {

                            status = "available";

                            db.collection("books")
                                    .document(id)
                                    .update("status", "available")
                                    .addOnFailureListener(e ->
                                            Toast.makeText(
                                                    ManageBooksActivity.this,
                                                    "Unable to initialize book status: "
                                                            + e.getMessage(),
                                                    Toast.LENGTH_LONG
                                            ).show()
                                    );
                        }

                        addBookCard(
                                id,
                                title == null ? "Untitled Book" : title,
                                author == null ? "" : author,
                                category == null ? "" : category,
                                description == null ? "" : description,
                                status
                        );
                    }
                });
    }

    // BOOK CARD
    private void addBookCard(
            String id,
            String title,
            String author,
            String category,
            String description,
            String status
    ) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(15), dp(16), dp(15));
        card.setBackground(rounded(Color.WHITE, 16));
        card.setElevation(dp(2));

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, dp(13));
        card.setLayoutParams(cardParams);

        // BOOK TITLE
        TextView bookTitle = new TextView(this);
        bookTitle.setText("📘  " + title);
        bookTitle.setTextSize(17);
        bookTitle.setTextColor(darkText);
        bookTitle.setTypeface(null, Typeface.BOLD);
        card.addView(bookTitle);

        // AUTHOR
        TextView authorText = new TextView(this);
        authorText.setText("Author: " + author);
        authorText.setTextSize(13);
        authorText.setTextColor(mutedText);
        authorText.setPadding(0, dp(7), 0, dp(4));
        card.addView(authorText);

        // CATEGORY
        TextView categoryText = new TextView(this);
        categoryText.setText("Category: " + category);
        categoryText.setTextSize(12);
        categoryText.setTextColor(purple);
        categoryText.setTypeface(null, Typeface.BOLD);
        card.addView(categoryText);

        // BOOK STATUS
        TextView statusText = new TextView(this);

        boolean isAvailable = "available".equalsIgnoreCase(status);

        statusText.setText(
                "Status: " + (isAvailable ? "Available" : "Borrowed")
        );

        statusText.setTextSize(12);
        statusText.setTextColor(
                isAvailable
                        ? Color.rgb(35, 145, 85)
                        : Color.rgb(210, 65, 75)
        );
        statusText.setTypeface(null, Typeface.BOLD);
        statusText.setPadding(0, dp(8), 0, dp(4));
        card.addView(statusText);

        // DESCRIPTION
        if (!description.trim().isEmpty()) {

            TextView descriptionText = new TextView(this);
            descriptionText.setText(description);
            descriptionText.setTextSize(13);
            descriptionText.setTextColor(mutedText);
            descriptionText.setPadding(0, dp(7), 0, dp(5));

            card.addView(descriptionText);
        }

        // ACTIONS
        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END);
        actions.setPadding(0, dp(12), 0, 0);

        TextView edit = createActionText("Edit", purple);
        TextView delete = createActionText(
                "Delete",
                Color.rgb(210, 65, 75)
        );

        actions.addView(edit);
        actions.addView(delete);
        card.addView(actions);

        edit.setOnClickListener(v -> showBookDialog(
                id,
                new String[]{
                        title,
                        author,
                        category,
                        description
                }
        ));

        delete.setOnClickListener(v -> confirmDelete(id, title));

        booksContainer.addView(card);
    }

    // ACTION TEXT
    private TextView createActionText(String text, int color) {

        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(13);
        view.setTextColor(color);
        view.setTypeface(null, Typeface.BOLD);
        view.setPadding(dp(14), dp(7), dp(8), dp(7));
        view.setClickable(true);
        view.setFocusable(true);

        return view;
    }

    // ADD / EDIT BOOK DIALOG
    private void showBookDialog(String bookId, String[] existingData) {

        boolean isEdit = bookId != null;

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(10), dp(20), dp(5));

        EditText titleInput = createInput("Book title");
        EditText authorInput = createInput("Author name");
        EditText categoryInput = createInput("Category (e.g. Programming)");
        EditText descriptionInput =
                createInput("Book description (optional)");

        descriptionInput.setMinLines(3);
        descriptionInput.setGravity(Gravity.TOP);

        form.addView(titleInput);
        form.addView(authorInput);
        form.addView(categoryInput);
        form.addView(descriptionInput);

        if (isEdit && existingData != null) {

            titleInput.setText(existingData[0]);
            authorInput.setText(existingData[1]);
            categoryInput.setText(existingData[2]);
            descriptionInput.setText(existingData[3]);
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(isEdit ? "Edit Book" : "Add New Book")
                .setView(form)
                .setNegativeButton("Cancel", null)
                .setPositiveButton(isEdit ? "Update" : "Save", null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(
                AlertDialog.BUTTON_POSITIVE
        ).setOnClickListener(v -> {

            String title = titleInput.getText().toString().trim();
            String author = authorInput.getText().toString().trim();
            String category = categoryInput.getText().toString().trim();
            String description =
                    descriptionInput.getText().toString().trim();

            if (title.isEmpty() || author.isEmpty() || category.isEmpty()) {

                Toast.makeText(
                        this,
                        "Please enter book title, author and category.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            Map<String, Object> book = new HashMap<>();

            book.put("title", title);
            book.put("author", author);
            book.put("category", category);
            book.put("description", description);
            book.put("updatedAt", FieldValue.serverTimestamp());

            if (isEdit) {

                // STATUS IS NOT CHANGED WHILE EDITING
                db.collection("books")
                        .document(bookId)
                        .update(book)
                        .addOnSuccessListener(unused -> {

                            Toast.makeText(
                                    this,
                                    "Book updated successfully.",
                                    Toast.LENGTH_SHORT
                            ).show();

                            dialog.dismiss();
                        })
                        .addOnFailureListener(e -> Toast.makeText(
                                this,
                                "Update failed: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show());

            } else {

                // NEW BOOK DEFAULT STATUS
                book.put("status", "available");

                book.put("createdAt",
                        FieldValue.serverTimestamp());

                db.collection("books")
                        .add(book)
                        .addOnSuccessListener(reference -> {

                            Toast.makeText(
                                    this,
                                    "Book added successfully. Status: Available",
                                    Toast.LENGTH_SHORT
                            ).show();

                            dialog.dismiss();
                        })
                        .addOnFailureListener(e -> Toast.makeText(
                                this,
                                "Save failed: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show());
            }
        }));

        dialog.show();
    }

    // INPUT FIELD
    private EditText createInput(String hint) {

        EditText input = new EditText(this);
        input.setHint(hint);
        input.setTextSize(14);
        input.setSingleLine(!hint.contains("optional"));
        input.setPadding(dp(12), dp(10), dp(12), dp(10));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, dp(5), 0, dp(5));
        input.setLayoutParams(params);

        return input;
    }

    // DELETE CONFIRMATION
    private void confirmDelete(String id, String title) {

        new AlertDialog.Builder(this)
                .setTitle("Delete Book")
                .setMessage(
                        "Are you sure you want to delete \"" + title + "\"?"
                )
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) ->

                        db.collection("books")
                                .document(id)
                                .delete()
                                .addOnSuccessListener(unused ->
                                        Toast.makeText(
                                                this,
                                                "Book deleted successfully.",
                                                Toast.LENGTH_SHORT
                                        ).show()
                                )
                                .addOnFailureListener(e ->
                                        Toast.makeText(
                                                this,
                                                "Delete failed: " + e.getMessage(),
                                                Toast.LENGTH_LONG
                                        ).show()
                                )
                )
                .show();
    }

    // ROUNDED BACKGROUND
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

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (booksListener != null) {
            booksListener.remove();
            booksListener = null;
        }
    }
}
