package com.example.sam.data.repository

import com.example.sam.data.local.dao.CustomerDao
import com.example.sam.data.local.entity.CustomerEntity

/** Punto único de acceso a los clientes; oculta el DAO al ViewModel. */
class CustomerRepository(private val customerDao: CustomerDao) {
    suspend fun getAll(): List<CustomerEntity> = customerDao.getAll()

    /** Inserta si es nuevo (id 0) o actualiza si ya existe. */
    suspend fun save(customer: CustomerEntity) {
        if (customer.id == 0L) customerDao.insert(customer) else customerDao.update(customer)
    }
}
