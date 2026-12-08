package com.example.llistadelacompraJH.recipes.data

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Endpoints de TheMealDB que farem servir.
 *
 * Totes les funcions són "suspend" perquè Retrofit les executi fora del fil
 * principal i ens torni el resultat directament, sense callbacks.
 *
 * La clau de l'API no la posem aquí: l'afegeix l'interceptor de MealDbClient
 * a totes les peticions.
 */
interface MealDbApi {

    /** Receptes d'una categoria (Beef, Pasta, Vegetarian, Breakfast...). */
    @GET("filter.php")
    suspend fun filterByCategory(@Query("c") category: String): MealsResponse

    /** Receptes d'una cuina o país (Italian, Greek, Spanish...). */
    @GET("filter.php")
    suspend fun filterByArea(@Query("a") area: String): MealsResponse

    /** Receptes que contenen un ingredient concret. */
    @GET("filter.php")
    suspend fun filterByIngredient(@Query("i") ingredient: String): MealsResponse

    /** Detall complet d'una recepta pel seu id. */
    @GET("lookup.php")
    suspend fun lookupById(@Query("i") id: String): MealsResponse

    /** Cerca receptes pel nom. */
    @GET("search.php")
    suspend fun searchByName(@Query("s") name: String): MealsResponse

    /** Una recepta aleatòria. */
    @GET("random.php")
    suspend fun random(): MealsResponse
}
