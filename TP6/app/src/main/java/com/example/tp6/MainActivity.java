package com.example.tp6;

import android.os.Bundle;
import android.os.Environment;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class MainActivity extends AppCompatActivity {

    // Noms des deux fichiers
    private static final String FICHIER_INTERNE = "note_interne.txt";
    private static final String FICHIER_EXTERNE = "note_externe.txt";

    private EditText etNote;
    private CheckBox cbAjouter;
    private TextView tvContenu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etNote = findViewById(R.id.etNote);
        cbAjouter = findViewById(R.id.cbAjouter);
        tvContenu = findViewById(R.id.tvContenu);

        Button btnEnregistrerInterne = findViewById(R.id.btnEnregistrerInterne);
        Button btnLireInterne = findViewById(R.id.btnLireInterne);
        Button btnSupprimerInterne = findViewById(R.id.btnSupprimerInterne);
        Button btnEnregistrerExterne = findViewById(R.id.btnEnregistrerExterne);
        Button btnLireExterne = findViewById(R.id.btnLireExterne);

        btnEnregistrerInterne.setOnClickListener(v -> enregistrerInterne());
        btnLireInterne.setOnClickListener(v -> lireInterne());
        btnSupprimerInterne.setOnClickListener(v -> confirmerSuppression());
        btnEnregistrerExterne.setOnClickListener(v -> enregistrerExterne());
        btnLireExterne.setOnClickListener(v -> lireExterne());
    }

    // ==================== STOCKAGE INTERNE ====================

    // Q3 + Q8 + Q9 : enregistrer la note dans "note_interne.txt" (UTF-8)
    private void enregistrerInterne() {

        String texte = etNote.getText().toString();

        // Q8 : pas d'enregistrement si la note est vide
        if (texte.trim().isEmpty()) {
            Toast.makeText(this, "Veuillez saisir une note avant d'enregistrer", Toast.LENGTH_SHORT).show();
            return;
        }

        // Q9 : MODE_APPEND = ajouter a la fin, MODE_PRIVATE = remplacer l'ancien contenu
        int mode;
        if (cbAjouter.isChecked()) {
            mode = MODE_APPEND;
        } else {
            mode = MODE_PRIVATE;
        }

        // openFileOutput ecrit dans le repertoire prive de l'application (getFilesDir())
        try (FileOutputStream fos = openFileOutput(FICHIER_INTERNE, mode)) {
            fos.write((texte + "\n").getBytes(StandardCharsets.UTF_8));
            Toast.makeText(this, "Note enregistrée (interne)", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            Toast.makeText(this, "Erreur d'écriture : " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    // Q4 : lire "note_interne.txt" et l'afficher dans "Contenu lu"
    private void lireInterne() {

        File fichier = new File(getFilesDir(), FICHIER_INTERNE);

        // On verifie l'existence du fichier avant de lire
        if (!fichier.exists()) {
            tvContenu.setText("Aucune note affichée");
            Toast.makeText(this, "Le fichier interne n'existe pas", Toast.LENGTH_SHORT).show();
            return;
        }

        try (FileInputStream fis = openFileInput(FICHIER_INTERNE)) {
            tvContenu.setText(lireTexte(fis));
        } catch (IOException e) {
            Toast.makeText(this, "Erreur de lecture : " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    // Q10 : AlertDialog a deux boutons avant de supprimer le fichier interne
    private void confirmerSuppression() {

        new AlertDialog.Builder(this)
                .setTitle("Suppression")
                .setMessage("Voulez-vous vraiment supprimer le fichier interne ?")
                .setPositiveButton("Supprimer", (dialog, which) -> {
                    // deleteFile supprime un fichier du repertoire prive
                    if (deleteFile(FICHIER_INTERNE)) {
                        tvContenu.setText("Aucune note affichée");
                        Toast.makeText(this, "Fichier interne supprimé", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Le fichier n'existe pas", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Annuler", (dialog, which) -> dialog.dismiss())
                .show();
    }

    // ==================== STOCKAGE EXTERNE ====================

    // Q6 + Q8 + Q9 : enregistrer dans Documents/note_externe.txt (specifique a l'application)
    private void enregistrerExterne() {

        String texte = etNote.getText().toString();

        if (texte.trim().isEmpty()) {
            Toast.makeText(this, "Veuillez saisir une note avant d'enregistrer", Toast.LENGTH_SHORT).show();
            return;
        }

        // Verifier que le stockage externe est disponible en ecriture
        if (!Environment.MEDIA_MOUNTED.equals(Environment.getExternalStorageState())) {
            Toast.makeText(this, "Stockage externe indisponible", Toast.LENGTH_SHORT).show();
            return;
        }

        // .../Android/data/com.example.tp6/files/Documents
        File dossier = getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
        if (dossier == null) {
            Toast.makeText(this, "Stockage externe indisponible", Toast.LENGTH_SHORT).show();
            return;
        }

        File fichier = new File(dossier, FICHIER_EXTERNE);

        // Q9 : le 2e parametre "true" = ajouter a la fin, "false" = ecraser
        boolean ajouter = cbAjouter.isChecked();

        try (FileOutputStream fos = new FileOutputStream(fichier, ajouter)) {
            fos.write((texte + "\n").getBytes(StandardCharsets.UTF_8));
            Toast.makeText(this, "Note enregistrée (externe)", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            Toast.makeText(this, "Erreur d'écriture : " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    // Q7 : lire Documents/note_externe.txt
    private void lireExterne() {

        // Le stockage doit etre disponible au moins en lecture
        String etat = Environment.getExternalStorageState();
        if (!Environment.MEDIA_MOUNTED.equals(etat)
                && !Environment.MEDIA_MOUNTED_READ_ONLY.equals(etat)) {
            Toast.makeText(this, "Stockage externe indisponible", Toast.LENGTH_SHORT).show();
            return;
        }

        File dossier = getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
        if (dossier == null) {
            Toast.makeText(this, "Stockage externe indisponible", Toast.LENGTH_SHORT).show();
            return;
        }

        File fichier = new File(dossier, FICHIER_EXTERNE);

        if (!fichier.exists()) {
            tvContenu.setText("Aucune note affichée");
            Toast.makeText(this, "Le fichier externe n'existe pas", Toast.LENGTH_SHORT).show();
            return;
        }

        try (FileInputStream fis = new FileInputStream(fichier)) {
            tvContenu.setText(lireTexte(fis));
        } catch (IOException e) {
            Toast.makeText(this, "Erreur de lecture : " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    // Lit tout le texte d'un flux, ligne par ligne, en UTF-8
    // (InputStreamReader transforme les octets en caracteres, BufferedReader lit par ligne)
    private String lireTexte(FileInputStream fis) throws IOException {

        StringBuilder sb = new StringBuilder();
        BufferedReader reader = new BufferedReader(new InputStreamReader(fis, StandardCharsets.UTF_8));
        String ligne;

        while ((ligne = reader.readLine()) != null) {
            sb.append(ligne).append("\n");
        }

        return sb.toString().trim();
    }
}
