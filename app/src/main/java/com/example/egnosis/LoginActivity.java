package com.example.egnosis;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.text.style.ClickableSpan;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;


public class LoginActivity extends AppCompatActivity {
    private boolean isPasswordVisible= false;
    private FirebaseAuth mAuth;
    private EditText loginEmail, loginPassword;
    private TextView showPassword, forgotPasword;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        SharedPreferences sharedPreferences = getSharedPreferences("MyAppPrefs",MODE_PRIVATE);
        boolean isLoggedIn= sharedPreferences.getBoolean("isLoggedIn",false);
        if (isLoggedIn) {
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        }

        mAuth = FirebaseAuth.getInstance();
        loginEmail = findViewById(R.id.loginEmail);
        loginPassword = findViewById(R.id.registerPassword);
        showPassword = findViewById(R.id.show_password);
        forgotPasword = findViewById(R.id.forgot_password_prompt);

        //click listener for forgot password link
        forgotPasword.setOnClickListener(view -> {
            Intent intent= new Intent(LoginActivity.this, ForgotPasswordActivity.class);
            startActivity(intent);
        });

        TextView signupPrompt= findViewById(R.id.signup_prompt);

        //toggle password visibility "show"/"hide"
        showPassword.setOnClickListener(view -> {
            if (isPasswordVisible) {
                loginPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                showPassword.setText("Show");
                isPasswordVisible= false;
            } else {
                loginPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                showPassword.setText("Hide");
                isPasswordVisible= true;
            }
            loginPassword.setSelection(loginPassword.getText().length());
        });

        String fulltext = "Don't have an account yet? Signup here.";

        SpannableString spannableString= new SpannableString(fulltext);

        int start = fulltext.indexOf("here");
        int end = start + "here".length();

        ClickableSpan clickableSpan = new ClickableSpan() {
            @Override
            public void onClick(@NonNull View view) {
                Intent intent= new Intent(LoginActivity.this, SignupActivity.class);
                startActivity(intent);
            }
        };
        spannableString.setSpan(clickableSpan, start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        int color= ContextCompat.getColor(this, R.color.main_blue);
        spannableString.setSpan(new android.text.style.ForegroundColorSpan(color), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

        signupPrompt.setText(spannableString);
        signupPrompt.setMovementMethod(android.text.method.LinkMovementMethod.getInstance());

        //login click listener
        Button loginButton = findViewById(R.id.login_button);
        loginButton.setOnClickListener(view -> {
            String email = loginEmail.getText().toString().trim();
            String password = loginPassword.getText().toString().trim();

            //email and password validation
            if (email.isEmpty() && password.isEmpty()) {
                Toast.makeText(LoginActivity.this, "Please fill out all fields", Toast.LENGTH_SHORT).show();
                return;
            } else if (email.isEmpty()) {
                Toast.makeText(LoginActivity.this, "Please fill out email", Toast.LENGTH_SHORT).show();
                return;
            } else if (password.isEmpty()) {
                Toast.makeText(LoginActivity.this, "Please fill out password", Toast.LENGTH_SHORT).show();
                return;
            }

            //sign in
            mAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener(LoginActivity.this, task -> {
                if (task.isSuccessful()) {
                    //save login state once login
                    SharedPreferences.Editor editor= sharedPreferences.edit();
                    editor.putBoolean("isLoggedIn",true);
                    editor.apply();

                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    //login errors
                    try {
                        throw task.getException();
                    } catch (FirebaseAuthInvalidCredentialsException e) {
                        if (email.contains("@cca.edu.ph")) {
                            Toast.makeText(LoginActivity.this, "Incorrect password.", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(LoginActivity.this, "The email must be a valid CCA email.", Toast.LENGTH_SHORT).show();
                        }
                    } catch (FirebaseAuthInvalidUserException e) {
                        Toast.makeText(LoginActivity.this, "The email is not registered.", Toast.LENGTH_SHORT).show();
                    } catch (Exception e) {
                        Toast.makeText(LoginActivity.this, "Authentication failed.", Toast.LENGTH_SHORT).show();
                    }
                }
            });

        });
    }
}


/*
public class forgotPassword extends AppCompatActivity {
EditText forgotEmail;
Button sendResetLink;
FirebaseAuth mAuth;
@Override
protected void onCreate(Bundle savedInstanceState) {
super.onCreate(savedInstanceState);
setContentView(R.layout.activity_forgotpassword);
forgotEmail = findViewById(R.id.forgotEmail);
sendResetLink = findViewById(R.id.sendResetLink);
mAuth = FirebaseAuth.getInstance();
sendResetLink.setOnClickListener(view -> {
mAuth.sendPasswordResetEmail(forgotEmail.getText().toString()).addOnCompleteLis
tener(task -> {

Toast.makeText(forgotPassword.this,
task.isSuccessful()?"Password reset link has been

sent": "An error occured",

Toast.LENGTH_LONG).show();

});
});
}
}
 */