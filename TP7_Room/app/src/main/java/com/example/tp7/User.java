package com.example.tp7;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;

@Entity(tableName = "USERS")
public class User {

    // Attributs
    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "EMAIL")
    private String email;

    @ColumnInfo(name = "FIRSTNAME")
    private String firstname;

    @ColumnInfo(name = "LASTNAME")
    private String lastname;

    @ColumnInfo(name = "PASSWORD")
    private String password;

    // Constructeur
    public User(@NonNull String email, String firstname,
                String lastname, String password) {

        this.email = email;
        this.firstname = firstname;
        this.lastname = lastname;
        this.password = password;
    }

    // Getters
    @NonNull
    public String getEmail() {
        return email;
    }

    public String getFirstname() {
        return firstname;
    }

    public String getLastname() {
        return lastname;
    }

    public String getPassword() {
        return password;
    }

    // Setters
    public void setEmail(@NonNull String email) {
        this.email = email;
    }

    public void setFirstname(String firstname) {
        this.firstname = firstname;
    }

    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
