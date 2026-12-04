package com.example.tp9;

import android.app.Service;
import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Binder;
import android.os.Environment;
import android.os.IBinder;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.Nullable;

import java.io.File;

// Service LIE : l'activite se connecte a lui (bindService) et appelle ses methodes directement
public class LecteurService extends Service {

    private MediaPlayer mediaPlayer;                         // lit le fichier audio
    private final IBinder binder = new LecteurBinder();      // lien service <-> activite
    private File audioFile;                                  // fichier audio local a lire

    // Classe interne : permet a l'activite de recuperer l'instance du service
    public class LecteurBinder extends Binder {
        public LecteurService getService() {
            return LecteurService.this;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        // Meme emplacement que celui utilise par DownloadService
        audioFile = new File(getExternalFilesDir(Environment.DIRECTORY_MUSIC), "musique.mp3");
    }

    // Appelee lors du bindService() : retourne le binder a l'activite
    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        initMediaPlayer();
        return binder;
    }

    public void initMediaPlayer() {

        if (mediaPlayer != null) {
            return;
        }

        if (audioFile == null || !audioFile.isFile()) {
            Log.e("LecteurService", "Fichier audio introuvable");
            return;
        }

        mediaPlayer = MediaPlayer.create(this, Uri.fromFile(audioFile));

        if (mediaPlayer == null) {
            Log.e("LecteurService", "Initialisation impossible");
        }
    }

    public void demarrerLecture() {
        // Initialiser MediaPlayer si necessaire
        initMediaPlayer();
        // Verifier que le lecteur est disponible
        if (mediaPlayer == null) {
            Toast.makeText(
                    this,
                    "Fichier audio introuvable ou illisible",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        try {
            // Demarrer ou reprendre la lecture (reprend a la position de la pause)
            if (!mediaPlayer.isPlaying()) {
                mediaPlayer.start();
            }
        } catch (IllegalStateException e) {
            Log.e("LecteurService", "Erreur lors du démarrage de la lecture", e);
        }
    }

    public void mettreEnPause() {

        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.pause();
                }
            } catch (IllegalStateException e) {
                Log.e("LecteurService", "Erreur lors de la mise en pause", e);
            }
        }
    }

    // Nettoyer le MediaPlayer avant la destruction du service
    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}
