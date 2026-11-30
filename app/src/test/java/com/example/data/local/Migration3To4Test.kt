package com.example.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.FoodCategories
import com.example.data.model.FoodCategoryEntity
import com.example.data.repository.RefluxRepository
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Migration 3→4 adds custom analysis categories without touching food data. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Migration3To4Test {

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    private val dbFile: File
        get() = context.getDatabasePath("refluxtrack_database")

    @After
    fun tearDown() {
        AppDatabase.closeForTest()
        deleteDbFiles()
    }

    @Test
    fun `migration 3 to 4 keeps existing data and enables custom categories`() = runBlocking {
        AppDatabase.closeForTest()
        dbFile.parentFile?.mkdirs()
        deleteDbFiles()
        createVersion3Database()

        val db = AppDatabase.getInstance(context)
        db.openHelper.writableDatabase

        val bread = db.foodDao().getFoodByName("Vollkornbrot")
        assertNotNull("existing food was lost", bread)
        assertEquals("fat,tomato", bread!!.categories)

        assertNotNull(db.mealDao().getMealWithFoodsById(1))
        assertEquals(
            "alter Habit-Override bleibt gültig",
            "Frühstück",
            db.habitOverrideDao().getOverrides().single().customName
        )

        // The new table is usable and a custom key survives in foods.categories.
        db.foodCategoryDao().insert(FoodCategoryEntity("custom_gluten", "Gluten"))
        assertEquals(1, db.foodCategoryDao().getCategories().size)
        db.foodDao().updateCategories(bread.id, "fat,custom_gluten")
        assertEquals(
            listOf(FoodCategories.FAT, "custom_gluten"),
            FoodCategories.decode(
                db.foodDao().getFoodById(bread.id)!!.categories,
                listOf(FoodCategories.Definition("custom_gluten", "Gluten"))
            )
        )

        // Deleting the category scrubs only its key.
        val repository = RefluxRepository.create(db)
        repository.deleteCustomCategory("custom_gluten")
        assertEquals(emptyList<FoodCategoryEntity>(), db.foodCategoryDao().getAllCategories().first())
        assertEquals(FoodCategories.FAT, db.foodDao().getFoodById(bread.id)!!.categories)
        assertEquals(1, db.mealDao().getMealWithFoodsById(1)!!.foods.size)

        SQLiteDatabase.openDatabase(dbFile.path, null, SQLiteDatabase.OPEN_READONLY).use { raw ->
            raw.rawQuery("PRAGMA user_version", null).use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals(4, cursor.getInt(0))
            }
        }
    }

    private fun createVersion3Database() {
        SQLiteDatabase.openOrCreateDatabase(dbFile, null).use { raw ->
            raw.execSQL("CREATE TABLE IF NOT EXISTS `foods` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `category` TEXT NOT NULL, `iconName` TEXT NOT NULL, `isCustom` INTEGER NOT NULL, `categories` TEXT NOT NULL DEFAULT '')")
            raw.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_foods_name` ON `foods` (`name`)")
            raw.execSQL("CREATE TABLE IF NOT EXISTS `meals` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `timestamp` INTEGER NOT NULL, `mealType` TEXT NOT NULL, `portion` TEXT NOT NULL, `notes` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)")
            raw.execSQL("CREATE INDEX IF NOT EXISTS `index_meals_timestamp` ON `meals` (`timestamp`)")
            raw.execSQL("CREATE TABLE IF NOT EXISTS `meal_food_cross_ref` (`mealId` INTEGER NOT NULL, `foodId` INTEGER NOT NULL, PRIMARY KEY(`mealId`, `foodId`))")
            raw.execSQL("CREATE INDEX IF NOT EXISTS `index_meal_food_cross_ref_mealId` ON `meal_food_cross_ref` (`mealId`)")
            raw.execSQL("CREATE INDEX IF NOT EXISTS `index_meal_food_cross_ref_foodId` ON `meal_food_cross_ref` (`foodId`)")
            raw.execSQL("CREATE TABLE IF NOT EXISTS `symptoms` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `timestamp` INTEGER NOT NULL, `symptomType` TEXT NOT NULL, `intensity` INTEGER NOT NULL, `durationMinutes` INTEGER, `notes` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `symptomTypesJson` TEXT NOT NULL DEFAULT '[]')")
            raw.execSQL("CREATE INDEX IF NOT EXISTS `index_symptoms_timestamp` ON `symptoms` (`timestamp`)")
            raw.execSQL("CREATE TABLE IF NOT EXISTS `activities` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `isCustom` INTEGER NOT NULL)")
            raw.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_activities_name` ON `activities` (`name`)")
            raw.execSQL("CREATE TABLE IF NOT EXISTS `remedies` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `isCustom` INTEGER NOT NULL)")
            raw.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_remedies_name` ON `remedies` (`name`)")
            raw.execSQL("CREATE TABLE IF NOT EXISTS `symptom_activity_cross_ref` (`symptomId` INTEGER NOT NULL, `activityId` INTEGER NOT NULL, PRIMARY KEY(`symptomId`, `activityId`), FOREIGN KEY(`symptomId`) REFERENCES `symptoms`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`activityId`) REFERENCES `activities`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
            raw.execSQL("CREATE INDEX IF NOT EXISTS `index_symptom_activity_cross_ref_activityId` ON `symptom_activity_cross_ref` (`activityId`)")
            raw.execSQL("CREATE TABLE IF NOT EXISTS `symptom_remedy_cross_ref` (`symptomId` INTEGER NOT NULL, `remedyId` INTEGER NOT NULL, PRIMARY KEY(`symptomId`, `remedyId`), FOREIGN KEY(`symptomId`) REFERENCES `symptoms`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`remedyId`) REFERENCES `remedies`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
            raw.execSQL("CREATE INDEX IF NOT EXISTS `index_symptom_remedy_cross_ref_remedyId` ON `symptom_remedy_cross_ref` (`remedyId`)")
            raw.execSQL("CREATE TABLE IF NOT EXISTS `habit_overrides` (`signature` TEXT NOT NULL, `customName` TEXT, `customFoods` TEXT, `isDeleted` INTEGER NOT NULL, PRIMARY KEY(`signature`))")

            raw.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
            raw.execSQL(
                "INSERT OR REPLACE INTO room_master_table (id,identity_hash) " +
                    "VALUES(42, '178387c1d668a39a5f9b926bc602803e')"
            )

            raw.insertOrThrow(
                "foods", null, ContentValues().apply {
                    put("id", 1)
                    put("name", "Vollkornbrot")
                    put("category", "Hauptspeisen")
                    put("iconName", "restaurant")
                    put("isCustom", 0)
                    put("categories", "fat,tomato")
                }
            )
            raw.insertOrThrow(
                "meals", null, ContentValues().apply {
                    put("id", 1)
                    put("timestamp", 1_000L)
                    put("mealType", "Mittagessen")
                    put("portion", "Normal")
                    put("notes", "")
                    put("createdAt", 1_000L)
                }
            )
            raw.insertOrThrow("meal_food_cross_ref", null, ContentValues().apply {
                put("mealId", 1)
                put("foodId", 1)
            })
            raw.insertOrThrow(
                "habit_overrides", null, ContentValues().apply {
                    put("signature", "mittagessen::vollkornbrot")
                    put("customName", "Frühstück")
                    putNull("customFoods")
                    put("isDeleted", 0)
                }
            )
            raw.version = 3
        }
    }

    private fun deleteDbFiles() {
        listOf("", "-shm", "-wal", "-journal").forEach { suffix ->
            File(dbFile.path + suffix).delete()
        }
    }
}
