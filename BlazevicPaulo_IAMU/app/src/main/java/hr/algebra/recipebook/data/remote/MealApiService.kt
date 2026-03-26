package hr.algebra.recipebook.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface MealApiService {

    @GET("random.php")
    suspend fun getRandomMeal(): MealResponse

    @GET("categories.php")
    suspend fun getCategories(): CategoryResponse

    @GET("filter.php")
    suspend fun filterByCategory(@Query("c") category: String): MealPreviewResponse

    @GET("lookup.php")
    suspend fun lookupMealById(@Query("i") id: String): MealResponse

}