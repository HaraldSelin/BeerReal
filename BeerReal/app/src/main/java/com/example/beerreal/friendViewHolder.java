package com.example.beerreal;

import static android.content.ContentValues.TAG;

import android.util.Log;
import android.util.LogPrinter;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class friendViewHolder extends RecyclerView.ViewHolder{

    TextView textName, textEmail;
    Button addFriend;

    public friendViewHolder(@NonNull View itemView, SelectedInterface selectedInterface) {
        super(itemView);
        textName = itemView.findViewById(R.id.text_view_name);
        textEmail = itemView.findViewById(R.id.text_view_email);

        itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(selectedInterface != null) {
                    int pos = getAdapterPosition();

                    if(pos != RecyclerView.NO_POSITION) {

                        selectedInterface.OnItemClick(pos, textName.getText().toString(), textEmail.getText().toString());
                    }
                }
            }
        });

    }

}
