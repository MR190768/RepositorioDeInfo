package com.example.repositoriodeinfo.controller

import com.example.repositoriodeinfo.models.resourceModel
import com.example.repositoriodeinfo.models.resources
import kotlin.collections.MutableList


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

    suspend fun addRating(id:Int, rating:Double){
        val resource=getResource(id)
        var ratingToSave=0.0
        var noRatings=0

        if(resource.NoCalifications==0){
            ratingToSave=rating
            noRatings=1
        }
        else{
            noRatings=resource.NoCalifications+1
            ratingToSave=(resource.calification*resource.NoCalifications+rating)/(noRatings)
        }

        val resourceToSave=resources(
            id=resource.id,
            titulo=resource.titulo,
            descripcion=resource.descripcion,
            tipo=resource.tipo,
            enlace=resource.enlace,
            img=resource.img,
            userName=resource.userName,
            userId=resource.userId,
            calification=ratingToSave,
            NoCalifications=noRatings
        )
        updateResource(id, resourceToSave)

    }

    suspend fun getFavorites(favList:MutableList<Int>):List<resources>{
        var list: MutableList<resources> = mutableListOf()
        for(item in favList){
            val resource=getResource(item)
            list.add(resource)
        }
        return list
    }
}