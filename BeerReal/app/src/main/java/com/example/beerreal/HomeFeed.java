package com.example.beerreal;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class HomeFeed extends AppCompatActivity {

    private Button uploadImage, friendButton, addFriendButton;
    private ImageView enterProfile;
    private RecyclerView mRecyclerView;
    private ImageAdapter mAdapter;
    private FirebaseDatabase mDatabaseRef;
    private List<Upload> mUploads;
    private String id;

    private FirebaseUser user;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_feed);

        addFriendButton = findViewById(R.id.addFriendButton);

        addFriendButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(HomeFeed.this, addFriends.class));
            }
        });

        friendButton = findViewById(R.id.friendButton);

        friendButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(HomeFeed.this, friendActivity.class));
            }
        });

        user = FirebaseAuth.getInstance().getCurrentUser();
        id = user.getUid();

        mRecyclerView = findViewById(R.id.recyclerview);
        mRecyclerView.setHasFixedSize(true);
        mRecyclerView.setLayoutManager(new LinearLayoutManager(this));


        mUploads = new ArrayList<>();
        mAdapter = new ImageAdapter(HomeFeed.this, mUploads);


        mDatabaseRef = FirebaseDatabase.getInstance();
        mAdapter = new ImageAdapter(HomeFeed.this, mUploads);
        mDatabaseRef.getReference(id + "/uploads").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    Upload upload = postSnapshot.getValue(Upload.class);
                    mUploads.add(upload);
                }
                mAdapter = new ImageAdapter(HomeFeed.this, mUploads);
                mRecyclerView.setAdapter(mAdapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(HomeFeed.this, error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });


        mDatabaseRef.getReference("users/" + id + "/friends").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    DataSnapshot foundUser = snapshot.getChildren().iterator().next();
                    String foundUserId = foundUser.getKey();
                    mDatabaseRef.getReference().child(foundUserId).child("/uploads").addValueEventListener(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                                Upload upload = postSnapshot.getValue(Upload.class);
                                mUploads.add(upload);
                            }
                            mAdapter = new ImageAdapter(HomeFeed.this, mUploads);
                            mRecyclerView.setAdapter(mAdapter);
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            Toast.makeText(HomeFeed.this, error.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(HomeFeed.this, error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });


        enterProfile = findViewById(R.id.enterProfile);

        enterProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(HomeFeed.this, Profilepage.class));
            }
        });

        uploadImage = findViewById(R.id.uploadImage);

        uploadImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(HomeFeed.this, UploadImage.class));
            }
        });

    }
}

