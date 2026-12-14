package com.example.proyectoapp.data.remote

import com.example.proyectoapp.data.remote.dto.ExternalPostDto
import com.example.proyectoapp.data.remote.dto.JwtResponse
import com.example.proyectoapp.data.remote.dto.LoginRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

data class ClienteDto(
    val id: Long? = null,
    val nombre: String,
    val correo: String
)

data class CompraDto(
    val id: Long? = null,
    val idCliente: Long,
    val idProducto: Long,
    val cantidad: Int
)

data class SolicitudColaboracionDto(
    val nombre: String,
    val correo: String,
    val telefono: String,
    val tipoSolicitud: String,
    val mensaje: String,
    val aceptaPrivacidad: Boolean
)

data class ProductoServicioDto(
    val id: Long,
    val nombre: String,
    val descripcion: String,
    val precioReferencial: Double,
    val imagenUrl: String?
)

interface ApiService {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<JwtResponse>

    @GET("productos")
    suspend fun getProductos(): Response<List<ProductoServicioDto>>

    // Guardar en MySQL (bd_cliente -> tabla cliente)
    @POST("clientes")
    suspend fun enviarSolicitud(@Body cliente: ClienteDto): Response<ClienteDto>

    // Guardar en MySQL (bd_compra -> tabla compra)
    @POST("compras")
    suspend fun crearCompra(@Body compra: CompraDto): Response<CompraDto>

    // Consumo de API externa de novedades CORPALIV / Alba Lab
    @GET("https://gist.githubusercontent.com/DXNYER/04c40753ea612601795e214d31b70c30/raw/novedades_corpaliv.json")
    suspend fun getNovedadesExternas(): Response<List<ExternalPostDto>>
}