package com.example.sam.data.local.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import com.example.sam.data.local.entity.ServiceTicketHeaderEntity

@Dao
interface ServiceTicketHeaderDao {
    @Insert
    suspend fun insert(header: ServiceTicketHeaderEntity): Long

    @Update
    suspend fun update(header: ServiceTicketHeaderEntity)

    @Delete
    suspend fun delete(header: ServiceTicketHeaderEntity)

    @Query("SELECT * FROM service_ticket_headers ORDER BY createdAt DESC")
    suspend fun getAll(): List<ServiceTicketHeaderEntity>

    @Query("SELECT * FROM service_ticket_headers WHERE assignedTechnicianId = :technicianId ORDER BY createdAt DESC")
    suspend fun getByTechnician(technicianId: Long): List<ServiceTicketHeaderEntity>

    @Query("SELECT * FROM service_ticket_headers WHERE id = :ticketId")
    suspend fun getById(ticketId: Long): ServiceTicketHeaderEntity?
}
