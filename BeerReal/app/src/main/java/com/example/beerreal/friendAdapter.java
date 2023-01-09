package com.example.beerreal;

import android.content.Context;
import android.provider.ContactsContract;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.List;

public class friendAdapter extends RecyclerView.Adapter<friendViewHolder> {
    private final SelectedInterface selectedInterface;
    Context mContext;
    List<User> user;

    public friendAdapter(Context mContext, List<User> user, SelectedInterface selectedInterface) {
        this.mContext = mContext;
        this.user = user;
        this.selectedInterface = selectedInterface;
    }

    @NonNull
    @Override
    public friendViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(mContext).inflate(R.layout.friend_item, parent, false);
        final friendViewHolder holder = new friendViewHolder(v, selectedInterface);
        return holder;
    }

    @Override
    public void onBindViewHolder(@NonNull friendViewHolder holder, int position) {
        holder.textName.setText(user.get(position).Username);
        holder.textEmail.setText(user.get(position).Email);

    }

    @Override
    public int getItemCount() {
        return user.size();
    }
}
