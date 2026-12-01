
package com.archi.studentology;

import android.net.Uri;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class MyProfileActivity extends AppCompatActivity {

    EditText etProfileName, etProfileEmail;
    ImageView ivProfilePic, btnChoosePhoto;
    Button btnSaveProfile;

    FirebaseAuth auth;
    FirebaseFirestore db;

    Uri selectedImageUri;
    String localPhotoPath = "";

    ActivityResultLauncher<String> imagePicker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_profile);

        etProfileName = findViewById(R.id.etProfileName);
        etProfileEmail = findViewById(R.id.etProfileEmail);
        ivProfilePic = findViewById(R.id.ivProfilePic);
        btnChoosePhoto = findViewById(R.id.btnChoosePhoto);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Gallery picker
        imagePicker = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedImageUri = uri;
                        ivProfilePic.setImageURI(uri);
                    }
                }
        );

        // Camera icon click
        btnChoosePhoto.setOnClickListener(v ->
                imagePicker.launch("image/*"));

        // Save changes
        btnSaveProfile.setOnClickListener(v -> saveProfile());

        loadProfile();
    }

    // Load current profile
    private void loadProfile() {

        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            Toast.makeText(this,
                    "Please login again",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        db.collection("users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(document -> {

                    if (document.exists()) {

                        String name = document.getString("name");
                        String email = document.getString("email");

                        etProfileName.setText(name != null ? name : "");

                        etProfileEmail.setText(
                                email != null ? email :
                                        (user.getEmail() != null
                                         ? user.getEmail() : "")
                        );

                    } else {
                        // Fallback to Firebase Auth data
                        etProfileName.setText(
                                user.getDisplayName() != null
                                        ? user.getDisplayName() : "");

                        etProfileEmail.setText(
                                user.getEmail() != null
                                        ? user.getEmail() : "");
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Profile load failed: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());

        // Load previously saved photo
        localPhotoPath = getSharedPreferences(
                "MyProfile", MODE_PRIVATE)
                .getString("photoPath", "");

        if (!localPhotoPath.isEmpty()) {

            File photoFile = new File(localPhotoPath);

            if (photoFile.exists()) {
                ivProfilePic.setImageURI(Uri.fromFile(photoFile));
            }
        }
    }

    // Save photo in internal storage
    private boolean savePhotoLocally() {

        if (selectedImageUri == null) {
            return true;
        }

        try (InputStream inputStream =
                     getContentResolver().openInputStream(selectedImageUri)) {

            if (inputStream == null) {
                return false;
            }

            File file = new File(getFilesDir(), "profile_photo.jpg");

            try (FileOutputStream outputStream =
                         new FileOutputStream(file)) {

                byte[] buffer = new byte[4096];
                int length;

                while ((length = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, length);
                }
            }

            localPhotoPath = file.getAbsolutePath();

            getSharedPreferences("MyProfile", MODE_PRIVATE)
                    .edit()
                    .putString("photoPath", localPhotoPath)
                    .apply();

            selectedImageUri = null;

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Validate and save profile
    private void saveProfile() {

        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            Toast.makeText(this,
                    "User not logged in",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String name = etProfileName.getText().toString().trim();
        String email = etProfileEmail.getText().toString().trim();

        if (name.isEmpty()) {
            etProfileName.setError("Enter your name");
            return;
        }

        if (email.isEmpty()) {
            etProfileEmail.setError("Enter your email");
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS
                .matcher(email).matches()) {
            etProfileEmail.setError("Enter a valid email");
            return;
        }

        btnSaveProfile.setEnabled(false);

        String oldEmail = user.getEmail();

        // Update email in Firebase Authentication
        if (oldEmail != null &&
                !oldEmail.equalsIgnoreCase(email)) {

            user.updateEmail(email)
                    .addOnSuccessListener(unused ->
                            updateFirestoreProfile(user, name, email))
                    .addOnFailureListener(e -> {
                        btnSaveProfile.setEnabled(true);

                        Toast.makeText(this,
                                "Email update failed: "
                                        + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    });

        } else {
            updateFirestoreProfile(user, name, email);
        }
    }

    // Update Firebase Auth and Firestore
    private void updateFirestoreProfile(FirebaseUser user,
                                        String name, String email) {

        UserProfileChangeRequest profileRequest =
                new UserProfileChangeRequest.Builder()
                        .setDisplayName(name)
                        .build();

        user.updateProfile(profileRequest)
                .addOnCompleteListener(task -> {

                    if (!task.isSuccessful()) {
                        btnSaveProfile.setEnabled(true);

                        Toast.makeText(this,
                                "Auth profile update failed",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    db.collection("users")
                            .document(user.getUid())
                            .update(
                                    "name", name,
                                    "email", email
                            )
                            .addOnSuccessListener(unused -> {

                                if (savePhotoLocally()) {

                                    btnSaveProfile.setEnabled(true);

                                    Toast.makeText(this,
                                            "Profile updated successfully!",
                                            Toast.LENGTH_SHORT).show();

                                } else {

                                    btnSaveProfile.setEnabled(true);

                                    Toast.makeText(this,
                                            "Profile saved, but photo failed",
                                            Toast.LENGTH_LONG).show();
                                }

                            })
                            .addOnFailureListener(e -> {

                                btnSaveProfile.setEnabled(true);

                                Toast.makeText(this,
                                        "Firestore update failed: "
                                                + e.getMessage(),
                                        Toast.LENGTH_LONG).show();
                            });
                });
    }
}
