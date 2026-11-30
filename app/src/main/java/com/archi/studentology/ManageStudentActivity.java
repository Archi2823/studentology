
package com.archi.studentology;

import android.os.Bundle;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Locale;

public class ManageStudentActivity extends AppCompatActivity {

    private EditText etSearchStudent;
    private TextView tvStudentCount;
    private ProgressBar progressStudents;
    private LinearLayout studentListContainer;

    private FirebaseFirestore db;

    private ArrayList<Student> studentsList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_students);

        etSearchStudent = findViewById(R.id.etSearchStudent);
        tvStudentCount = findViewById(R.id.tvStudentCount);
        progressStudents = findViewById(R.id.progressStudents);
        studentListContainer = findViewById(R.id.studentListContainer);

        db = FirebaseFirestore.getInstance();

        loadStudents();

        etSearchStudent.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
                filterStudents(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void loadStudents() {
        progressStudents.setVisibility(View.VISIBLE);

        db.collection("users")
                .whereEqualTo("role", "student")
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    studentsList.clear();

                    for (var document : querySnapshot.getDocuments()) {

                        String name = document.getString("name");
                        String email = document.getString("email");
                        String uid = document.getString("uid");

                        if (name == null) name = "Unknown Student";
                        if (email == null) email = "No email";
                        if (uid == null) uid = document.getId();

                        studentsList.add(new Student(name, email, uid));
                    }

                    progressStudents.setVisibility(View.GONE);

                    filterStudents(etSearchStudent.getText().toString());
                })
                .addOnFailureListener(e -> {
                    progressStudents.setVisibility(View.GONE);

                    Toast.makeText(this,
                            "Failed to load students: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void filterStudents(String query) {

        studentListContainer.removeAllViews();

        String search = query.toLowerCase(Locale.ROOT).trim();

        ArrayList<Student> filteredList = new ArrayList<>();

        for (Student student : studentsList) {

            if (student.name.toLowerCase(Locale.ROOT).contains(search)
                    || student.email.toLowerCase(Locale.ROOT).contains(search)) {

                filteredList.add(student);
            }
        }

        tvStudentCount.setText("Total Students: " + filteredList.size());

        if (filteredList.isEmpty()) {
            TextView emptyView = new TextView(this);
            emptyView.setText(search.isEmpty()
                    ? "No students registered yet."
                    : "No students found.");
            emptyView.setTextColor(Color.GRAY);
            emptyView.setTextSize(16);
            emptyView.setPadding(12, 24, 12, 24);

            studentListContainer.addView(emptyView);
            return;
        }

        for (Student student : filteredList) {
            addStudentCard(student);
        }
    }

    private void addStudentCard(Student student) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(18, 18, 18, 18);

        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.WHITE);
        background.setCornerRadius(24);
        background.setStroke(2, Color.rgb(230, 225, 240));

        card.setBackground(background);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);

        cardParams.setMargins(0, 0, 0, 14);
        card.setLayoutParams(cardParams);

        TextView nameView = new TextView(this);
        nameView.setText(student.name);
        nameView.setTextSize(18);
        nameView.setTextColor(Color.rgb(69, 39, 138));
        nameView.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView emailView = new TextView(this);
        emailView.setText(student.email);
        emailView.setTextSize(14);
        emailView.setTextColor(Color.DKGRAY);
        emailView.setPadding(0, 8, 0, 0);

        TextView roleView = new TextView(this);
        roleView.setText("Student");
        roleView.setTextSize(12);
        roleView.setTextColor(Color.rgb(108, 66, 193));
        roleView.setPadding(0, 10, 0, 0);

        card.addView(nameView);
        card.addView(emailView);
        card.addView(roleView);

        studentListContainer.addView(card);
    }

    // Student data model
    private static class Student {

        String name;
        String email;
        String uid;

        Student(String name, String email, String uid) {
            this.name = name;
            this.email = email;
            this.uid = uid;
        }
    }
}
