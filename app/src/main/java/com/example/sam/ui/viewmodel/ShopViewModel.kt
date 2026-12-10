package com.example.sam.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sam.data.local.database.DatabaseProvider
import com.example.sam.data.local.entity.*
import com.example.sam.data.repository.CustomerRepository
import com.example.sam.data.repository.OrderRepository
import com.example.sam.data.repository.UserRepository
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
    private val customers = CustomerRepository(db.customerDao())
    private val users = UserRepository(db.userDao())
    private val orders = OrderRepository(db.serviceTicketHeaderDao(), db.serviceTicketDetailDao())
    private val _state = MutableStateFlow(ShopState())
    val state = _state.asStateFlow()

    /** El técnico solo ve las órdenes que tiene asignadas. */
    fun load(user: UserEntity) = viewModelScope.launch {
        val userOrders = if (user.role == UserRole.ADMIN) orders.getAll()
        else orders.getByTechnician(user.id)
        _state.update {
            it.copy(
                customers = customers.getAll(),
                technicians = users.getTechnicians(),
                orders = userOrders
            )
        }
    }

    fun saveCustomer(user: UserEntity, customer: CustomerEntity) = viewModelScope.launch {
        customers.save(customer)
        load(user)
    }

    fun createOrder(user: UserEntity, order: ServiceTicketHeaderEntity) = viewModelScope.launch {
        orders.create(order)
        load(user)
    }

    fun updateOrder(user: UserEntity, order: ServiceTicketHeaderEntity) = viewModelScope.launch {
        orders.update(order)
        load(user)
    }

    fun loadDetails(orderId: Long) = viewModelScope.launch {
        _state.update { it.copy(details = orders.getDetails(orderId)) }
    }

    fun addDetail(detail: ServiceTicketDetailEntity) = viewModelScope.launch {
        orders.addDetail(detail)
        loadDetails(detail.ticketHeaderId)
    }

    fun deleteDetail(detail: ServiceTicketDetailEntity) = viewModelScope.launch {
        orders.deleteDetail(detail)
        loadDetails(detail.ticketHeaderId)
    }
}
