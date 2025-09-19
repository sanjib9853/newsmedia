package com.example.mynews;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;


public class activity_sign_up extends AppCompatActivity {

    private EditText emailEt, passwordEt;
    private Button signUpBtn;
    private TextView signInLink;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        emailEt = findViewById(R.id.emailEt);
        passwordEt = findViewById(R.id.passwordEt);
        signUpBtn = findViewById(R.id.signUpBtn);
        signInLink = findViewById(R.id.signInLink);

        auth = FirebaseAuth.getInstance();

        // Sign Up button click
        signUpBtn.setOnClickListener(v -> {
            String email = emailEt.getText().toString().trim();
            String password = passwordEt.getText().toString().trim();

            if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
                Toast.makeText(activity_sign_up.this, "Enter email and password", Toast.LENGTH_SHORT).show();
                return;
            }

            auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(activity_sign_up.this, "Sign up successful", Toast.LENGTH_SHORT).show();
                            // Go to MainActivity after signup
                            startActivity(new Intent(activity_sign_up.this, MainActivity.class));
                            finish();
                        } else {
                            Toast.makeText(activity_sign_up.this, "Sign up failed: " +
                                    task.getException().getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
        });

        // Link to Sign In page
        signInLink.setOnClickListener(v -> startActivity(new Intent(activity_sign_up.this, activity_sign_in.class)));
    }
}
