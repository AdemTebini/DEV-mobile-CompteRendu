package com.example.spotytn;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import java.util.ArrayList;
import java.util.Random;

// Service démarré "Lieu du jour" (même principe que le DownloadService du TP9) :
// il choisit un lieu au hasard dans SQLite et affiche une notification
// "Découvre aujourd'hui : ...". Un clic sur la notification ouvre DetailActivity.
public class LieuDuJourService extends Service {

    private static final String CHANNEL_ID = "lieu_du_jour";
    private static final int NOTIFICATION_ID = 1;

    // Service démarré (startService), pas lié : onBind retourne null
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        // Le canal de notification est obligatoire depuis Android 8 (API 26)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            createNotificationChannel();
        }
    }

    // Appelée à chaque startService(...)
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        // Le travail se fait dans un Thread pour ne pas bloquer l'interface
        new Thread(() -> {
            try {
                showLieuDuJour();
            } catch (Exception e) {
                Log.e("LieuDuJourService", "Erreur : " + e.getMessage());
            } finally {
                stopSelf(startId);   // travail terminé : le service s'arrête
            }
        }).start();

        return START_NOT_STICKY;
    }

    private void showLieuDuJour() {

        // 1) Lire tous les lieux dans SQLite
        MonOpenHelper helper = new MonOpenHelper(this);
        SQLiteDatabase db = helper.getReadableDatabase();
        ArrayList<Place> places = MonOpenHelper.getPlaces(db, false, "");
        helper.close();

        if (places.isEmpty()) {
            return;   // aucun lieu : pas de notification
        }

        // 2) Choisir un lieu au hasard
        Place place = places.get(new Random().nextInt(places.size()));

        // 3) Ce qui s'ouvre quand on touche la notification : DetailActivity
        Intent detailIntent = new Intent(this, DetailActivity.class);
        detailIntent.putExtra("placeId", place.getId());

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                0,
                detailIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        // 4) Construire et afficher la notification (comme le TP9)
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_map)
                .setContentTitle("Lieu du jour")
                .setContentText("Découvre aujourd'hui : " + place.getName()
                        + " (" + place.getRegion() + ")")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);   // la notification disparaît après le clic

        NotificationManager manager = getSystemService(NotificationManager.class);
        manager.notify(NOTIFICATION_ID, builder.build());
    }

    private void createNotificationChannel() {
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "Lieu du jour",
                NotificationManager.IMPORTANCE_DEFAULT);
        channel.setDescription("Propose un lieu à découvrir chaque jour");

        NotificationManager manager = getSystemService(NotificationManager.class);
        manager.createNotificationChannel(channel);
    }
}
