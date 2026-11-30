package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.FoodCategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodCategoryDao {
    @Query("SELECT * FROM food_categories ORDER BY label COLLATE NOCASE, `key`")
    fun getAllCategories(): Flow<List<FoodCategoryEntity>>

    @Query("SELECT * FROM food_categories ORDER BY label COLLATE NOCASE, `key`")
    suspend fun getCategories(): List<FoodCategoryEntity>

    @Query("SELECT * FROM food_categories WHERE `key` = :key")
    suspend fun getByKey(key: String): FoodCategoryEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(category: FoodCategoryEntity): Long

    @Update
    suspend fun update(category: FoodCategoryEntity)

    @Query("DELETE FROM food_categories WHERE `key` = :key")
    suspend fun deleteByKey(key: String)
}
