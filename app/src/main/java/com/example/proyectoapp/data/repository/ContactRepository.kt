package com.example.proyectoapp.data.repository

import com.example.proyectoapp.data.local.ContactDao
import com.example.proyectoapp.data.local.ContactEntity
import com.example.proyectoapp.data.remote.ClienteDto
import com.example.proyectoapp.data.remote.RetrofitClient
import kotlinx.coroutines.flow.Flow

class ContactRepository(private val contactDao: ContactDao) {

    suspend fun saveContact(contact: ContactEntity) {
        // 1. Guarda respaldo local en SQLite (Room)
        contactDao.insertContact(contact)

        // 2. Envía el cliente al API Gateway (POST http://10.0.2.2:9090/clientes -> MySQL bd_cliente)
        val response = RetrofitClient.instance.enviarSolicitud(
            ClienteDto(
                nombre = contact.name,
                correo = contact.email
            )
        )

        if (!response.isSuccessful) {
            throw Exception("Error al guardar en MySQL (HTTP ${response.code()})")
        }
    }

    fun getAllContacts(): Flow<List<ContactEntity>> = contactDao.getAllContacts()
}