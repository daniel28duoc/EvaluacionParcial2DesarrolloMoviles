package com.example.proyectoapp.ui.screens.service

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectoapp.data.remote.ClienteDto
import com.example.proyectoapp.data.remote.CompraDto
import com.example.proyectoapp.data.remote.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ServiceFormViewModel : ViewModel() {

    private val _clientName = MutableStateFlow("")
    val clientName: StateFlow<String> = _clientName.asStateFlow()

    private val _quantity = MutableStateFlow("")
    val quantity: StateFlow<String> = _quantity.asStateFlow()

    private val _selectedDate = MutableStateFlow("")
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _isExpressService = MutableStateFlow(false)
    val isExpressService: StateFlow<Boolean> = _isExpressService.asStateFlow()

    private val _acceptTerms = MutableStateFlow(false)
    val acceptTerms: StateFlow<Boolean> = _acceptTerms.asStateFlow()

    private val _nameError = MutableStateFlow<String?>(null)
    val nameError: StateFlow<String?> = _nameError.asStateFlow()

    private val _quantityError = MutableStateFlow<String?>(null)
    val quantityError: StateFlow<String?> = _quantityError.asStateFlow()

    private val _formValid = MutableStateFlow(false)
    val formValid: StateFlow<Boolean> = _formValid.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isSuccess = MutableStateFlow(false)
    val isSuccess: StateFlow<Boolean> = _isSuccess.asStateFlow()

    fun onNameChanged(newName: String) {
        _clientName.value = newName
        _nameError.value = if (newName.isBlank()) "El nombre del cliente no puede estar vacío" else null
        validateForm()
    }

    fun onQuantityChanged(newQty: String) {
        _quantity.value = newQty
        val intVal = newQty.toIntOrNull()
        _quantityError.value = when {
            newQty.isBlank() -> "La cantidad es obligatoria"
            intVal == null || intVal <= 0 -> "Debe ser un número entero mayor a 0"
            else -> null
        }
        validateForm()
    }

    fun onDateChanged(newDate: String) {
        _selectedDate.value = newDate
        validateForm()
    }

    fun onExpressChanged(isExpress: Boolean) {
        _isExpressService.value = isExpress
    }

    fun onTermsChanged(accepted: Boolean) {
        _acceptTerms.value = accepted
        validateForm()
    }

    private fun validateForm() {
        _formValid.value = _clientName.value.isNotBlank() &&
                _nameError.value == null &&
                _quantity.value.toIntOrNull() != null &&
                _quantityError.value == null &&
                _selectedDate.value.isNotBlank() &&
                _acceptTerms.value
    }

    fun registrarPedidoEnMySQL(onSuccess: (String) -> Unit) {
        viewModelScope.launch {
            _isSaving.value = true
            _statusMessage.value = null
            _isSuccess.value = false
            try {
                // 1. Registrar o asegurar cliente en bd_cliente para tener un idCliente válido
                val prioridad = if (_isExpressService.value) "EXPRESS" else "NORMAL"
                val clienteResp = RetrofitClient.instance.enviarSolicitud(
                    ClienteDto(
                        nombre = _clientName.value,
                        correo = "Pedido [$prioridad] - Entrega: ${_selectedDate.value}"
                    )
                )
                val idClienteCreado = clienteResp.body()?.id ?: 1L

                // 2. Obtener un producto válido de bd_producto (ID 1 por defecto)
                val productosResp = RetrofitClient.instance.getProductos()
                val idProductoValido = productosResp.body()?.firstOrNull()?.id ?: 1L

                // 3. Guardar el pedido en bd_compra
                val compraResp = RetrofitClient.instance.crearCompra(
                    CompraDto(
                        idCliente = idClienteCreado,
                        idProducto = idProductoValido,
                        cantidad = _quantity.value.toIntOrNull() ?: 1
                    )
                )

                if (compraResp.isSuccessful) {
                    val msg = "Pedido guardado correctamente en bd_compra (ID: ${compraResp.body()?.id ?: "OK"})"
                    _isSuccess.value = true
                    _statusMessage.value = msg
                    onSuccess(msg)
                } else {
                    _isSuccess.value = false
                    _statusMessage.value = "Error al guardar compra (${compraResp.code()}). Verifica el stock en bd_producto."
                }
            } catch (e: Exception) {
                _isSuccess.value = false
                _statusMessage.value = "Error de red: ${e.localizedMessage}"
            } finally {
                _isSaving.value = false
            }
        }
    }
}