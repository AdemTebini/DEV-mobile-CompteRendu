package com.example.tp9;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Environment;
import android.os.IBinder;
import android.os.SystemClock;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.core.app.NotificationCompat;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

// Service DEMARRE, execute au PREMIER PLAN (notification visible pendant le telechargement)
public class DownloadService extends Service {

    private static final int NOTIFICATION_ID = 1;
    private static final String TAG = "DownloadService";

    // Attributs necessaires pour les notifications
    private static final String CHANNEL_ID = "download_channel";
    private NotificationManager notificationManager;
    private NotificationCompat.Builder builder;

    // Service demarre (pas lie) : onBind retourne null
    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void onCreate() {
        super.onCreate();
        builder = createNotificationChannel();         // 1) canal + builder
        Notification notification = builder.build();   // 2) notification de progression
        startForeground(NOTIFICATION_ID, notification); // 3) passage au premier plan
    }

    // Cree le canal (obligatoire depuis Android 8) et prepare la notification
    @RequiresApi(api = Build.VERSION_CODES.O)
    private NotificationCompat.Builder createNotificationChannel() {

        notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        NotificationChannel channel =
                new NotificationChannel(CHANNEL_ID, "Téléchargements",
                        NotificationManager.IMPORTANCE_LOW);
        notificationManager.createNotificationChannel(channel);

        builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.stat_sys_download)
                .setContentTitle("Téléchargement")
                .setContentText("En cours...")
                .setOnlyAlertOnce(true)
                .setOngoing(true)
                .setPriority(NotificationCompat.PRIORITY_LOW);

        return builder;
    }

    // Appelee a chaque startForegroundService() : le travail se fait dans un Thread separe
    // pour ne pas bloquer le thread principal (UI)
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        String fileUrl = intent != null
                ? intent.getStringExtra("fileUrl")
                : null;

        if (fileUrl == null || fileUrl.isEmpty()) {
            stopSelf(startId);
            return START_NOT_STICKY;
        }

        new Thread(() -> {
            try {
                downloadFile(fileUrl);
            } finally {
                stopForeground(STOP_FOREGROUND_REMOVE);
                stopSelf(startId);
            }
        }).start();

        return START_NOT_STICKY;
    }

    // Telecharge le fichier par blocs et le sauvegarde dans .../files/Music/musique.mp3
    private void downloadFile(String fileUrl) {

        HttpURLConnection connection = null;
        File fichierTemporaire = null;
        boolean succes = false;

        try {
            // Preparer la connexion HTTP
            URL url = new URL(fileUrl);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(30000);
            connection.setInstanceFollowRedirects(true);

            // Verifier la reponse du serveur
            int codeHTTP = connection.getResponseCode();
            if (codeHTTP != HttpURLConnection.HTTP_OK) {
                throw new IOException("Erreur HTTP : " + codeHTTP);
            }

            // Taille totale, ou -1 si inconnue
            long tailleTotale = connection.getContentLengthLong();

            // Preparer le repertoire de destination
            File dossier = getExternalFilesDir(Environment.DIRECTORY_MUSIC);
            if (dossier == null
                    || (!dossier.exists() && !dossier.mkdirs())
                    || !dossier.isDirectory()) {
                throw new IOException("Stockage local indisponible");
            }

            File fichierFinal = new File(dossier, "musique.mp3");
            // Utiliser un fichier temporaire pendant le transfert
            fichierTemporaire = new File(dossier, "musique.mp3.part");

            // Telecharger le fichier par blocs
            long totalLu = 0;
            long derniereMaj = SystemClock.elapsedRealtime();

            try (
                    InputStream input = new BufferedInputStream(connection.getInputStream());
                    OutputStream output = new BufferedOutputStream(
                            new FileOutputStream(fichierTemporaire))
            ) {
                byte[] buffer = new byte[8192];
                int nbOctets;

                while ((nbOctets = input.read(buffer)) != -1) {

                    if (Thread.currentThread().isInterrupted()) {
                        throw new InterruptedIOException("Téléchargement interrompu");
                    }

                    // Enregistrer les octets telecharges
                    output.write(buffer, 0, nbOctets);
                    totalLu += nbOctets;

                    // Mettre a jour la progression (au maximum toutes les 500 ms)
                    long maintenant = SystemClock.elapsedRealtime();
                    if (maintenant - derniereMaj >= 500) {
                        if (tailleTotale > 0) {
                            int progression = (int) Math.min(100, totalLu * 100L / tailleTotale);
                            builder.setContentText("Téléchargement : " + progression + "%");
                            builder.setProgress(100, progression, false);
                        } else {
                            // Taille inconnue : progression indeterminee
                            builder.setContentText("Téléchargement en cours...");
                            builder.setProgress(0, 0, true);
                        }
                        notificationManager.notify(NOTIFICATION_ID, builder.build());
                        derniereMaj = maintenant;
                    }
                }
            }

            // Verifier le telechargement
            if (totalLu == 0) {
                throw new IOException("Le fichier téléchargé est vide");
            }
            if (tailleTotale >= 0 && totalLu != tailleTotale) {
                throw new IOException("Téléchargement incomplet");
            }

            // Remplacer le fichier final uniquement apres un telechargement complet
            Files.move(
                    fichierTemporaire.toPath(),
                    fichierFinal.toPath(),
                    StandardCopyOption.REPLACE_EXISTING
            );
            succes = true;
            Log.i(TAG, "Fichier enregistré : " + fichierFinal.getAbsolutePath());

        } catch (Exception e) {
            Log.e(TAG, "Échec du téléchargement", e);
        } finally {
            // Fermer la connexion reseau
            if (connection != null) {
                connection.disconnect();
            }

            // Supprimer un eventuel fichier partiel
            if (!succes && fichierTemporaire != null && fichierTemporaire.exists()) {
                if (!fichierTemporaire.delete()) {
                    Log.w(TAG, "Suppression du fichier partiel impossible");
                }
            }

            // Publier une notification de resultat
            try {
                // Detacher la notification du Foreground Service
                // afin de la conserver apres l'arret du service
                stopForeground(STOP_FOREGROUND_DETACH);
                builder.setProgress(0, 0, false)
                        .setOngoing(false)
                        .setAutoCancel(true);

                if (succes) {
                    // Ouvrir LecteurActivity en touchant la notification de fin
                    Intent intent = new Intent(this, LecteurActivity.class);
                    PendingIntent pendingIntent = PendingIntent.getActivity(
                            this,
                            0,
                            intent,
                            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                    );
                    builder.setContentTitle("Téléchargement terminé")
                            .setContentText("Appuyez pour écouter le fichier")
                            .setSmallIcon(android.R.drawable.stat_sys_download_done)
                            .setContentIntent(pendingIntent);
                } else {
                    builder.setContentTitle("Échec du téléchargement")
                            .setContentText("Impossible de récupérer le fichier")
                            .setSmallIcon(android.R.drawable.stat_notify_error)
                            .setContentIntent(null);
                }
                notificationManager.notify(NOTIFICATION_ID, builder.build());

            } catch (Exception e) {
                Log.e(TAG, "Erreur de notification", e);
            }
        }
    }
}
