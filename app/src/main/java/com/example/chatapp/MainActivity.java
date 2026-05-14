package com.example.chatapp;

// Import required Android classes
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// Import Material UI input field
import com.google.android.material.textfield.TextInputEditText;

// Firebase Authentication import
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {

    // UI Components
    TextInputEditText emailEditText, passwordEditText;
    Button loginButton;
    TextView registerText;

    // Firebase Authentication object
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Connect this activity with XML layout
        setContentView(R.layout.activity_main);

        // Initialize Firebase Authentication
        auth = FirebaseAuth.getInstance();
        // Check if user already logged in
        if (auth.getCurrentUser() != null) {

            // Open Home Screen directly
            startActivity(new Intent(MainActivity.this,
                    HomeActivity.class));

            finish();
        }

        // Connect Java variables with XML IDs
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        loginButton = findViewById(R.id.loginButton);
        registerText = findViewById(R.id.registerText);

        // Login Button Click
        loginButton.setOnClickListener(v -> {

            // Get user input
            String email = emailEditText.getText().toString().trim();
            String password = passwordEditText.getText().toString().trim();

            // Check if fields are empty
            if (email.isEmpty() || password.isEmpty()) {

                Toast.makeText(MainActivity.this,
                        "Please fill all fields",
                        Toast.LENGTH_SHORT).show();

                return;
            }

            // Firebase Login Authentication
            auth.signInWithEmailAndPassword(email, password)

                    // If login successful
                    .addOnSuccessListener(authResult -> {

                        Toast.makeText(MainActivity.this,
                                "Login Successful",
                                Toast.LENGTH_SHORT).show();

                        // Open Home Screen
                        startActivity(new Intent(MainActivity.this,
                                HomeActivity.class));

                        // Close login screen
                        finish();
                    })

                    // If login fails
                    .addOnFailureListener(e -> {

                        Toast.makeText(MainActivity.this,
                                e.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    });

        });

        // Open Register Screen
        registerText.setOnClickListener(v -> {

            startActivity(new Intent(MainActivity.this,
                    RegisterActivity.class));

        });
    }
}