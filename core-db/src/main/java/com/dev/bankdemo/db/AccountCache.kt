package com.dev.bankdemo.db

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "account_balance")
data class AccountBalanceEntity(
    @PrimaryKey val accountId: String,
    val amount: Double,
    val currency: String = "INR",
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface AccountDao {
    @Query("SELECT * FROM account_balance WHERE accountId = :accountId LIMIT 1")
    fun observeBalance(accountId: String): Flow<AccountBalanceEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBalance(entity: AccountBalanceEntity)
}

@Database(entities = [AccountBalanceEntity::class], version = 1, exportSchema = false)
abstract class BankDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
}