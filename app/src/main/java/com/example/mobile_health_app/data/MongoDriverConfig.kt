package com.example.mobile_health_app.data

import org.bson.Document
import com.mongodb.ConnectionString
import com.mongodb.MongoClientSettings
import com.mongodb.ServerApi
import com.mongodb.ServerApiVersion
import com.mongodb.kotlin.client.coroutine.MongoClient
import com.mongodb.kotlin.client.coroutine.MongoDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object MongoDriverConfig {
    // Thay thế <db_password> bằng mật khẩu thực của bạn
    private const val CONNECTION_STRING = "mongodb+srv://vqh17062001:DIVwKBD0iFxfHVsL@cluster0.x8r70w6.mongodb.net/?retryWrites=true&w=majority&appName=Cluster0"
    private const val DATABASE_NAME = "health_monitor"
    
    val mongoClient: MongoClient by lazy {
        val serverApi = ServerApi.builder()
            .version(ServerApiVersion.V1)
            .build()

        val mongoClientSettings = MongoClientSettings.builder()
            .applyConnectionString(ConnectionString(CONNECTION_STRING))
            .serverApi(serverApi)
            .build()

        MongoClient.create(mongoClientSettings)
    }
    
    val database by lazy {
        mongoClient.getDatabase(DATABASE_NAME)
    }

    suspend fun testConnection(): Boolean = withContext(Dispatchers.IO) {
        try {
            database.runCommand(Document("ping", 1))
            true
        } catch (e: Exception) {
            false
        }
    }
    
    fun closeConnection() {
        mongoClient.close()
    }
}