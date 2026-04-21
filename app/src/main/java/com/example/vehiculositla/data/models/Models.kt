package com.example.vehiculositla.data.models

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    val success: Boolean,
    val message: String?,
    val data: T?
)

// ─── Auth ───────────────────────────────────────────────────────────────────

data class AuthResponse(
    val id: Int?,
    val matricula: String?,
    val nombre: String?,
    val apellido: String?,
    val correo: String?,
    val rol: String?,
    val grupo: String?,
    val fotoUrl: String?,
    val token: String?,
    val refreshToken: String?,
    val message: String?
)

data class RegisterRequest(val matricula: String)
data class ActivateRequest(val token: String, val contrasena: String)
data class LoginRequest(val matricula: String, val contrasena: String)
data class RefreshRequest(val refreshToken: String)
data class ForgotRequest(val matricula: String)
data class ChangePasswordRequest(val actual: String, val nueva: String)

// ─── User / Profile ──────────────────────────────────────────────────────────

data class UserProfile(
    val id: Int?,
    val matricula: String?,
    val nombre: String?,
    val apellido: String?,
    val correo: String?,
    val rol: String?,
    val grupo: String?,
    val fotoUrl: String?,
    val fechaRegistro: String?
)

// ─── Vehicles ────────────────────────────────────────────────────────────────

data class Vehicle(
    val id: Int?,
    @SerializedName("usuario_id") val usuarioId: Int?,
    val placa: String?,
    val chasis: String?,
    val marca: String?,
    val modelo: String?,
    val anio: Int?,
    @SerializedName("cantidad_ruedas") val cantidadRuedas: Int?,
    @SerializedName("foto_url") val fotoUrl: String?,
    @SerializedName("fecha_registro") val fechaRegistro: String?
)

data class VehicleDetail(
    val id: Int?,
    @SerializedName("usuario_id") val usuarioId: Int?,
    val placa: String?,
    val chasis: String?,
    val marca: String?,
    val modelo: String?,
    val anio: Int?,
    val cantidadRuedas: Int?,
    val fotoUrl: String?,
    val fechaRegistro: String?,
    val resumen: FinancialSummary?
)

data class FinancialSummary(
    val totalMantenimientos: Double?,
    val totalCombustible: Double?,
    val totalGastos: Double?,
    val totalIngresos: Double?,
    val totalInvertido: Double?,
    val balance: Double?
)

data class VehicleRequest(
    val placa: String,
    val chasis: String,
    val marca: String,
    val modelo: String,
    val anio: Int,
    val cantidadRuedas: Int
)

data class VehicleListResponse(
    val success: Boolean,
    val data: List<Vehicle>?,
    val total: Int?,
    val page: Int?,
    val limit: Int?
)

// ─── Maintenance ─────────────────────────────────────────────────────────────

data class Maintenance(
    val id: Int?,
    @SerializedName("vehiculo_id") val vehiculoId: Int?,
    val tipo: String?,
    val costo: Double?,
    val piezas: String?,
    val fecha: String?,
    val fotos: List<String>?
)

data class MaintenanceRequest(
    @SerializedName("vehiculo_id") val vehiculoId: Int,
    val tipo: String,
    val costo: Double,
    val piezas: String?,
    val fecha: String?
)

data class MaintenanceListResponse(
    val success: Boolean,
    val data: List<Maintenance>?,
    val total: Int?,
    val page: Int?,
    val limit: Int?
)

// ─── Fuel / Oil ──────────────────────────────────────────────────────────────

data class FuelRecord(
    val id: Int?,
    @SerializedName("vehiculo_id") val vehiculoId: Int?,
    val tipo: String?,
    val cantidad: Double?,
    val unidad: String?,
    val monto: Double?,
    val fecha: String?
)

data class FuelRequest(
    @SerializedName("vehiculo_id") val vehiculoId: Int,
    val tipo: String,
    val cantidad: Double,
    val unidad: String,
    val monto: Double
)

data class FuelListResponse(
    val success: Boolean,
    val data: List<FuelRecord>?,
    val total: Int?,
    val page: Int?,
    val limit: Int?
)

// ─── Tires ───────────────────────────────────────────────────────────────────

data class TiresResponse(
    val cantidadRuedas: Int?,
    val gomas: List<Tire>?
)

data class Tire(
    val id: Int?,
    @SerializedName("vehiculo_id") val vehiculoId: Int?,
    val posicion: String?,
    val eje: Int?,
    val estado: String?,
    val totalPinchazos: Int?
)

data class TireUpdateRequest(
    @SerializedName("goma_id") val gomaId: Int,
    val estado: String
)

data class PunctureRequest(
    @SerializedName("goma_id") val gomaId: Int,
    val descripcion: String?,
    val fecha: String?
)

// ─── Expenses ────────────────────────────────────────────────────────────────

data class ExpenseCategory(
    val id: Int?,
    val nombre: String?
)

data class Expense(
    val id: Int?,
    @SerializedName("vehiculo_id") val vehiculoId: Int?,
    @SerializedName("categoria_id") val categoriaId: Int?,
    val categoriaNombre: String?,
    val monto: Double?,
    val descripcion: String?,
    val fecha: String?
)

data class ExpenseRequest(
    @SerializedName("vehiculo_id") val vehiculoId: Int,
    val categoriaId: Int,
    val monto: Double,
    val descripcion: String?
)

data class ExpenseListResponse(
    val success: Boolean,
    val data: List<Expense>?,
    val total: Int?,
    val page: Int?,
    val limit: Int?
)

// ─── Income ──────────────────────────────────────────────────────────────────

data class Income(
    val id: Int?,
    @SerializedName("vehiculo_id") val vehiculoId: Int?,
    val monto: Double?,
    val concepto: String?,
    val fecha: String?
)

data class IncomeRequest(
    @SerializedName("vehiculo_id") val vehiculoId: Int,
    val monto: Double,
    val concepto: String
)

data class IncomeListResponse(
    val success: Boolean,
    val data: List<Income>?,
    val total: Int?,
    val page: Int?,
    val limit: Int?
)

// ─── News ────────────────────────────────────────────────────────────────────

data class NewsItem(
    val id: Int?,
    val titulo: String?,
    val resumen: String?,
    val imagenUrl: String?,
    val fecha: String?,
    val fuente: String?,
    val link: String?,
    val contenido: String?
)

data class NewsListResponse(
    val success: Boolean,
    val data: List<NewsItem>?,
    val total: Int?,
    val page: Int?,
    val limit: Int?
)

// ─── Forum ───────────────────────────────────────────────────────────────────

data class ForumTopic(
    val id: Int?,
    val titulo: String?,
    val descripcion: String?,
    val fecha: String?,
    val vehiculo: String?,
    val vehiculoFoto: String?,
    val autor: String?,
    val totalRespuestas: Int?,
    val ultimaRespuesta: String?,
    val vehiculoId: Int?,
    val respuestas: List<ForumReply>?
)

data class ForumReply(
    val id: Int?,
    val contenido: String?,
    val fecha: String?,
    val autor: String?
)

data class ForumTopicRequest(
    @SerializedName("vehiculo_id") val vehiculoId: Int,
    val titulo: String,
    val descripcion: String
)

data class ForumReplyRequest(
    @SerializedName("tema_id") val temaId: Int,
    val contenido: String
)

data class ForumListResponse(
    val success: Boolean,
    val data: List<ForumTopic>?,
    val total: Int?,
    val page: Int?,
    val limit: Int?
)

// ─── Videos ──────────────────────────────────────────────────────────────────

data class VideoItem(
    val id: Int?,
    val youtubeId: String?,
    val titulo: String?,
    val descripcion: String?,
    val categoria: String?,
    val url: String?,
    val thumbnail: String?
)

// ─── Catalog ─────────────────────────────────────────────────────────────────

data class CatalogItem(
    val id: Int?,
    val marca: String?,
    val modelo: String?,
    val anio: Int?,
    val precio: Double?,
    val descripcionCorta: String?,
    val imagenUrl: String?
)

data class CatalogDetail(
    val id: Int?,
    val marca: String?,
    val modelo: String?,
    val anio: Int?,
    val precio: Double?,
    val imagenes: List<String>?,
    val descripcion: String?,
    val especificaciones: Map<String, String>?
)

data class CatalogListResponse(
    val success: Boolean,
    val data: List<CatalogItem>?,
    val total: Int?,
    val page: Int?,
    val limit: Int?
)

// ─── Generic ─────────────────────────────────────────────────────────────────

data class MessageResponse(val message: String?)
data class PhotoResponse(val fotoUrl: String?)
