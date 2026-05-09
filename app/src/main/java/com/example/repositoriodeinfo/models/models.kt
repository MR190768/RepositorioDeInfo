package com.example.repositoriodeinfo.models

data class user(
    val id: Int,
    val name: String,
    val email: String,
    val password: String,
    val type: String,
    val favorites: MutableList<Int> = mutableListOf()
)

data class resources(
    val id: Int,
    val titulo: String,
    val descripcion: String,
    val tipo: String,
    val enlace: String,
    val img: String,
    val userName:String,
    val userId:Int,
    val calification:Double,
    val NoCalifications:Int
)
