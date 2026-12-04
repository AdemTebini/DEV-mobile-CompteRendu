package com.example.spotytn;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;

// Écran 5 : Détail d'un lieu
public class DetailActivity extends AppCompatActivity {

    // Adresse qui reçoit les signalements (à changer si besoin)
    private static final String CONTACT_EMAIL = "contact@spotytn.com";

    private MonOpenHelper monHelper;
    private SQLiteDatabase db;
    private Place place;

    private ImageView ivPhoto;
    private TextView tvName, tvCategory, tvRegion, tvDescription;
    private Button btnFavorite, btnMore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        monHelper = new MonOpenHelper(this);
        db = monHelper.getWritableDatabase();

        ivPhoto = findViewById(R.id.ivPhoto);
        tvName = findViewById(R.id.tvName);
        tvCategory = findViewById(R.id.tvCategory);
        tvRegion = findViewById(R.id.tvRegion);
        tvDescription = findViewById(R.id.tvDescription);
        btnFavorite = findViewById(R.id.btnFavorite);
        btnMore = findViewById(R.id.btnMore);

        // On récupère l'ID envoyé par HomeActivity, puis le lieu dans SQLite
        int placeId = getIntent().getIntExtra("placeId", -1);
        place = MonOpenHelper.getPlace(db, placeId);

        if (place == null) {
            Toast.makeText(this, "Lieu introuvable", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setTitle(place.getName());
        PlaceAdapter.loadImage(ivPhoto, place.getImage());
        tvName.setText(place.getName());
        tvCategory.setText("Catégorie : " + place.getCategory());
        tvRegion.setText("Gouvernorat : " + place.getRegion());
        tvDescription.setText(place.getDescription());
        updateFavoriteButton();

        btnFavorite.setOnClickListener(v -> {
            boolean newValue = !place.isFavorite();
            MonOpenHelper.setFavorite(db, place.getId(), newValue);
            place = MonOpenHelper.getPlace(db, place.getId());   // relire la valeur
            updateFavoriteButton();
            Snackbar.make(v, newValue ? "Ajouté aux favoris ★" : "Retiré des favoris",
                    Snackbar.LENGTH_SHORT).show();
        });

        // Bouton "⋮" -> Popup menu
        btnMore.setOnClickListener(v -> showPopupMenu());
    }

    private void updateFavoriteButton() {
        if (place.isFavorite()) {
            btnFavorite.setText("★ Retirer des favoris");
        } else {
            btnFavorite.setText("☆ Ajouter aux favoris");
        }
    }

    // ---------------- Popup menu ----------------
    // Même fichier XML de menu que le TP3, mais affiché sous le bouton

    private void showPopupMenu() {
        PopupMenu popup = new PopupMenu(this, btnMore);
        popup.getMenuInflater().inflate(R.menu.menu_popup, popup.getMenu());

        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();

            if (id == R.id.item_map) {
                openMap();
                return true;
            }
            if (id == R.id.item_share) {
                sharePlace();
                return true;
            }
            if (id == R.id.item_report) {
                reportPlace();
                return true;
            }
            return false;
        });

        popup.show();
    }

    // ---------------- Intents implicites ----------------

    // Ouvre une application de carte (Google Maps...) sur le lieu
    private void openMap() {
        String search = place.getName() + ", " + place.getRegion() + ", Tunisie";
        Intent intent = new Intent(Intent.ACTION_VIEW,
                Uri.parse("geo:0,0?q=" + Uri.encode(search)));
        startSafely(intent);
    }

    // Partage le lieu (WhatsApp, Messenger, SMS...)
    private void sharePlace() {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, "Découvre " + place.getName()
                + " à " + place.getRegion() + " avec Spoty TN !");
        startSafely(Intent.createChooser(intent, "Partager avec"));
    }

    // Envoie un email de signalement (comme le TP5)
    private void reportPlace() {
        Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + CONTACT_EMAIL));
        intent.putExtra(Intent.EXTRA_SUBJECT, "Signalement : " + place.getName());
        intent.putExtra(Intent.EXTRA_TEXT, "Bonjour, je signale un problème sur ce lieu : ");
        startSafely(intent);
    }

    // Si aucune application ne peut ouvrir l'intent, on affiche un message au lieu de planter
    private void startSafely(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Aucune application disponible", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (monHelper != null) {
            monHelper.close();
        }
    }
}
