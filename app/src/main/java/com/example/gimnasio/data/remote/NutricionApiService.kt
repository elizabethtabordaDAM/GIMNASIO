package com.example.gimnasio.data.remote

import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

data class OpenFoodResponse(
    @SerializedName("products") val products: List<AlimentoDto> = emptyList()
)

data class AlimentoDto(
    @SerializedName("product_name") val nombre: String? = null,
    @SerializedName("brands") val marca: String? = null,
    @SerializedName("nutriments") val nutrientes: NutrientesDto? = null
)

data class NutrientesDto(
    @SerializedName("proteins_100g") val proteinas: Double? = null,
    @SerializedName("energy-kcal_100g") val calorias: Double? = null,
    @SerializedName("carbohydrates_100g") val carbohidratos: Double? = null
)

interface NutricionApiService {
    @GET("cgi/search.pl")
    suspend fun buscarAlimentos(
        @Query("search_terms") termino: String,
        @Query("search_simple") simple: Int = 1,
        @Query("action") action: String = "process",
        @Query("json") json: Int = 1,
        @Query("page_size") limite: Int = 15,
        @Query("fields") campos: String = "product_name,brands,nutriments"
    ): OpenFoodResponse
}

object NutricionRetrofitClient {
    private val okHttpClient = OkHttpClient.Builder()
        // Open Food Facts es lento en búsquedas: más tiempo antes de rendirse
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("User-Agent", "GimnasioApp-Android/1.0 (contacto@gimnasioapp.com)")
                .build()
            chain.proceed(request)
        }
        .build()

    val api: NutricionApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://co.openfoodfacts.org/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(NutricionApiService::class.java)
    }
}