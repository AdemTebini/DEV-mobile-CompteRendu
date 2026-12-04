package com.example.spotytn;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

// Gestion de la base SQLite (même principe que le TP7)
// 2 tables : USERS (comptes) et PLACES (lieux)
public class MonOpenHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "spoty.db";
    private static final int DATABASE_VERSION = 2;   // 2 : ajout de la colonne IMAGE

    public MonOpenHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE USERS ("
                + "EMAIL TEXT PRIMARY KEY NOT NULL, "
                + "FIRSTNAME TEXT, "
                + "LASTNAME TEXT, "
                + "PASSWORD TEXT)");

        db.execSQL("CREATE TABLE PLACES ("
                + "ID INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "NAME TEXT NOT NULL, "
                + "CATEGORY TEXT, "
                + "REGION TEXT, "
                + "DESCRIPTION TEXT, "
                + "FAVORITE INTEGER DEFAULT 0, "
                + "IMAGE TEXT)");   // nom du fichier photo (on ne stocke pas l'image elle-même)

        // Quelques lieux de départ (sans photo : image par défaut) pour que la liste ne soit pas vide
        addPlace(db, "Sidi Bou Said", "Monument", "Tunis",
                "Village bleu et blanc au-dessus de la mer.");
        addPlace(db, "Amphithéâtre d'El Jem", "Monument", "Mahdia",
                "Grand amphithéâtre romain, classé à l'UNESCO.");
        addPlace(db, "Borj El Kebir", "Monument", "Mahdia",
                "Fort du XVIe siècle avec une belle vue sur la mer.");
        addPlace(db, "Plage de Mahdia", "Plage", "Mahdia",
                "Sable blanc et eau turquoise.");
        addPlace(db, "Plage de Hammamet", "Plage", "Nabeul",
                "Une des plages les plus connues de Tunisie.");
        addPlace(db, "Café des Délices", "Café", "Tunis",
                "Café en terrasse avec vue sur le golfe de Tunis.");
        addPlace(db, "Lac Ichkeul", "Nature", "Bizerte",
                "Parc national, refuge des oiseaux migrateurs.");
        addPlace(db, "Oasis de Chebika", "Nature", "Tozeur",
                "Oasis de montagne avec cascade et palmiers.");
        addPlace(db, "Ribat de Monastir", "Monument", "Monastir",
                "Forteresse au bord de la mer.");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS USERS");
        db.execSQL("DROP TABLE IF EXISTS PLACES");
        onCreate(db);
    }

    // ---------------- USERS (copié du TP7) ----------------

    public static int addUser(SQLiteDatabase db, User user) {

        ContentValues values = new ContentValues();
        values.put("EMAIL", user.getEmail());
        values.put("FIRSTNAME", user.getFirstname());
        values.put("LASTNAME", user.getLastname());
        values.put("PASSWORD", user.getPassword());

        long result = db.insert("USERS", null, values);

        if (result == -1) {
            return 0;
        } else {
            return 1;
        }
    }

    public static User getUser(SQLiteDatabase db, String email) {

        Cursor cursor = db.query("USERS",
                new String[]{"EMAIL", "FIRSTNAME", "LASTNAME", "PASSWORD"},
                "EMAIL = ?", new String[]{email},
                null, null, null);

        User user = null;

        if (cursor.moveToFirst()) {
            user = new User(
                    cursor.getString(cursor.getColumnIndexOrThrow("EMAIL")),
                    cursor.getString(cursor.getColumnIndexOrThrow("FIRSTNAME")),
                    cursor.getString(cursor.getColumnIndexOrThrow("LASTNAME")),
                    cursor.getString(cursor.getColumnIndexOrThrow("PASSWORD")));
        }

        cursor.close();
        return user;
    }

    // ---------------- PLACES ----------------

    // Ajoute un lieu sans photo
    public static long addPlace(SQLiteDatabase db, String name, String category,
                                String region, String description) {
        return addPlace(db, name, category, region, description, null);
    }

    // Ajoute un lieu. "image" = nom du fichier photo, ou null.
    // Retourne l'ID du lieu, ou -1 en cas d'erreur
    public static long addPlace(SQLiteDatabase db, String name, String category,
                                String region, String description, String image) {

        ContentValues values = new ContentValues();
        values.put("NAME", name);
        values.put("CATEGORY", category);
        values.put("REGION", region);
        values.put("DESCRIPTION", description);
        values.put("FAVORITE", 0);
        values.put("IMAGE", image);

        return db.insert("PLACES", null, values);
    }

    // Retourne la liste des lieux :
    // - onlyFavorites = true  -> seulement les favoris
    // - region non vide       -> seulement les lieux de ce gouvernorat
    public static ArrayList<Place> getPlaces(SQLiteDatabase db,
                                             boolean onlyFavorites, String region) {

        String selection = null;
        String[] args = null;

        if (onlyFavorites) {
            selection = "FAVORITE = 1";
        } else if (!region.isEmpty()) {
            selection = "REGION = ?";
            args = new String[]{region};
        }

        Cursor cursor = db.query("PLACES", null, selection, args,
                null, null, "NAME ASC");

        ArrayList<Place> list = new ArrayList<>();

        while (cursor.moveToNext()) {
            list.add(cursorToPlace(cursor));
        }

        cursor.close();
        return list;
    }

    // Retourne un seul lieu à partir de son ID (ou null s'il n'existe pas)
    public static Place getPlace(SQLiteDatabase db, int id) {

        Cursor cursor = db.query("PLACES", null, "ID = ?",
                new String[]{String.valueOf(id)}, null, null, null);

        Place place = null;

        if (cursor.moveToFirst()) {
            place = cursorToPlace(cursor);
        }

        cursor.close();
        return place;
    }

    // Ajoute / retire un lieu des favoris
    public static void setFavorite(SQLiteDatabase db, int id, boolean favorite) {

        ContentValues values = new ContentValues();
        values.put("FAVORITE", favorite ? 1 : 0);

        db.update("PLACES", values, "ID = ?", new String[]{String.valueOf(id)});
    }

    // Supprime un lieu
    public static void deletePlace(SQLiteDatabase db, int id) {
        db.delete("PLACES", "ID = ?", new String[]{String.valueOf(id)});
    }

    // Transforme la ligne courante du Cursor en objet Place
    private static Place cursorToPlace(Cursor cursor) {
        return new Place(
                cursor.getInt(cursor.getColumnIndexOrThrow("ID")),
                cursor.getString(cursor.getColumnIndexOrThrow("NAME")),
                cursor.getString(cursor.getColumnIndexOrThrow("CATEGORY")),
                cursor.getString(cursor.getColumnIndexOrThrow("REGION")),
                cursor.getString(cursor.getColumnIndexOrThrow("DESCRIPTION")),
                cursor.getInt(cursor.getColumnIndexOrThrow("FAVORITE")) == 1,
                cursor.getString(cursor.getColumnIndexOrThrow("IMAGE")));
    }
}
