package com.example.tp7;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.OnConflictStrategy;
import androidx.annotation.Nullable;

@Dao
public interface UserDao {

    // Insertion d'un utilisateur
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long addUser(User user);

    // Recherche d'un utilisateur par email
    @Nullable
    @Query("SELECT * FROM USERS WHERE EMAIL = :email")
    User getUser(String email);
}
