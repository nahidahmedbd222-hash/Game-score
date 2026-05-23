package com.example.data

import android.content.Context
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "completed_games")
data class CompletedGame(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val player1Name: String,
    val player1Score: Int,
    val player2Name: String,
    val player2Score: Int,
    val player3Name: String,
    val player3Score: Int,
    val player4Name: String,
    val player4Score: Int,
    val winnersText: String, // E.g., "Alice, Bob"
    val losersText: String  // E.g., "Charlie, Dave"
)

@Dao
interface GameHistoryDao {
    @Query("SELECT * FROM completed_games ORDER BY timestamp DESC")
    fun getAllCompletedGames(): Flow<List<CompletedGame>>

    @Insert
    suspend fun insertGame(game: CompletedGame)

    @Query("DELETE FROM completed_games")
    suspend fun clearHistory()
}

@Database(entities = [CompletedGame::class], version = 1, exportSchema = false)
abstract class GameDatabase : RoomDatabase() {
    abstract fun gameHistoryDao(): GameHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: GameDatabase? = null

        fun getDatabase(context: Context): GameDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GameDatabase::class.java,
                    "game_tracker_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class GameRepository(private val dao: GameHistoryDao) {
    val allCompletedGames: Flow<List<CompletedGame>> = dao.getAllCompletedGames()

    suspend fun insert(game: CompletedGame) = dao.insertGame(game)

    suspend fun clearHistory() = dao.clearHistory()
}
