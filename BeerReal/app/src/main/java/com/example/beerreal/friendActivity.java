package com.example.beerreal;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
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
import java.util.ArrayList;
import java.util.List;

public class friendActivity extends AppCompatActivity {
    private EditText searchBar;
    private Button searchButton;
    // Declare variables for the database reference, storage reference, and list of users
    private DatabaseReference mDatabaseRef;
    private List<User> users;
    private RecyclerView mRecyclerView;
    private String id;
    private FirebaseUser user;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_friend);
        user = FirebaseAuth.getInstance().getCurrentUser();
        id = user.getUid();
        searchBar = findViewById(R.id.searchBar);
        searchButton = findViewById(R.id.searchButton);
        // Initialize the list of users and the RecyclerView
        users = new ArrayList<>();
        mRecyclerView = findViewById(R.id.recyclerView);
        mRecyclerView.setHasFixedSize(true);
        mRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        mDatabaseRef = FirebaseDatabase.getInstance().getReference("users/");
        displayAllFriends();
        // Set an OnClickListener for the searchButton that searches the user's friends for a match to the search query
        searchButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mDatabaseRef.addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if(snapshot.exists()) {
                            if(users != null) {
                                users.clear();
                            }
                            for(DataSnapshot postSnapshot : snapshot.getChildren()) {
                                User user = postSnapshot.getValue(User.class);

                                if(user.Username.contains(searchBar.getText().toString().trim())) {
                                    users.add(user);
                                }
                            }
                            mRecyclerView.setAdapter(new friendAdapter(friendActivity.this, users));
                        }
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(friendActivity.this, error.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
    }

    //When no friend has been searched for all of the friends are displayed
    private void displayAllFriends() {
        mDatabaseRef = FirebaseDatabase.getInstance().getReference("users/" + id + "/friends");
        mDatabaseRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                    for(DataSnapshot postSnapshot : snapshot.getChildren()) {
                        User user = postSnapshot.getValue(User.class);
                        users.add(user);
                    mRecyclerView.setAdapter(new friendAdapter(friendActivity.this, users));

                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(friendActivity.this, error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}