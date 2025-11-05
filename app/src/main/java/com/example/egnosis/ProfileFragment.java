package com.example.egnosis;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ProfileFragment extends Fragment {
    private TextView firstnameView, firstname, lastname, emailView, password, pen1, pen2, pen3, logout, saveChanges;
    EditText editFirstname, editLastname, editPassword;
    private FirebaseAuth mAuth;


    public ProfileFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        // Initialize views using the inflated view
        firstnameView = view.findViewById(R.id.profile_firstname_view);
        firstname = view.findViewById(R.id.profile_firstname_portion);
        emailView = view.findViewById(R.id.profile_email);
        lastname = view.findViewById(R.id.profile_lastname_portion);
        password = view.findViewById(R.id.profile_password_portion);

        pen1 = view.findViewById(R.id.pen1);
        pen2 = view.findViewById(R.id.pen2);
        pen3 = view.findViewById(R.id.pen3);

        editFirstname = view.findViewById(R.id.profile_firstname_edit);
        editLastname = view.findViewById(R.id.profile_lastname_edit);
        editPassword = view.findViewById(R.id.profile_password_edit);
        logout = view.findViewById(R.id.logout);

        //logout click listener
        logout.setOnClickListener(view1 -> {
            // initialized SharedPreferences
            SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            // set isLoggedIn to false
            editor.putBoolean("isLoggedIn", false);
            editor.apply();
            // navigate back to LoginActivity
            Intent intent = new Intent(requireContext(), LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            requireActivity().finish();
        });

        pen1.setOnClickListener(view1 -> {
            editFirstname.setVisibility(View.VISIBLE);
            pen1.setVisibility(View.INVISIBLE);
        });
        pen2.setOnClickListener(view1 -> {
            editLastname.setVisibility(View.VISIBLE);
            pen2.setVisibility(View.INVISIBLE);
        });
        pen3.setOnClickListener(view1 -> {
            editPassword.setVisibility(View.VISIBLE);
            pen3.setVisibility(View.INVISIBLE);
        });

        getUser();

        saveChanges = view.findViewById(R.id.save_changes);

        saveChanges.setOnClickListener(view1 -> {
            String newFirstname = editFirstname.getText().toString().trim();
            String newLastname = editLastname.getText().toString().trim();
            String newPassword = editPassword.getText().toString().trim();

            updateProfile(FirebaseAuth.getInstance().getCurrentUser().getUid(), newFirstname, newLastname, newPassword);
            getUser();
        });

        // Return the inflated view
        return view;
    }

    private void updateProfile(String userId, String new_Fname, String new_Lname, String newPassword) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        Map<String, Object> updates = new HashMap<>();

        if (!new_Fname.isEmpty() && !new_Fname.equals(firstname.getText().toString())) {
            updates.put("firstName", new_Fname);
        }
        if (!new_Lname.isEmpty() && !new_Lname.equals(firstname.getText().toString())) {
            updates.put("lastName", new_Lname);
        }

        if (!updates.isEmpty()) {
            db.collection("users").document(userId)
                    .update(updates)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(getContext(), "Profile updated successfully!", Toast.LENGTH_SHORT).show();

                        if (updates.containsKey("first_name")) {
                            firstname.setText(new_Fname);
                        }
                        if (updates.containsKey("last_name")) {
                            lastname.setText(new_Lname);
                        }
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(getContext(), "Failed to update profile.", Toast.LENGTH_SHORT).show();
                    });
        }
        if (!newPassword.isEmpty() && !newPassword.equals(password.getText().toString())) {
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

            if (user != null) {
                EditText currentPasswordField = new EditText(getContext());
                currentPasswordField.setHint("Enter your current password");
                currentPasswordField.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

                new AlertDialog.Builder(getContext())
                        .setTitle("Current Password")
                        .setView(currentPasswordField)
                        .setPositiveButton("OK", (dialog, which) -> {
                            String currentPassword = currentPasswordField.getText().toString();

                            AuthCredential credential = EmailAuthProvider.getCredential(user.getEmail(), currentPassword);

                            user.reauthenticate(credential)
                                    .addOnCompleteListener(task -> {
                                        if (task.isSuccessful()) {
                                            // proceed with updating the password
                                            user.updatePassword(newPassword)
                                                    .addOnSuccessListener(aVoid -> {
                                                        Toast.makeText(getContext(), "Password updated successfully!", Toast.LENGTH_SHORT).show();
                                                        password.setText(newPassword);
                                                    })
                                                    .addOnFailureListener(e -> {
                                                        Toast.makeText(getContext(), "Failed to update password: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                                    });
                                        } else {
                                            Toast.makeText(getContext(), "Reauthentication failed. Please log in again.", Toast.LENGTH_SHORT).show();
                                        }
                                    });
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        }

        if (new_Fname.isEmpty() && new_Lname.isEmpty() && newPassword.isEmpty()) {
            Toast.makeText(getContext(), "Nothing to change.", Toast.LENGTH_SHORT).show();
        }

        editFirstname.setVisibility(View.GONE);
        editLastname.setVisibility(View.GONE);
        editPassword.setVisibility(View.GONE);
        pen1.setVisibility(View.VISIBLE);
        pen2.setVisibility(View.VISIBLE);
        pen3.setVisibility(View.VISIBLE);
    }

    private void getUser() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        db.collection("users").document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String fetchedFirstName = documentSnapshot.getString("firstName");
                        String fetchedLastName = documentSnapshot.getString("lastName");
                        String fetchedEmail = documentSnapshot.getString("email");

                        firstname.setText(fetchedFirstName != null ? fetchedFirstName : "N/A");
                        lastname.setText(fetchedLastName != null ? fetchedLastName : "N/A");
                        emailView.setText(fetchedEmail != null ? fetchedEmail : "N/A");
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Failed to load user profile.", Toast.LENGTH_SHORT).show();
                });
    }
}