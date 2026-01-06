package com.example.yourapplication4inscription.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

/**
 * Data Access Object (DAO) for UserEntity operations
 * Provides methods to interact with the users table
 */
@Dao
public interface UserDao {
    
    /**
     * Insert a new user or replace if exists
     * @param user UserEntity to insert
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertUser(UserEntity user);
    
    /**
     * Update an existing user
     * @param user UserEntity to update
     */
    @Update
    void updateUser(UserEntity user);
    
    /**
     * Delete a user
     * @param user UserEntity to delete
     */
    @Delete
    void deleteUser(UserEntity user);
    
    /**
     * Get user by ID
     * @param id User ID
     * @return UserEntity if found, null otherwise
     */
    @Query("SELECT * FROM users WHERE id = :id")
    UserEntity getUserById(int id);
    
    /**
     * Get user by email
     * @param email User email
     * @return UserEntity if found, null otherwise
     */
    @Query("SELECT * FROM users WHERE email = :email")
    UserEntity getUserByEmail(String email);
    
    /**
     * Get all users
     * @return List of all UserEntity objects
     */
    @Query("SELECT * FROM users")
    List<UserEntity> getAllUsers();
    
    /**
     * Delete all users
     */
    @Query("DELETE FROM users")
    void deleteAllUsers();
    
    /**
     * Get the current logged-in user (assuming single user app)
     * @return First user in database or null
     */
    @Query("SELECT * FROM users LIMIT 1")
    UserEntity getCurrentUser();
}




