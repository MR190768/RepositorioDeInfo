package com.example.repositoriodeinfo.controller
import com.example.repositoriodeinfo.models.user
import com.example.repositoriodeinfo.models.userModel

class userController(private val userModel: userModel) {

    suspend fun getUsers(): List<user>{
        return userModel.getUsers()
    }

    suspend fun getUser(id: Int): user{
        return userModel.getUser(id)
    }

    suspend fun addUser(user: user): user{
        return userModel.createUser(user)
    }

    suspend fun updateUser(id: Int, user: user): user{
        return userModel.updateUser(id, user)
    }

    suspend fun deleteUser(id: Int){
        return userModel.deleteUser(id)
    }

    suspend fun addFavorite(userId: Int, resourceId: Int):Int{
        val user= getUser(userId)
        if (user.favorites.contains(resourceId)) {
            return 1
        }
        user.favorites.add(resourceId)
        updateUser(user.id, user)
        return 0
    }

    suspend fun deleteFavorite(userId: Int, resourceId: Int) {
        val user = getUser(userId)
        user.favorites.remove(resourceId)
        updateUser(user.id, user)
    }
}

