package com.example.beerreal;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

/**
 * Adapter for displaying a list of User objects in a RecyclerView.
 */
public class friendAdapter extends RecyclerView.Adapter<friendViewHolder> {
    Context mContext;
    List<User> user;

    public friendAdapter(Context mContext, List<User> user) {
        this.mContext = mContext;
        this.user = user;
    }

    @NonNull
    @Override
    public friendViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(mContext).inflate(R.layout.friend_item, parent, false);
        return new friendViewHolder(v);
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
