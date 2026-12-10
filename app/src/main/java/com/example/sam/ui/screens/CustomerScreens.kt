package com.example.sam.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.sam.data.local.entity.CustomerEntity

@Composable
fun CustomersScreen(customers: List<CustomerEntity>, onSave: (CustomerEntity) -> Unit, onBack: () -> Unit) {
    // null: lista; 0: cliente nuevo; otro valor: cliente en edición
    var editingId by rememberSaveable { mutableStateOf<Long?>(null) }
    BackHandler { if (editingId == null) onBack() else editingId = null }

    val id = editingId
    if (id != null) {
        CustomerForm(customers.find { it.id == id }, { onSave(it); editingId = null }, { editingId = null })
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Header("Clientes", "Volver", onBack)
        Button(onClick = { editingId = 0L }, modifier = Modifier.fillMaxWidth()) { Text("Agregar cliente") }
        if (customers.isEmpty()) Text("Todavía no hay clientes.")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(customers, key = { it.id }) { customer ->
                ItemCard(
                    customer.name + if (customer.isActive) "" else " (inactivo)",
                    "${customer.phone}  ${customer.email}"
                ) { editingId = customer.id }
            }
        }
    }
}

@Composable
private fun CustomerForm(customer: CustomerEntity?, onSave: (CustomerEntity) -> Unit, onCancel: () -> Unit) {
    var name by rememberSaveable { mutableStateOf(customer?.name.orEmpty()) }
    var phone by rememberSaveable { mutableStateOf(customer?.phone.orEmpty()) }
    var email by rememberSaveable { mutableStateOf(customer?.email.orEmpty()) }
    var address by rememberSaveable { mutableStateOf(customer?.address.orEmpty()) }
    var active by rememberSaveable { mutableStateOf(customer?.isActive ?: true) }

    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Header(if (customer == null) "Nuevo cliente" else "Editar cliente", "Cancelar", onCancel)
        Field("Nombre", name, { name = it })
        Field("Teléfono", phone, { phone = it }, KeyboardType.Phone)
        Field("Correo", email, { email = it }, KeyboardType.Email)
        Field("Dirección", address, { address = it })
        if (customer != null) {
            OutlinedButton(onClick = { active = !active }) {
                Text(if (active) "Activo (tocar para desactivar)" else "Inactivo (tocar para activar)")
            }
        }
        Button(
            enabled = name.isNotBlank() && phone.isNotBlank(),
            onClick = {
                onSave(CustomerEntity(customer?.id ?: 0, name.trim(), phone.trim(), email.trim(), address.trim(), active))
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Guardar cliente") }
    }
}
