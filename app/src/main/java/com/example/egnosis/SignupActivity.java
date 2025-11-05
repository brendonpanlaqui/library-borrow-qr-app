package com.example.egnosis;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ClickableSpan;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class SignupActivity extends AppCompatActivity {
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private EditText registerEmail, registerLname, registerFname, registerPassword;
    private Button signupButton;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        registerEmail = findViewById(R.id.registerEmail);
        registerLname = findViewById(R.id.registerLname);
        registerFname = findViewById(R.id.registerFname);
        registerPassword = findViewById(R.id.registerPassword);
        signupButton = findViewById(R.id.signup_button);
        TextView loginPrompt= findViewById(R.id.login_prompt);

        String fulltext= "Already have an account yet? Log in here.";
        SpannableString spannableString= new SpannableString(fulltext);
        int start = fulltext.indexOf("here");
        int end = start + "here".length();
        ClickableSpan clickableSpan= new ClickableSpan() {
            @Override
            public void onClick(@NonNull View view) {
                Intent intent= new Intent(SignupActivity.this, LoginActivity.class);
                startActivity(intent);
            }
        };
        spannableString.setSpan(clickableSpan, start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        spannableString.setSpan(new android.text.style.ForegroundColorSpan(Color.BLUE), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        loginPrompt.setText(spannableString);
        loginPrompt.setMovementMethod(android.text.method.LinkMovementMethod.getInstance());

        //sign up click listener
        signupButton.setOnClickListener(view -> {
            //get user input
            String email = registerEmail.getText().toString().trim();
            String lname = registerLname.getText().toString().trim();
            String fname = registerFname.getText().toString().trim();
            String password = registerPassword.getText().toString().trim();

            //validate user input
            if (email.isEmpty() || lname.isEmpty() || fname.isEmpty() || password.isEmpty()) {
                Toast.makeText(SignupActivity.this, "Please fill out all fields", Toast.LENGTH_SHORT).show();
                return;
            }


            mAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(SignupActivity.this, task -> {
                if (password.length() < 8) {
                    Toast.makeText(SignupActivity.this, "Password must be at least 8 characters", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!email.contains("@cca.edu.ph")) {
                    Toast.makeText(SignupActivity.this, "Email must be a valid CCA email.", Toast.LENGTH_SHORT).show();
                    return;

                }
                if (task.isSuccessful()) {
                    FirebaseUser user = mAuth.getCurrentUser();
                    if (user != null) {
                        User newUser = new User(fname, lname, email);

                        db.collection("users")
                                .document(user.getUid())
                                .set(newUser)
                                .addOnCompleteListener(aVoid -> {
                                    Toast.makeText(SignupActivity.this, "Registration successful!", Toast.LENGTH_SHORT).show();
                                    Intent intent = new Intent(SignupActivity.this, LoginActivity.class);
                                    startActivity(intent);
                                    finish();
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(SignupActivity.this, "Failed to save data. Please try again.", Toast.LENGTH_SHORT).show();
                                });
                    }
                } else {
                    try {
                        throw task.getException();
                    } catch (FirebaseAuthUserCollisionException e) {
                        Toast.makeText(SignupActivity.this, "Email already taken.", Toast.LENGTH_SHORT).show();
                    } catch (Exception e) {
                        Toast.makeText(SignupActivity.this, "Registration failed. Please try again.", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        });
    }
    public static class User {
        private String firstName;
        private String lastName;
        private String email;

        public User() {}

        public User(String firstName, String lastName, String email) {
            this.firstName = firstName;
            this.lastName = lastName;
            this.email = email;
        }

        public String getFirstName() {
            return firstName;
        }

        public String getLastName() {
            return lastName;
        }

        public String getEmail() {
            return email;
        }
    }
}