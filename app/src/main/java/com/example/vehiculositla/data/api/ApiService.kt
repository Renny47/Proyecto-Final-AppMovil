package com.example.vehiculositla.data.api

import com.example.vehiculositla.data.models.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ─── Auth ────────────────────────────────────────────────────────────────

    @FormUrlEncoded
    @POST("auth/registro")
    suspend fun register(@Field("datax") datax: String): Response<ApiResponse<AuthResponse>>

    @FormUrlEncoded
    @POST("auth/activar")
    suspend fun activate(@Field("datax") datax: String): Response<ApiResponse<AuthResponse>>

    @FormUrlEncoded
    @POST("auth/login")
    suspend fun login(@Field("datax") datax: String): Response<ApiResponse<AuthResponse>>

    @FormUrlEncoded
    @POST("auth/olvidar")
    suspend fun forgotPassword(@Field("datax") datax: String): Response<ApiResponse<AuthResponse>>

    @FormUrlEncoded
    @POST("auth/refresh")
    suspend fun refreshToken(@Field("datax") datax: String): Response<ApiResponse<AuthResponse>>

    @FormUrlEncoded
    @POST("auth/cambiar-clave")
    suspend fun changePassword(
        @Header("Authorization") token: String,
        @Field("datax") datax: String
    ): Response<MessageResponse>

    // ─── Profile ─────────────────────────────────────────────────────────────

    @GET("perfil")
    suspend fun getProfile(@Header("Authorization") token: String): Response<ApiResponse<UserProfile>>

    @Multipart
    @POST("perfil/foto")
    suspend fun uploadProfilePhoto(
        @Header("Authorization") token: String,
        @Part foto: MultipartBody.Part
    ): Response<ApiResponse<PhotoResponse>>

    // ─── Vehicles ────────────────────────────────────────────────────────────

    @GET("vehiculos")
    suspend fun getVehicles(
        @Header("Authorization") token: String,
        @Query("marca") marca: String? = null,
        @Query("modelo") modelo: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<VehicleListResponse>

    @Multipart
    @POST("vehiculos")
    suspend fun createVehicle(
        @Header("Authorization") token: String,
        @Part("datax") datax: RequestBody,
        @Part foto: MultipartBody.Part?
    ): Response<ApiResponse<Vehicle>>

    @GET("vehiculos/detalle")
    suspend fun getVehicleDetail(
        @Header("Authorization") token: String,
        @Query("id") id: Int
    ): Response<ApiResponse<VehicleDetail>>

    @FormUrlEncoded
    @POST("vehiculos/editar")
    suspend fun editVehicle(
        @Header("Authorization") token: String,
        @Field("datax") datax: String
    ): Response<ApiResponse<Vehicle>>

    @Multipart
    @POST("vehiculos/foto")
    suspend fun uploadVehiclePhoto(
        @Header("Authorization") token: String,
        @Part("datax") datax: RequestBody,
        @Part foto: MultipartBody.Part
    ): Response<ApiResponse<PhotoResponse>>

    // ─── Maintenance ─────────────────────────────────────────────────────────

    @GET("mantenimientos")
    suspend fun getMaintenances(
        @Header("Authorization") token: String,
        @Query("vehiculo_id") vehiculoId: Int,
        @Query("tipo") tipo: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<MaintenanceListResponse>

    @Multipart
    @POST("mantenimientos")
    suspend fun createMaintenance(
        @Header("Authorization") token: String,
        @Part("datax") datax: RequestBody,
        @Part fotos: List<MultipartBody.Part>?
    ): Response<ApiResponse<Maintenance>>

    @GET("mantenimientos/detalle")
    suspend fun getMaintenanceDetail(
        @Header("Authorization") token: String,
        @Query("id") id: Int
    ): Response<ApiResponse<Maintenance>>

    @Multipart
    @POST("mantenimientos/fotos")
    suspend fun addMaintenancePhotos(
        @Header("Authorization") token: String,
        @Part("datax") datax: RequestBody,
        @Part fotos: List<MultipartBody.Part>
    ): Response<ApiResponse<PhotoResponse>>

    // ─── Fuel & Oil ──────────────────────────────────────────────────────────

    @GET("combustibles")
    suspend fun getFuelRecords(
        @Header("Authorization") token: String,
        @Query("vehiculo_id") vehiculoId: Int,
        @Query("tipo") tipo: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<FuelListResponse>

    @FormUrlEncoded
    @POST("combustibles")
    suspend fun createFuelRecord(
        @Header("Authorization") token: String,
        @Field("datax") datax: String
    ): Response<ApiResponse<FuelRecord>>

    // ─── Tires ───────────────────────────────────────────────────────────────

    @GET("gomas")
    suspend fun getTires(
        @Header("Authorization") token: String,
        @Query("vehiculo_id") vehiculoId: Int
    ): Response<ApiResponse<TiresResponse>>

    @FormUrlEncoded
    @POST("gomas/actualizar")
    suspend fun updateTire(
        @Header("Authorization") token: String,
        @Field("datax") datax: String
    ): Response<ApiResponse<Tire>>

    @FormUrlEncoded
    @POST("gomas/pinchazos")
    suspend fun registerPuncture(
        @Header("Authorization") token: String,
        @Field("datax") datax: String
    ): Response<ApiResponse<MessageResponse>>

    // ─── Expenses ────────────────────────────────────────────────────────────

    @GET("gastos/categorias")
    suspend fun getExpenseCategories(
        @Header("Authorization") token: String
    ): Response<ApiResponse<List<ExpenseCategory>>>

    @GET("gastos")
    suspend fun getExpenses(
        @Header("Authorization") token: String,
        @Query("vehiculo_id") vehiculoId: Int,
        @Query("categoria_id") categoriaId: Int? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<ExpenseListResponse>

    @FormUrlEncoded
    @POST("gastos")
    suspend fun createExpense(
        @Header("Authorization") token: String,
        @Field("datax") datax: String
    ): Response<ApiResponse<Expense>>

    // ─── Income ──────────────────────────────────────────────────────────────

    @GET("ingresos")
    suspend fun getIncome(
        @Header("Authorization") token: String,
        @Query("vehiculo_id") vehiculoId: Int,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<IncomeListResponse>

    @FormUrlEncoded
    @POST("ingresos")
    suspend fun createIncome(
        @Header("Authorization") token: String,
        @Field("datax") datax: String
    ): Response<ApiResponse<Income>>

    // ─── News ────────────────────────────────────────────────────────────────

    @GET("noticias")
    suspend fun getNews(
        @Header("Authorization") token: String
    ): Response<NewsListResponse>

    @GET("noticias/detalle")
    suspend fun getNewsDetail(
        @Header("Authorization") token: String,
        @Query("id") id: Int
    ): Response<ApiResponse<NewsItem>>

    // ─── Forum ───────────────────────────────────────────────────────────────

    @GET("foro/temas")
    suspend fun getForumTopics(
        @Header("Authorization") token: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<ForumListResponse>

    @GET("foro/detalle")
    suspend fun getForumDetail(
        @Header("Authorization") token: String,
        @Query("id") id: Int
    ): Response<ApiResponse<ForumTopic>>

    @FormUrlEncoded
    @POST("foro/crear")
    suspend fun createForumTopic(
        @Header("Authorization") token: String,
        @Field("datax") datax: String
    ): Response<ApiResponse<ForumTopic>>

    @FormUrlEncoded
    @POST("foro/responder")
    suspend fun replyToTopic(
        @Header("Authorization") token: String,
        @Field("datax") datax: String
    ): Response<ApiResponse<ForumReply>>

    @GET("foro/mis-temas")
    suspend fun getMyTopics(
        @Header("Authorization") token: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<ForumListResponse>

    // ─── Videos ──────────────────────────────────────────────────────────────

    @GET("videos")
    suspend fun getVideos(
        @Header("Authorization") token: String
    ): Response<ApiResponse<List<VideoItem>>>

    // ─── Catalog ─────────────────────────────────────────────────────────────

    @GET("catalogo")
    suspend fun getCatalog(
        @Header("Authorization") token: String,
        @Query("marca") marca: String? = null,
        @Query("modelo") modelo: String? = null,
        @Query("anio") anio: Int? = null,
        @Query("precioMin") precioMin: Double? = null,
        @Query("precioMax") precioMax: Double? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<CatalogListResponse>

    @GET("catalogo/detalle")
    suspend fun getCatalogDetail(
        @Header("Authorization") token: String,
        @Query("id") id: Int
    ): Response<ApiResponse<CatalogDetail>>
}
