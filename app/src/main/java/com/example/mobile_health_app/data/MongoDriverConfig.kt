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
import android.util.Log

object MongoDriverConfig {
    private val tag = "MongoDriverConfig"

    // Thay thế <db_password> bằng mật khẩu thực của bạn
    private const val CONNECTION_STRING = "mongodb://vqh17062001:DIVwKBD0iFxfHVsL\n" +
            "@ac-tnmfxf7-shard-00-00.x8r70w6.mongodb.net:27017,\n" +
            "ac-tnmfxf7-shard-00-01.x8r70w6.mongodb.net:27017,\n" +
            "ac-tnmfxf7-shard-00-02.x8r70w6.mongodb.net:27017/\n" +
            "?tls=true&replicaSet=atlas-mn06by-shard-0&authSource=admin&retryWrites=true&w=majority&appName=Cluster0\n"

//    private const val CONNECTION_STRING = "mongodb://vqh17062001:<ENC_PASS>\n" +
//            "@159.143.173.30:27017,159.143.173.82:27017,159.143.173.57:27017/\n" +
//            "?tls=true\n" +
//            "&tlsAllowInvalidHostnames=true\n" +
//            "&replicaSet=atlas-mn06by-shard-0\n" +
//            "&authSource=admin\n" +
//            "&retryWrites=true&w=majority\n" +
//            "&appName=Cluster0\n"

    //private const val CONNECTION_STRING = "mongodb+srv://vqh17062001:DIVwKBD0iFxfHVsL@cluster0.x8r70w6.mongodb.net/?retryWrites=true&w=majority&appName=Cluster0"
    private const val DATABASE_NAME = "health_monitor"

    val mongoClient: MongoClient by lazy {
        val serverApi = ServerApi.builder()
            .version(ServerApiVersion.V1)
            .build()

        Log.d(tag, "Thread: ${Thread.currentThread().name}")


        val connecVal = ConnectionString(CONNECTION_STRING)



        val settings = MongoClientSettings.builder()
            .applyConnectionString(ConnectionString(CONNECTION_STRING))
            .serverApi(serverApi)
            .build()

        MongoClient.create(settings)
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