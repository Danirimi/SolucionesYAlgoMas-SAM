package com.example.sam.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sam.data.local.database.DatabaseProvider
import com.example.sam.data.local.entity.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ShopState(
    val customers: List<CustomerEntity> = emptyList(),
    val technicians: List<UserEntity> = emptyList(),
    val orders: List<ServiceTicketHeaderEntity> = emptyList(),
    val details: List<ServiceTicketDetailEntity> = emptyList()
)

class ShopViewModel(application: Application) : AndroidViewModel(application) {
    private val db = DatabaseProvider.getDatabase(application)
    private val _state = MutableStateFlow(ShopState())
    val state = _state.asStateFlow()

    /** El técnico solo ve las órdenes que tiene asignadas. */
    fun load(user: UserEntity) = viewModelScope.launch {
        val orders = if (user.role == UserRole.ADMIN) db.serviceTicketHeaderDao().getAll()
        else db.serviceTicketHeaderDao().getByTechnician(user.id)
        _state.update {
            it.copy(
                customers = db.customerDao().getAll(),
                technicians = db.userDao().getTechnicians(),
                orders = orders
            )
        }
    }

    fun saveCustomer(user: UserEntity, customer: CustomerEntity) = viewModelScope.launch {
        if (customer.id == 0L) db.customerDao().insert(customer) else db.customerDao().update(customer)
        load(user)
    }

    fun createOrder(user: UserEntity, order: ServiceTicketHeaderEntity) = viewModelScope.launch {
        db.serviceTicketHeaderDao().insert(order)
        load(user)
    }

    fun updateOrder(user: UserEntity, order: ServiceTicketHeaderEntity) = viewModelScope.launch {
        db.serviceTicketHeaderDao().update(order)
        load(user)
    }

    fun loadDetails(orderId: Long) = viewModelScope.launch {
        _state.update { it.copy(details = db.serviceTicketDetailDao().getByTicket(orderId)) }
    }

    fun addDetail(detail: ServiceTicketDetailEntity) = viewModelScope.launch {
        db.serviceTicketDetailDao().insert(detail)
        loadDetails(detail.ticketHeaderId)
    }

    fun deleteDetail(detail: ServiceTicketDetailEntity) = viewModelScope.launch {
        db.serviceTicketDetailDao().delete(detail)
        loadDetails(detail.ticketHeaderId)
    }
}
