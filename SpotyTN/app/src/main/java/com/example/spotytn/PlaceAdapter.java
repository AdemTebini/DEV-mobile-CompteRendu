package com.example.spotytn;

import android.content.Context;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.io.File;
import java.util.ArrayList;

// Adapter personnalisé pour la ListView :
// chaque ligne = une photo + le nom + "catégorie - gouvernorat" (layout item_place.xml)
public class PlaceAdapter extends ArrayAdapter<Place> {

    public PlaceAdapter(Context context, ArrayList<Place> places) {
        super(context, 0, places);
    }

    // Appelée par la ListView pour construire chaque ligne visible
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        // On réutilise la ligne si elle existe déjà, sinon on la crée depuis le XML
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_place, parent, false);
        }

        Place place = getItem(position);

        ImageView ivPhoto = convertView.findViewById(R.id.ivPhoto);
        TextView tvName = convertView.findViewById(R.id.tvName);
        TextView tvInfo = convertView.findViewById(R.id.tvInfo);

        String star = place.isFavorite() ? "★ " : "";
        tvName.setText(star + place.getName());
        tvInfo.setText(place.getCategory() + " - " + place.getRegion());
        loadImage(ivPhoto, place.getImage());

        return convertView;
    }

    // Affiche la photo d'un lieu (fichier interne) ou l'image par défaut.
    // "static" pour pouvoir l'utiliser aussi dans DetailActivity et AddPlaceActivity.
    public static void loadImage(ImageView imageView, String fileName) {
        if (fileName != null) {
            File file = new File(imageView.getContext().getFilesDir(), fileName);
            if (file.exists()) {
                imageView.setImageBitmap(BitmapFactory.decodeFile(file.getAbsolutePath()));
                return;
            }
        }
        imageView.setImageResource(R.drawable.ic_place_default);
    }
}
