package com.example.repositoriodeinfo.models
import com.example.repositoriodeinfo.network.connections


class userModel(private val conn: connections) {

    suspend fun getUsers(): List<user>{
        return conn.getUsers()
    }

    suspend fun getUser(id: Int): user{
        return conn.getUser(id)
    }

    suspend fun createUser(user: user): user{
        return conn.createUser(user)
    }

    suspend fun updateUser(id: Int, user: user): user{
        return conn.updateUser(id, user)
    }

    suspend fun deleteUser(id: Int){
        return conn.deleteUser(id)
    }

}