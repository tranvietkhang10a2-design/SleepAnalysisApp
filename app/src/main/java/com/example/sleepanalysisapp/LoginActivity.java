package com.example.sleepanalysisapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;

import com.google.android.gms.common.api.ApiException;

import com.google.android.gms.tasks.Task;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.GoogleAuthProvider;

public class LoginActivity extends AppCompatActivity {

    // VIEW

    private EditText edtEmail;
    private EditText edtPassword;

    private Button btnLogin;
    private Button btnGoogle;

    private TextView txtRegister;

    // FIREBASE

    private FirebaseAuth auth;

    // GOOGLE

    private GoogleSignInClient googleSignInClient;

    // ================= ON CREATE =================

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_login);

        // FIREBASE

        FirebaseApp.initializeApp(this);

        auth = FirebaseAuth.getInstance();

        // AUTO LOGIN

        if (auth.getCurrentUser() != null) {

            openMain();

            return;
        }

        // FIND VIEW

        edtEmail =
                findViewById(R.id.edtEmail);

        edtPassword =
                findViewById(R.id.edtPassword);

        btnLogin =
                findViewById(R.id.btnLogin);

        btnGoogle =
                findViewById(R.id.btnGoogle);

        txtRegister =
                findViewById(R.id.txtRegister);

        // ================= GOOGLE SIGN IN =================

        GoogleSignInOptions gso =
                new GoogleSignInOptions.Builder(
                        GoogleSignInOptions.DEFAULT_SIGN_IN
                )
                        .requestIdToken(
                                getString(
                                        R.string.default_web_client_id
                                )
                        )
                        .requestEmail()
                        .build();

        googleSignInClient =
                GoogleSignIn.getClient(this, gso);

        // ================= LOGIN EMAIL =================

        btnLogin.setOnClickListener(v -> {

            String email =
                    edtEmail.getText()
                            .toString()
                            .trim();

            String password =
                    edtPassword.getText()
                            .toString()
                            .trim();

            // VALIDATE

            if (email.isEmpty()) {

                edtEmail.setError(
                        "Nhập email"
                );

                return;
            }

            if (password.isEmpty()) {

                edtPassword.setError(
                        "Nhập password"
                );

                return;
            }

            // LOGIN

            auth.signInWithEmailAndPassword(
                    email,
                    password
            ).addOnCompleteListener(task -> {

                if (task.isSuccessful()) {

                    Toast.makeText(
                            LoginActivity.this,
                            "Đăng nhập thành công",
                            Toast.LENGTH_SHORT
                    ).show();

                    openMain();

                }

                else {

                    Toast.makeText(
                            LoginActivity.this,
                            "Sai email hoặc password",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            });
        });

        // ================= GOOGLE LOGIN =================

        btnGoogle.setOnClickListener(v -> {

            // logout account cũ để hiện chọn account

            googleSignInClient.signOut()
                    .addOnCompleteListener(task -> {

                        Intent signInIntent =
                                googleSignInClient
                                        .getSignInIntent();

                        launcher.launch(signInIntent);
                    });
        });

        // ================= REGISTER =================

        txtRegister.setOnClickListener(v -> {

            Intent intent =
                    new Intent(
                            LoginActivity.this,
                            RegisterActivity.class
                    );

            startActivity(intent);
        });
    }
    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            Intent data
    ) {

        super.onActivityResult(
                requestCode,
                resultCode,
                data
        );

        if (requestCode == 100) {

            Task<GoogleSignInAccount> task =
                    GoogleSignIn.getSignedInAccountFromIntent(data);

            try {

                GoogleSignInAccount account =
                        task.getResult(ApiException.class);

                firebaseAuthWithGoogle(
                        account.getIdToken()
                );

            } catch (ApiException e) {

                Toast.makeText(
                        this,
                        "Google Sign In Failed",
                        Toast.LENGTH_SHORT
                ).show();
            }
        }
    }
    // ================= GOOGLE RESULT =================

    private final ActivityResultLauncher<Intent> launcher =
            registerForActivityResult(
                    new ActivityResultContracts
                            .StartActivityForResult(),

                    result -> {

                        if (result.getData() == null) {

                            Toast.makeText(
                                    this,
                                    "Không lấy được dữ liệu Google",
                                    Toast.LENGTH_SHORT
                            ).show();

                            return;
                        }

                        Task<GoogleSignInAccount> task =
                                GoogleSignIn
                                        .getSignedInAccountFromIntent(
                                                result.getData()
                                        );

                        try {

                            GoogleSignInAccount account =
                                    task.getResult(
                                            ApiException.class
                                    );

                            if (account != null) {

                                firebaseAuthWithGoogle(
                                        account.getIdToken()
                                );
                            }

                        }

                        catch (ApiException e) {

                            Toast.makeText(
                                    this,
                                    "Google Login Failed",
                                    Toast.LENGTH_SHORT
                            ).show();

                            e.printStackTrace();
                        }
                    });

    // ================= FIREBASE GOOGLE AUTH =================

    private void firebaseAuthWithGoogle(
            String idToken
    ) {

        AuthCredential credential =
                GoogleAuthProvider.getCredential(
                        idToken,
                        null
                );

        auth.signInWithCredential(credential)
                .addOnCompleteListener(
                        this,
                        task -> {

                            if (task.isSuccessful()) {

                                Toast.makeText(
                                        LoginActivity.this,
                                        "Google Login Success",
                                        Toast.LENGTH_SHORT
                                ).show();

                                openMain();
                            }

                            else {

                                Toast.makeText(
                                        LoginActivity.this,
                                        "Firebase Auth Failed",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        });
    }

    // ================= OPEN MAIN =================

    private void openMain() {

        Intent intent =
                new Intent(
                        LoginActivity.this,
                        MainActivity.class
                );

        startActivity(intent);

        finish();
    }
}