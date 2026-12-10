package com.example.hvackservice.data.local.database

import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.example.hvackservice.data.local.dao.CustomerDao
import com.example.hvackservice.data.local.dao.ServiceTicketDetailDao
import com.example.hvackservice.data.local.dao.ServiceTicketHeaderDao
import com.example.hvackservice.data.local.dao.UserDao
import com.example.hvackservice.data.local.entity.CustomerEntity
import com.example.hvackservice.data.local.entity.ServiceTicketDetailEntity
import com.example.hvackservice.data.local.entity.ServiceTicketHeaderEntity
import com.example.hvackservice.data.local.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        CustomerEntity::class,
        ServiceTicketHeaderEntity::class,
        ServiceTicketDetailEntity::class
    ],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun customerDao(): CustomerDao
    abstract fun serviceTicketHeaderDao(): ServiceTicketHeaderDao
    abstract fun serviceTicketDetailDao(): ServiceTicketDetailDao
}