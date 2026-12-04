package com.example.spotytn;

import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

// Écran 3 : Accueil = liste des lieux (ListView)
// Le même écran sert aussi pour "Mes favoris" (extra "onlyFavorites")
public class HomeActivity extends AppCompatActivity {

    private MonOpenHelper monHelper;
    private SQLiteDatabase db;
    private SharedPreferences prefs;

    private TextView tvWelcome;
    private LinearLayout layoutSearch;
    private AutoCompleteTextView actvRegion;
    private Button btnSearch;
    private ListView lvPlaces;

    private ArrayList<Place> places = new ArrayList<>();
    private PlaceAdapter adapter;
    private boolean onlyFavorites;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        monHelper = new MonOpenHelper(this);
        db = monHelper.getWritableDatabase();
        prefs = getSharedPreferences("SpotyPrefs", MODE_PRIVATE);

        tvWelcome = findViewById(R.id.tvWelcome);
        layoutSearch = findViewById(R.id.layoutSearch);
        actvRegion = findViewById(R.id.actvRegion);
        btnSearch = findViewById(R.id.btnSearch);
        lvPlaces = findViewById(R.id.lvPlaces);

        // Mode "Mes favoris" ou mode normal ?
        onlyFavorites = getIntent().getBooleanExtra("onlyFavorites", false);

        if (onlyFavorites) {
            setTitle("Mes favoris");
            tvWelcome.setText("Vos lieux favoris ★");
            layoutSearch.setVisibility(View.GONE);   // pas de recherche ici
        } else {
            String firstname = prefs.getString("firstname", "");
            tvWelcome.setText("Bienvenue " + firstname + " 👋");
        }

        // Recherche par gouvernorat : AutoCompleteTextView (comme le TP2)
        String[] regions = getResources().getStringArray(R.array.regions);
        ArrayAdapter<String> regionAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, regions);
        actvRegion.setAdapter(regionAdapter);

        // Préférence : on réaffiche le dernier gouvernorat recherché
        actvRegion.setText(prefs.getString("lastRegion", ""));

        btnSearch.setOnClickListener(v -> {
            // On mémorise la recherche dans les SharedPreferences
            String region = actvRegion.getText().toString().trim();
            prefs.edit().putString("lastRegion", region).apply();

            loadPlaces();
            Toast.makeText(this, places.size() + " lieu(x) trouvé(s)", Toast.LENGTH_SHORT).show();
        });

        // ListView + adapter personnalisé (photo + nom + infos pour chaque ligne)
        adapter = new PlaceAdapter(this, places);
        lvPlaces.setAdapter(adapter);

        // Clic sur un lieu -> écran Détail (intent explicite)
        lvPlaces.setOnItemClickListener((parent, view, position, id) -> {
            Place place = places.get(position);
            Intent intent = new Intent(HomeActivity.this, DetailActivity.class);
            intent.putExtra("placeId", place.getId());
            startActivity(intent);
        });

        // Appui long sur un lieu -> menu contextuel (comme le TP3)
        registerForContextMenu(lvPlaces);

        // Android 13+ : il faut demander la permission d'afficher des notifications
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission("android.permission.POST_NOTIFICATIONS")
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
        }

        // "Lieu du jour" : une seule fois par jour, automatiquement.
        // La date du dernier lancement est gardée dans les SharedPreferences.
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        if (!today.equals(prefs.getString("lastDay", ""))) {
            prefs.edit().putString("lastDay", today).apply();
            startService(new Intent(this, LieuDuJourService.class));
        }
    }

    // onResume est appelée à chaque retour sur l'écran : on recharge la liste
    @Override
    protected void onResume() {
        super.onResume();
        loadPlaces();
    }

    // Lit les lieux dans SQLite et rafraîchit la ListView
    private void loadPlaces() {
        String region = onlyFavorites ? "" : actvRegion.getText().toString().trim();
        places.clear();
        places.addAll(MonOpenHelper.getPlaces(db, onlyFavorites, region));
        adapter.notifyDataSetChanged();
    }

    // ---------------- Menu d'options (barre du haut) ----------------

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_home, menu);

        // Dans l'écran "Mes favoris", on cache l'option "Mes favoris"
        if (onlyFavorites) {
            menu.findItem(R.id.action_favorites).setVisible(false);
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        int id = item.getItemId();

        if (id == R.id.action_add) {
            startActivity(new Intent(this, AddPlaceActivity.class));
            return true;
        }

        if (id == R.id.action_favorites) {
            Intent intent = new Intent(this, HomeActivity.class);
            intent.putExtra("onlyFavorites", true);
            startActivity(intent);
            return true;
        }

        if (id == R.id.action_lieu_du_jour) {
            // On démarre le service qui affiche la notification "Lieu du jour"
            startService(new Intent(this, LieuDuJourService.class));
            Toast.makeText(this, "Regardez vos notifications", Toast.LENGTH_SHORT).show();
            return true;
        }

        if (id == R.id.action_contact) {
            // Intent implicite : ouvrir l'application Téléphone (comme le TP5)
            Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:71000000"));
            try {
                startActivity(intent);
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "Aucune application Téléphone", Toast.LENGTH_SHORT).show();
            }
            return true;
        }

        if (id == R.id.action_logout) {
            confirmLogout();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    // ---------------- Menu contextuel (appui long sur un lieu) ----------------

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        getMenuInflater().inflate(R.menu.menu_context, menu);
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {

        // Pour une ListView, menuInfo nous donne la position de la ligne appuyée
        AdapterView.AdapterContextMenuInfo info =
                (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        Place place = places.get(info.position);

        int id = item.getItemId();

        if (id == R.id.item_favorite) {
            boolean newValue = !place.isFavorite();
            MonOpenHelper.setFavorite(db, place.getId(), newValue);
            loadPlaces();
            Toast.makeText(this,
                    newValue ? "Ajouté aux favoris" : "Retiré des favoris",
                    Toast.LENGTH_SHORT).show();
            return true;
        }

        if (id == R.id.item_delete) {
            confirmDelete(place);
            return true;
        }

        return super.onContextItemSelected(item);
    }

    // ---------------- Boîtes de dialogue (comme le TP3) ----------------

    private void confirmDelete(Place place) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Supprimer");
        builder.setMessage("Voulez-vous supprimer \"" + place.getName() + "\" ?");
        builder.setPositiveButton("Oui", (dialog, which) -> {
            MonOpenHelper.deletePlace(db, place.getId());
            if (place.getImage() != null) {
                deleteFile(place.getImage());   // on supprime aussi sa photo
            }
            loadPlaces();
            Toast.makeText(this, "Lieu supprimé", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("Non", null);
        builder.create().show();
    }

    private void confirmLogout() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage("Voulez-vous vous déconnecter ?");
        builder.setPositiveButton("Oui", (dialog, which) -> {
            // On efface la session de l'utilisateur
            prefs.edit().clear().apply();

            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
        builder.setNegativeButton("Non", null);
        builder.create().show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (monHelper != null) {
            monHelper.close();
        }
    }
}
