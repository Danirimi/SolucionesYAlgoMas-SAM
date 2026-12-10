package com.example.hvackservice.data.local.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import com.example.hvackservice.data.local.entity.ServiceTicketDetailEntity

@Dao
interface ServiceTicketDetailDao {
    @Insert
    suspend fun insert(detail: ServiceTicketDetailEntity)

    @Update
    suspend fun update(detail: ServiceTicketDetailEntity)

    @Delete
    suspend fun delete(detail: ServiceTicketDetailEntity)

    @Query(
        "SELECT * FROM service_ticket_details " +
                "WHERE ticketHeaderId = :ticketHeaderId"
    )
    suspend fun getByTicket(
        ticketHeaderId: Long
    ): List<ServiceTicketDetailEntity>
}