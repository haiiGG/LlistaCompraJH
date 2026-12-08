package com.example.llistadelacompraJH.recipes.data

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Client únic de Retrofit per a TheMealDB.
 *
 * L'apikey l'afegim amb un interceptor per no haver-la de repetir a cada
 * funció de l'API. La clau "1" és la clau gratuïta de proves de TheMealDB.
 *
 * El client es crea una sola vegada (by lazy) perquè crear-lo a cada crida
 * seria molt malbaratament de memòria i de connexions.
 */
object MealDbClient {

    private const val BASE_URL = "https://www.themealdb.com/api/json/v1/1/"
    private const val API_KEY = "1"

    val api: MealDbApi by lazy {
        val httpClient = OkHttpClient.Builder()
            // Si l'API triga massa, no volem que l'usuari es quedi esperant
            // per sempre: tallem la connexió als 15 segons.
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val original = chain.request()

                // Afegim ?apikey=1 a qualsevol petició.
                val urlAmbClau = original.url.newBuilder()
                    .addQueryParameter("apikey", API_KEY)
                    .build()

                chain.proceed(
                    original.newBuilder()
                        .url(urlAmbClau)
                        .build()
                )
            }
            .build()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(httpClient)
            // Gson converteix el JSON de l'API en els nostres MealDto.
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MealDbApi::class.java)
    }
}
