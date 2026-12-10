package com.example.hvackservice.data.local.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(
    tableName = "customers"
)
data class CustomerEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val name: String,
    val phone: String,
    val email: String,
    val address: String,
    val isActive: Boolean = true
)