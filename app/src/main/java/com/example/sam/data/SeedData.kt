package com.example.sam.data

import com.example.sam.data.local.dao.UserDao
import com.example.sam.data.local.entity.UserEntity
import com.example.sam.data.local.entity.UserRole

/** Usuarios de prueba. Solo se crean en compilaciones de depuración. */
object SeedData {
    suspend fun insertTestUsers(users: UserDao) {
        add(users, "Administrador", "admin@sam.test", "admin123", UserRole.ADMIN)
        add(users, "Técnico de prueba", "tecnico@sam.test", "tecnico123", UserRole.TECNICO)
    }

    private suspend fun add(users: UserDao, name: String, email: String, password: String, role: UserRole) {
        if (users.findByEmail(email) != null) return
        users.insert(
            UserEntity(name = name, email = email, phone = "", passwordHash = PasswordHasher.hash(password), role = role)
        )
    }
}
