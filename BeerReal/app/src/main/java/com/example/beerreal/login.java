package com.example.beerreal;


import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Objects;


public class login extends AppCompatActivity implements View.OnClickListener {

    ImageView googleBtn;
    private EditText editTextEmail, editTextPassword;
    private TextView forgotPassword;
    private FirebaseAuth mAuth;
    private GoogleSignInClient googleSignInClient;
    private static final String TAG = "GOOGLE_SIGN_IN_TAG";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login);
        forgotPassword = findViewById(R.id.forgotPassword);
        forgotPassword.setOnClickListener(this);
        Button signIn = findViewById(R.id.userLogin);
        signIn.setOnClickListener(this);
        editTextEmail = findViewById(R.id.loginEmail);
        editTextPassword = findViewById(R.id.loginPassword);
        GoogleSignInOptions googleSignInOptions = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();
        googleSignInClient = GoogleSignIn.getClient(this, googleSignInOptions);
        mAuth = FirebaseAuth.getInstance();
        googleBtn = findViewById(R.id.google_btn);
        googleBtn.setOnClickListener(this);
    }


    @SuppressLint("NonConstantResourceId")
    @Override
    public void onClick(View v) {
        switch(v.getId()) {
            case R.id.userLogin:
                userLogin();
                break;
            case R.id.google_btn:
                googleSignIn();
                break;
            case R.id.forgotPassword:
                startActivity(new Intent(login.this, resetPasswordActivity.class));
                break;
        }
    }

    private void googleSignIn() {
        Log.d(TAG, "onClick: begin Google sign in");
        Intent intent = googleSignInClient.getSignInIntent();
        googleActivityLauncher.launch(intent);
    }

    ActivityResultLauncher<Intent> googleActivityLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    // There are no request codes
                    Intent data = result.getData();
                    Log.d(TAG, "onActivityResult: Google Signin intent result");
                    Task<GoogleSignInAccount> accountTask = GoogleSignIn.getSignedInAccountFromIntent(data);
                    try {
                        GoogleSignInAccount account = accountTask.getResult(ApiException.class);
                        firebaseAuthWithGoogleAccount(account);
                    } catch (Exception e) {
                        Log.d(TAG, "onActivityResult: " + e.getMessage());
                    }
                }
            });

    private void firebaseAuthWithGoogleAccount(GoogleSignInAccount account) {
        // Begin the Firebase authentication process using the Google account's ID token
        Log.d(TAG, "firebaseAuthWithGoogleAccount: begin firebase auth with google account");
        AuthCredential credential = GoogleAuthProvider.getCredential(account.getIdToken(), null);
        mAuth.signInWithCredential(credential)
                .addOnSuccessListener(authResult -> {
                    // If the authentication is successful, log in and retrieve the user's information
                    Log.d(TAG, "onSuccess: Logged in");
                    FirebaseUser firebaseUser = mAuth.getCurrentUser();
                    assert firebaseUser != null;
                    String uid = firebaseUser.getUid();
                    String name = account.getDisplayName();
                    String email = firebaseUser.getEmail();
                    Log.d(TAG, "onSuccess: Email"+email);
                    Log.d(TAG, "onSuccess: UID"+uid);
                    // Check if the user is new or an existing user and if user is new register them otherwise login
                    if(Objects.requireNonNull(authResult.getAdditionalUserInfo()).isNewUser()) {
                        Toast.makeText(login.this, "Account Created \n" +email, Toast.LENGTH_LONG).show();
                        User user = new User(name, email);
                        FirebaseDatabase.getInstance().getReferenceFromUrl("https://beerreal-f95c2-default-rtdb.firebaseio.com/users")
                                .child(Objects.requireNonNull(FirebaseAuth.getInstance().getCurrentUser()).getUid())
                                .setValue(user).addOnCompleteListener(task -> {
                                    if(task.isSuccessful()) {
                                        Toast.makeText(login.this, "User has been registered successfully!", Toast.LENGTH_LONG).show();
                                    }else {
                                        Toast.makeText(login.this, "Failed to register, try again.", Toast.LENGTH_LONG).show();
                                    }
                                });
                    }
                    else {
                        Log.d(TAG, "onSuccess: Existing user \n" +email);
                        Toast.makeText(login.this, "Existing user \n"+email, Toast.LENGTH_LONG).show();
                    }
                    startActivity(new Intent(login.this, HomeFeed.class));
                    finish();
                })
                .addOnFailureListener(e -> Log.d(TAG, "onFailure: Login failed"+e.getMessage()));
    }

    //Function for logging in without google, uses firebase standard signInWithEmailAndPassword
    private  void userLogin() {
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        if(email.isEmpty()) {
            editTextEmail.setError("Email is required!");
            editTextEmail.requestFocus();
            return;
        }

        if(!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            editTextEmail.setError("Enter a valid email address");
            editTextEmail.requestFocus();
            return;
        }

        if(password.isEmpty()) {
            editTextPassword.setError("Password is required!");
            editTextPassword.requestFocus();
            return;
        }

        if(password.length() < 6) {
            editTextPassword.setError("Password needs to exceed 6 characters");
            editTextPassword.requestFocus();
            return;
        }

        mAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener(task -> {
            if(task.isSuccessful()) {
                FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                assert user != null;
                if(user.isEmailVerified()) {
                    startActivity(new Intent(login.this, HomeFeed.class));
                }else {
                    user.sendEmailVerification();
                    Toast.makeText(login.this, "Check your email to verify your account.", Toast.LENGTH_LONG).show();
                }
            }
            else {
                Toast.makeText(login.this, "Failed to login, please try again.", Toast.LENGTH_LONG).show();
            }
        });
    }
}