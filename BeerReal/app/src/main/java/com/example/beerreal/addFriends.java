package com.example.beerreal;

import static android.service.controls.ControlsProviderService.TAG;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class addFriends extends AppCompatActivity {
    // Declare EditText and Button for searching for friends
    private EditText searchBar;
    // Declare variables for the current user's id and username
    private String id;
    private DatabaseReference usersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_friends);
        // Initialize the FirebaseUser object and the DatabaseReference object
        // Declare a FirebaseUser object and a DatabaseReference object for accessing the users in the database
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        assert user != null;
        id = user.getUid();
        String username = user.getDisplayName();
        usersRef = FirebaseDatabase.getInstance().getReference("/users");

        searchBar = findViewById(R.id.searchBar);
        Button addButton = findViewById(R.id.addButton);

        // Set an OnClickListener for the addButton that searches for the user with the entered email and adds them as a friend
        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get the email to search for
                String email = searchBar.getText().toString().trim();
                if (email.isEmpty()) {
                    // Display an error message if the email is empty
                    Toast.makeText(addFriends.this, "Please enter an email", Toast.LENGTH_SHORT).show();
                    return;
                }
                // Use a query to find the user with the matching email
                usersRef.orderByChild("Email").equalTo(email)
                        .addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot snapshot) {
                                if (snapshot.exists()) {
                                    // Get the user object
                                    User foundUser = snapshot.getChildren().iterator().next().getValue(User.class);
                                    DataSnapshot foundUserSnapshot = snapshot.getChildren().iterator().next();
                                    String foundUserId = foundUserSnapshot.getKey();
                                    usersRef.child(id).child("friends").child(foundUserId).push().setValue(foundUser);

                                    Toast.makeText(addFriends.this, "Friend added", Toast.LENGTH_SHORT).show();
                                } else {
                                    // Display an error message if the user is not found
                                    Toast.makeText(addFriends.this, "User not found", Toast.LENGTH_SHORT).show();
                                }
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError error) {
                                // Display an error message if there is an error reading from the database
                                Toast.makeText(addFriends.this, error.getMessage(), Toast.LENGTH_LONG).show();
                            }
                        });
            }
        });
    }
}
