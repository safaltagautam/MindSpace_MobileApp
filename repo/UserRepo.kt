package com.example.mindspaceindividual.repo

import com.example.mindspaceindividual.model.UserModel

interface UserRepo {
    fun register(email: String, password: String, callback: (Boolean, String, String) -> Unit)
    fun login(email: String, password: String, callback: (Boolean, String, String) -> Unit)
    fun addUserToDatabase(userId: String, model: UserModel, callback: (Boolean, String) -> Unit)
    fun getUserById(userId: String, callback: (UserModel?, Boolean, String) -> Unit)
    fun logout(callback: (Boolean, String) -> Unit)
}