package com.example.sam.data.repository

import com.example.sam.data.local.dao.ServiceTicketDetailDao
import com.example.sam.data.local.dao.ServiceTicketHeaderDao
import com.example.sam.data.local.entity.ServiceTicketDetailEntity
import com.example.sam.data.local.entity.ServiceTicketHeaderEntity

/** Punto único de acceso a las órdenes y sus cobros. */
class OrderRepository(
    private val headerDao: ServiceTicketHeaderDao,
    private val detailDao: ServiceTicketDetailDao
) {
    suspend fun getAll(): List<ServiceTicketHeaderEntity> = headerDao.getAll()

    suspend fun getByTechnician(technicianId: Long): List<ServiceTicketHeaderEntity> =
        headerDao.getByTechnician(technicianId)

    suspend fun create(order: ServiceTicketHeaderEntity) = headerDao.insert(order)

    suspend fun update(order: ServiceTicketHeaderEntity) = headerDao.update(order)

    suspend fun getDetails(orderId: Long): List<ServiceTicketDetailEntity> = detailDao.getByTicket(orderId)

    suspend fun addDetail(detail: ServiceTicketDetailEntity) = detailDao.insert(detail)

    suspend fun deleteDetail(detail: ServiceTicketDetailEntity) = detailDao.delete(detail)
}
