package com.example.gamezone.dto

import com.example.gamezone.model.UserType

data class RegisterDto (

    val username: String?,
    val password: String?,
    val email: String?,
    val userType: UserType?

)