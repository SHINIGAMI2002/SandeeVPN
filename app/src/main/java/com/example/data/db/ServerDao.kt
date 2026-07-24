package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.V2RayServer
import kotlinx.coroutines.flow.Flow

@Dao
interface ServerDao {
    @Query("SELECT * FROM v2ray_servers ORDER BY isFavorite DESC, pingMs ASC, id DESC")
    fun getAllServers(): Flow<List<V2RayServer>>

    @Query("SELECT * FROM v2ray_servers WHERE id = :id LIMIT 1")
    suspend fun getServerById(id: Long): V2RayServer?

    @Query("SELECT * FROM v2ray_servers WHERE pingMs > 0 ORDER BY pingMs ASC LIMIT 1")
    suspend fun getBestServer(): V2RayServer?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServer(server: V2RayServer): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServers(servers: List<V2RayServer>)

    @Update
    suspend fun updateServer(server: V2RayServer)

    @Query("UPDATE v2ray_servers SET pingMs = :pingMs WHERE id = :id")
    suspend fun updatePing(id: Long, pingMs: Long)

    @Query("UPDATE v2ray_servers SET pingMs = :pingMs, loadPercent = :loadPercent, successRatePercent = :successRate, healthStatus = :health WHERE id = :id")
    suspend fun updateMetrics(id: Long, pingMs: Long, loadPercent: Int, successRate: Int, health: String)

    @Delete
    suspend fun deleteServer(server: V2RayServer)

    @Query("DELETE FROM v2ray_servers WHERE id = :id")
    suspend fun deleteServerById(id: Long)

    @Query("DELETE FROM v2ray_servers")
    suspend fun clearAll()
}
