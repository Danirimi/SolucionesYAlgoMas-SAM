package com.example.sam.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.sam.data.local.entity.*
import com.example.sam.ui.viewmodel.ShopState
import com.example.sam.ui.viewmodel.ShopViewModel

@Composable
fun OrdersScreen(user: UserEntity, state: ShopState, shop: ShopViewModel, onBack: (() -> Unit)?, onLogout: () -> Unit) {
    // null: lista; 0: orden nueva; otro valor: detalle de la orden
    var selectedId by rememberSaveable { mutableStateOf<Long?>(null) }
    val isAdmin = user.role == UserRole.ADMIN
    BackHandler(enabled = selectedId != null || onBack != null) {
        if (selectedId != null) selectedId = null else onBack?.invoke()
    }

    val selected = state.orders.find { it.id == selectedId }
    when {
        selectedId == 0L -> OrderForm(
            state.customers.filter { it.isActive },
            onSave = { shop.createOrder(user, it); selectedId = null },
            onCancel = { selectedId = null }
        )
        selected != null -> OrderDetail(user, selected, state, shop) { selectedId = null }
        else -> Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (onBack != null) Header("Órdenes", "Volver", onBack)
            else Header("Mis órdenes", "Cerrar sesión", onLogout)
            if (isAdmin) {
                Button(onClick = { selectedId = 0L }, modifier = Modifier.fillMaxWidth()) { Text("Crear orden") }
            }
            if (state.orders.isEmpty()) Text("No hay órdenes.")
            state.orders.forEach { order ->
                val customer = state.customers.find { it.id == order.customerId }?.name.orEmpty()
                ItemCard(
                    "#${order.id} ${order.deviceType} ${order.brand}",
                    "$customer · ${order.status.label}"
                ) { selectedId = order.id }
            }
        }
    }
}

@Composable
private fun OrderForm(
    customers: List<CustomerEntity>,
    onSave: (ServiceTicketHeaderEntity) -> Unit,
    onCancel: () -> Unit
) {
    var customerId by rememberSaveable { mutableStateOf<Long?>(null) }
    var type by rememberSaveable { mutableStateOf("") }
    var brand by rememberSaveable { mutableStateOf("") }
    var model by rememberSaveable { mutableStateOf("") }
    var serial by rememberSaveable { mutableStateOf("") }
    var problem by rememberSaveable { mutableStateOf("") }

    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Header("Nueva orden", "Cancelar", onCancel)
        if (customers.isEmpty()) Text("Primero agregue un cliente.")
        Picker(customers.find { it.id == customerId }?.name ?: "Elegir cliente", customers, { it.name }) {
            customerId = it.id
        }
        Picker(type.ifEmpty { "Elegir tipo de equipo" }, listOf("Computadora", "Portátil", "Celular", "Tableta", "Otro"), { it }) {
            type = it
        }
        Field("Marca", brand, { brand = it })
        Field("Modelo", model, { model = it })
        Field("Número de serie (opcional)", serial, { serial = it })
        Field("Problema reportado", problem, { problem = it })
        Button(
            enabled = customerId != null && type.isNotBlank() && brand.isNotBlank() && problem.isNotBlank(),
            onClick = {
                onSave(
                    ServiceTicketHeaderEntity(
                        customerId = customerId!!,
                        deviceType = type,
                        brand = brand.trim(),
                        model = model.trim(),
                        serialNumber = serial.trim(),
                        reportedProblem = problem.trim(),
                        createdAt = System.currentTimeMillis()
                    )
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Guardar orden") }
    }
}

@Composable
private fun OrderDetail(
    user: UserEntity,
    order: ServiceTicketHeaderEntity,
    state: ShopState,
    shop: ShopViewModel,
    onBack: () -> Unit
) {
    LaunchedEffect(order.id) { shop.loadDetails(order.id) }
    val details = state.details.filter { it.ticketHeaderId == order.id }
    var description by rememberSaveable { mutableStateOf("") }
    var quantity by rememberSaveable { mutableStateOf("1") }
    var price by rememberSaveable { mutableStateOf("") }
    val parsedQuantity = quantity.toIntOrNull()?.takeIf { it > 0 }
    val parsedPrice = price.toLongOrNull()?.takeIf { it >= 0 }
    val technician = state.technicians.find { it.id == order.assignedTechnicianId }

    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Header("Orden #${order.id}", "Volver", onBack)
        Text("Cliente: ${state.customers.find { it.id == order.customerId }?.name.orEmpty()}")
        Text("Equipo: ${order.deviceType} ${order.brand} ${order.model}")
        if (order.serialNumber.isNotEmpty()) Text("Serie: ${order.serialNumber}")
        Text("Problema: ${order.reportedProblem}")

        if (user.role == UserRole.ADMIN) {
            Picker("Técnico: ${technician?.name ?: "sin asignar"}", state.technicians, { it.name }) {
                val status = if (order.status == TicketStatus.NUEVO) TicketStatus.ASIGNADO else order.status
                shop.updateOrder(user, order.copy(assignedTechnicianId = it.id, status = status))
            }
        }
        Picker("Estado: ${order.status.label}", TicketStatus.entries, { it.label }) {
            shop.updateOrder(user, order.copy(status = it))
        }

        HorizontalDivider()
        Text("Cobro", style = MaterialTheme.typography.titleMedium)
        details.forEach { detail ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${detail.quantity} × ${detail.description}: ₡${detail.quantity * detail.unitPrice}",
                    Modifier.weight(1f)
                )
                TextButton(onClick = { shop.deleteDetail(detail) }) { Text("Quitar") }
            }
        }
        Text("Total: ₡${details.sumOf { it.quantity * it.unitPrice }}", style = MaterialTheme.typography.titleLarge)

        Field("Descripción", description, { description = it })
        Field("Cantidad", quantity, { quantity = it }, KeyboardType.Number)
        Field("Precio unitario (₡)", price, { price = it }, KeyboardType.Number)
        Button(
            enabled = description.isNotBlank() && parsedQuantity != null && parsedPrice != null,
            onClick = {
                shop.addDetail(
                    ServiceTicketDetailEntity(
                        ticketHeaderId = order.id,
                        quantity = parsedQuantity!!,
                        description = description.trim(),
                        unitPrice = parsedPrice!!
                    )
                )
                description = ""
                quantity = "1"
                price = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Agregar al cobro") }
    }
}
