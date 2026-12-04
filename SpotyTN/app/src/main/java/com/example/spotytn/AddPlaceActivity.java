package com.example.spotytn;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;

import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;

// Écran 4 : Ajouter un nouveau lieu (avec une photo) dans SQLite
public class AddPlaceActivity extends AppCompatActivity {

    private MonOpenHelper monHelper;
    private SQLiteDatabase db;

    private ImageView ivPreview;
    private Button btnChooseImage, btnSave;
    private EditText etName, etDescription;
    private AutoCompleteTextView actvRegion;
    private RadioGroup rgCategory;

    private List<String> regions;
    private Uri selectedImageUri = null;   // photo choisie dans la galerie (ou null)

    // Reçoit le résultat de la galerie (la photo choisie)
    private final ActivityResultLauncher<Intent> galleryLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                            selectedImageUri = result.getData().getData();
                            ivPreview.setImageURI(selectedImageUri);   // aperçu
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_place);
        setTitle("Ajouter un lieu");

        monHelper = new MonOpenHelper(this);
        db = monHelper.getWritableDatabase();

        ivPreview = findViewById(R.id.ivPreview);
        btnChooseImage = findViewById(R.id.btnChooseImage);
        etName = findViewById(R.id.etName);
        etDescription = findViewById(R.id.etDescription);
        actvRegion = findViewById(R.id.actvRegion);
        rgCategory = findViewById(R.id.rgCategory);
        btnSave = findViewById(R.id.btnSave);

        // Liste des 24 gouvernorats (res/values/strings.xml), comme le TP2
        String[] tab = getResources().getStringArray(R.array.regions);
        regions = Arrays.asList(tab);
        actvRegion.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, tab));

        // Intent implicite : ouvrir la galerie pour choisir une image
        btnChooseImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            galleryLauncher.launch(intent);
        });

        btnSave.setOnClickListener(v -> savePlace());
    }

    private void savePlace() {

        String name = etName.getText().toString().trim();
        String region = actvRegion.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        // Vérifications (gestion des erreurs de saisie)
        if (name.isEmpty()) {
            etName.setError("Nom obligatoire");
            return;
        }
        if (!regions.contains(region)) {
            actvRegion.setError("Choisissez un gouvernorat de la liste");
            return;
        }
        int checkedId = rgCategory.getCheckedRadioButtonId();
        if (checkedId == -1) {
            Toast.makeText(this, "Choisissez une catégorie", Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton rbChecked = findViewById(checkedId);
        String category = rbChecked.getText().toString();

        // Si une photo a été choisie, on la copie dans le stockage interne
        String imageFileName = null;
        if (selectedImageUri != null) {
            imageFileName = saveImage(selectedImageUri);
            if (imageFileName == null) {
                Toast.makeText(this, "Photo non enregistrée", Toast.LENGTH_SHORT).show();
            }
        }

        long result = MonOpenHelper.addPlace(db, name, category, region, description, imageFileName);

        if (result == -1) {
            Toast.makeText(this, "Erreur lors de l'ajout", Toast.LENGTH_SHORT).show();
            return;
        }

        // On vide le formulaire pour pouvoir ajouter un autre lieu
        etName.setText("");
        actvRegion.setText("");
        etDescription.setText("");
        rgCategory.clearCheck();
        selectedImageUri = null;
        ivPreview.setImageResource(R.drawable.ic_place_default);

        // Snackbar : comme un Toast, mais avec un bouton d'action
        Snackbar.make(btnSave, "Lieu \"" + name + "\" ajouté !", Snackbar.LENGTH_LONG)
                .setAction("Voir la liste", v -> finish())
                .show();
    }

    // Copie la photo choisie dans un fichier interne (comme le TP6), en plus petit.
    // Retourne le nom du fichier, ou null en cas d'erreur.
    private String saveImage(Uri uri) {
        try {
            // 1) Lire l'image choisie
            InputStream in = getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(in);
            in.close();
            if (bitmap == null) {
                return null;
            }

            // 2) La réduire à 800 pixels de large (pour ne pas remplir la mémoire)
            if (bitmap.getWidth() > 800) {
                int height = bitmap.getHeight() * 800 / bitmap.getWidth();
                bitmap = Bitmap.createScaledBitmap(bitmap, 800, height, true);
            }

            // 3) L'enregistrer en JPEG dans le stockage interne de l'app
            String fileName = "place_" + System.currentTimeMillis() + ".jpg";
            FileOutputStream out = openFileOutput(fileName, MODE_PRIVATE);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out);
            out.close();

            return fileName;
        } catch (Exception e) {
            return null;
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
