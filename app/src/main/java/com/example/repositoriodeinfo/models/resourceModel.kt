package com.example.repositoriodeinfo.models

import com.example.repositoriodeinfo.network.connections

class resourceModel(private val conn: connections) {

    suspend fun getResources(): List<resources> {
        return conn.getResources()
    }

    suspend fun getResource(id: Int): resources {
        return conn.getResource(id)
    }

    suspend fun createResource(resource: resources): resources {
        return conn.createResource(resource)
    }

    suspend fun updateResource(id: Int, resource: resources): resources {
        return conn.updateResource(id, resource)
    }

    suspend fun deleteResource(id: Int) {
        conn.deleteResource(id)
    }
}
