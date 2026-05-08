package com.medicalconsultant.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

// ── Data models matching FastAPI response schema ──────────────────────

data class QueryRequest(
    val query: String
)

data class SourceMetadata(
    val source: String?,
    val page: Int?
)

data class QueryResponse(
    val query: String,
    val answer: String,
    val sources: List<SourceMetadata>
)

data class HealthResponse(
    val status: String,   // "healthy" | "initializing" | "error"
    val message: String
)

// ── Retrofit interface ────────────────────────────────────────────────

interface MedicalApiService {

    @GET("health")
    suspend fun checkHealth(): Response<HealthResponse>

    @POST("query")
    suspend fun submitQuery(@Body request: QueryRequest): Response<QueryResponse>
}