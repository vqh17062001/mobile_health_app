package com.example.mobile_health_app.data.repository

import android.util.Log
import com.example.mobile_health_app.data.MongoDriverConfig
import com.example.mobile_health_app.data.model.AuditLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.toList

import org.bson.Document
import org.bson.types.ObjectId
import org.bson.conversions.Bson

import com.mongodb.client.model.Filters
import kotlinx.coroutines.NonCancellable

class AuditLogRepository {
    // Lint khuyên không viết HOA toàn bộ: đổi TAG -> tag
    private val tag = "AuditLogRepository"

    private val db get() = MongoDriverConfig.database
    private val coll get() = db.getCollection<Document>("audit_logs")

    // ---- chuyển đổi ObjectId giữa kbson và bson ----
    private fun kbsonToBson(oid: org.mongodb.kbson.ObjectId?): ObjectId? =
        oid?.let { ObjectId(it.toHexString()) }

    private fun bsonToKbson(oid: ObjectId?): org.mongodb.kbson.ObjectId? =
        oid?.let { org.mongodb.kbson.ObjectId(it.toHexString()) }

    /** Insert 1 log dùng driver coroutine */
    suspend fun insertAuditLog(auditLog: AuditLog): Boolean = withContext(Dispatchers.IO) {
        try {
            val dataDoc = Document().apply {
                put("eventAt", auditLog.eventAt) // hiện đang là String
                auditLog.userId?.let { put("userId", kbsonToBson(it)) }
                put("action", auditLog.action)
                put("resource", auditLog.resource)
                auditLog.resourceId?.let { put("resourceId", kbsonToBson(it)) }
                put("ipAddress", auditLog.ipAddress)

                val detail = Document()
                auditLog.detail.forEach { (k, v) ->
                    detail[k] = when (v) {
                        is org.mongodb.kbson.ObjectId -> kbsonToBson(v)
                        else -> v
                    }
                }
                put("detail", detail)
            }

            withContext(NonCancellable) {
                coll.insertOne(dataDoc)    // suspend
            }
            Log.d(tag, "Audit log inserted: ${auditLog.action}")
            true
        } catch (e: Exception) {
            Log.e(tag, "Insert audit log failed: ${e.message}", e)
            false
        }
    }

    /** Get theo user + action (tối thiểu, không dính warning) */
    suspend fun getLogsByUser(
        userId: org.mongodb.kbson.ObjectId,
        action: String? = null
    ): List<AuditLog> = withContext(Dispatchers.IO) {
        try {
            val fs = mutableListOf<Bson>()
            fs += Filters.eq("userId", kbsonToBson(userId))
            if (!action.isNullOrBlank()) fs += Filters.eq("action", action)
            val query: Bson = if (fs.size == 1) fs.first() else Filters.and(fs)

            val docs = coll.find(query).toList()

            docs.map { doc ->
                val eventAt = doc.getString("eventAt") ?: ""
                val uId = (doc["userId"] as? ObjectId)?.let { bsonToKbson(it) } ?: userId
                val act = doc.getString("action") ?: ""
                val resource = doc.getString("resource") ?: ""
                val resId = (doc["resourceId"] as? ObjectId)?.let { bsonToKbson(it) }
                val ip = doc.getString("ipAddress") ?: ""

                val detailDoc = doc.get("detail") as? Document
                val detail = mutableMapOf<String, Any?>()
                detailDoc?.forEach { (k, v) ->
                    detail[k] = when (v) {
                        is ObjectId -> bsonToKbson(v)
                        else -> v
                    }
                }

                AuditLog(
                    eventAt = eventAt,
                    userId = uId,
                    action = act,
                    resource = resource,
                    resourceId = resId,
                    ipAddress = ip,
                    detail = detail
                )
            }
        } catch (e: Exception) {
            Log.e(tag, "Get logs failed: ${e.message}", e)
            emptyList()
        }
    }
}
