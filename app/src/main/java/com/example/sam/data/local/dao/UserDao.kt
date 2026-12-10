package com.example.sam.data.local.dao
import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import com.example.sam.data.local.entity.UserEntity


@Dao
interface UserDao {
    @Insert
    suspend fun insert(user: UserEntity)

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun findByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE role = 'TECNICO' AND isActive = 1 ORDER BY name")
    suspend fun getTechnicians(): List<UserEntity>
}