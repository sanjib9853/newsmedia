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
import com.google.firebase.auth.FirebaseUser;

public class activity_sign_in extends AppCompatActivity {

    private EditText emailEt, passwordEt;
    private Button signInBtn;
    private TextView signUpLink;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_in);

        emailEt = findViewById(R.id.emailEt);
        passwordEt = findViewById(R.id.passwordEt);
        signInBtn = findViewById(R.id.signInBtn);
        signUpLink = findViewById(R.id.signUpLink);

        auth = FirebaseAuth.getInstance();

        // Redirect if already signed in
        FirebaseUser user = auth.getCurrentUser();
        if (user != null) {
            startActivity(new Intent(activity_sign_in.this, MainActivity.class));
            finish();
        }

        signInBtn.setOnClickListener(v -> {
            String email = emailEt.getText().toString().trim();
            String password = passwordEt.getText().toString().trim();

            if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
                Toast.makeText(activity_sign_in.this, "Enter email and password", Toast.LENGTH_SHORT).show();
                return;
            }

            auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(activity_sign_in.this, "Login successful", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(activity_sign_in.this, MainActivity.class));
                            finish();
                        } else {
                            Toast.makeText(activity_sign_in.this, "Login failed: " +
                                    task.getException().getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
        });

        signUpLink.setOnClickListener(v -> startActivity(new Intent(activity_sign_in.this, activity_sign_up.class)));
    }
}
