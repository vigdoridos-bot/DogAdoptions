package com.example.dogadoptions;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.ArrayList;

public class DogAdapter extends ArrayAdapter<DogAdoptions> {

    public DogAdapter(Context context, ArrayList<DogAdoptions> dogs) {
        super(context, 0, dogs);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.row_dog, parent, false);
        }

        DogAdoptions dog = getItem(position);

        TextView tvRowName = convertView.findViewById(R.id.tvRowName);
        TextView tvRowRace = convertView.findViewById(R.id.tvRowRace);
        TextView tvRowHeight = convertView.findViewById(R.id.tvRowHeight);
        TextView tvRowAge = convertView.findViewById(R.id.tvRowAge);
        if(dog!=null) {
            tvRowName.setText(dog.getName());
            tvRowRace.setText(dog.getRace());
            tvRowHeight.setText("גובה: " + dog.getHeight() + " ס\"מ");
            tvRowAge.setText("גיל: " + dog.getAge()+" ");
        }
        return convertView;
    }
}