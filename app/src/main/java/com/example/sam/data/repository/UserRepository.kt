package com.example.sam.data.repository

import com.example.sam.data.local.dao.UserDao
import com.example.sam.data.local.entity.UserEntity

/** Punto único de acceso a los usuarios; oculta el DAO al ViewModel. */
class UserRepository(private val userDao: UserDao) {
    suspend fun findByEmail(email: String): UserEntity? = userDao.findByEmail(email)

    suspend fun getTechnicians(): List<UserEntity> = userDao.getTechnicians()

    suspend fun insert(user: UserEntity) = userDao.insert(user)
}
