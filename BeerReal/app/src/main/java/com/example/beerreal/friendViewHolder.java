package com.example.beerreal;


import android.view.View;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class friendViewHolder extends RecyclerView.ViewHolder{
    // Declare the views that will be used to display the data
    TextView textName, textEmail;

    // Constructor for the view holder
    public friendViewHolder(@NonNull View itemView) {
        super(itemView);
        textName = itemView.findViewById(R.id.text_view_name);
        textEmail = itemView.findViewById(R.id.text_view_email);

    }

}
