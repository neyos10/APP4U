package com.example.yourapplication4inscription.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Room Entity representing User table in local database
 * Used for offline storage of user information
 */
@Entity(tableName = "users")
public class UserEntity {
    @PrimaryKey
    private int id;
    
    private String name;
    private String email;
    private String token;
    private String bacDocument;
    private String cinDocument;
    private String createdAt;
    private String updatedAt;

    public UserEntity() {
    }

    public UserEntity(int id, String name, String email, String token) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.token = token;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getBacDocument() {
        return bacDocument;
    }

    public void setBacDocument(String bacDocument) {
        this.bacDocument = bacDocument;
    }

    public String getCinDocument() {
        return cinDocument;
    }

    public void setCinDocument(String cinDocument) {
        this.cinDocument = cinDocument;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }
}




