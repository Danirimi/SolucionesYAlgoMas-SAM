package com.example.sam.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sam.data.local.entity.UserEntity
import com.example.sam.data.local.entity.UserRole
import com.example.sam.ui.viewmodel.LoginViewModel
import com.example.sam.ui.viewmodel.ShopViewModel

@Composable
fun SamApp(
    modifier: Modifier = Modifier,
    login: LoginViewModel = viewModel(),
    shop: ShopViewModel = viewModel()
) {
    val loginState by login.uiState.collectAsStateWithLifecycle()
    val user = loginState.user

    if (user == null) {
        LoginScreen(modifier, loginState, login::onEmailChange, login::onPasswordChange, login::login)
    } else {
        Box(modifier.fillMaxSize().padding(16.dp)) {
            key(user.id) { Home(user, shop, login::logout) }
        }
    }
}

@Composable
private fun Home(user: UserEntity, shop: ShopViewModel, onLogout: () -> Unit) {
    val state by shop.state.collectAsStateWithLifecycle()
    var section by rememberSaveable { mutableStateOf("inicio") }
    LaunchedEffect(user.id) { shop.load(user) }

    when {
        user.role != UserRole.ADMIN -> OrdersScreen(user, state, shop, onBack = null, onLogout = onLogout)
        section == "clientes" -> CustomersScreen(state.customers, { shop.saveCustomer(user, it) }) { section = "inicio" }
        section == "ordenes" -> OrdersScreen(user, state, shop, { section = "inicio" }, onLogout)
        else -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Header("Hola, ${user.name}", "Cerrar sesión", onLogout)
            ItemCard("Clientes", "${state.customers.count { it.isActive }} activos") { section = "clientes" }
            ItemCard("Órdenes de reparación", "${state.orders.size} en total") { section = "ordenes" }
        }
    }
}
