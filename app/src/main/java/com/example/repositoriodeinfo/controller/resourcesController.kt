package com.example.repositoriodeinfo.controller

import com.example.repositoriodeinfo.models.resourceModel
import com.example.repositoriodeinfo.models.resources


class resourcesController(private val resourceModel: resourceModel) {

    suspend fun getResources(): List<resources>{
        return resourceModel.getResources()
    }

    suspend fun getResource(id: Int): resources{
        return resourceModel.getResource(id)
    }

    suspend fun addResource(resource: resources): resources{
        return resourceModel.createResource(resource)
    }

    suspend fun updateResource(id: Int, resource: resources): resources{
        return resourceModel.updateResource(id, resource)
    }

    suspend fun deleteResource(id: Int){
        return resourceModel.deleteResource(id)

    }


}