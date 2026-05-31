package com.example.sleepanalysisapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class RegisterActivity extends AppCompatActivity {

    private EditText edtEmail;
    private EditText edtPassword;

    private Button btnRegister;

    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_register);

        auth = FirebaseAuth.getInstance();

        edtEmail =
                findViewById(R.id.edtEmail);

        edtPassword =
                findViewById(R.id.edtPassword);

        btnRegister =
                findViewById(R.id.btnRegister);

        btnRegister.setOnClickListener(v -> {

            String email =
                    edtEmail.getText()
                            .toString()
                            .trim();

            String password =
                    edtPassword.getText()
                            .toString()
                            .trim();

            // CHECK EMPTY

            if (email.isEmpty()
                    || password.isEmpty()) {

                Toast.makeText(
                        RegisterActivity.this,
                        "Nhập đầy đủ thông tin",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            // PASSWORD LENGTH

            if (password.length() < 6) {

                Toast.makeText(
                        RegisterActivity.this,
                        "Mật khẩu tối thiểu 6 ký tự",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            // REGISTER FIREBASE

            auth.createUserWithEmailAndPassword(
                    email,
                    password
            ).addOnCompleteListener(task -> {

                if (task.isSuccessful()) {

                    Toast.makeText(
                            RegisterActivity.this,
                            "Đăng ký thành công",
                            Toast.LENGTH_SHORT
                    ).show();

                    startActivity(
                            new Intent(
                                    RegisterActivity.this,
                                    LoginActivity.class
                            )
                    );

                    finish();
                }

                else {

                    String error =
                            task.getException() != null
                                    ? task.getException().getMessage()
                                    : "Register Failed";

                    Toast.makeText(
                            RegisterActivity.this,
                            error,
                            Toast.LENGTH_LONG
                    ).show();
                }
            });
        });
    }
}