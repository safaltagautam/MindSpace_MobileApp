package com.example.mindspaceindividual.viewmodel

import androidx.lifecycle.ViewModel
import com.example.mindspaceindividual.model.UserModel
import com.example.mindspaceindividual.repo.UserRepo
import com.example.mindspaceindividual.repo.UserRepoImpl

class UserViewModel(
    private val repo: UserRepo = UserRepoImpl()
) : ViewModel() {

    fun signUp(
        name: String,
        email: String,
        password: String,
        callback: (Boolean, String) -> Unit
    ) {
        register(name, email, password, "user", callback)
    }

    fun register(
        name: String,
        email: String,
        password: String,
        role: String,
        callback: (Boolean, String) -> Unit
    ) {
        if (role != "user") {
            callback(false, "Admin registration is not allowed")
            return
        }

        repo.register(email, password) { success, message, userId ->
            if (success) {
                repo.addUserToDatabase(
                    userId,
                    UserModel(userId, name, email, "user"),
                    callback
                )
            } else {
                callback(false, message)
            }
        }
    }

    fun login(
        email: String,
        password: String,
        callback: (Boolean, String, String) -> Unit
    ) {
        repo.login(email, password) { success, message, userId ->

            if (!success) {
                callback(false, message, "")
                return@login
            }

            repo.getUserById(userId) { user, found, msg ->

                if (!found || user == null) {
                    repo.logout { _, _ -> }
                    callback(false, msg, "")
                    return@getUserById
                }

                when (user.role) {
                    "admin" -> {
                        callback(
                            true,
                            "Welcome back, ${user.name}",
                            "admin"
                        )
                    }

                    "user" -> {
                        callback(
                            true,
                            "Welcome back, ${user.name}",
                            "user"
                        )
                    }

                    else -> {
                        repo.logout { _, _ -> }
                        callback(false, "Invalid account role", "")
                    }
                }
            }
        }
    }

    fun logout(callback: (Boolean, String) -> Unit) {
        repo.logout(callback)
    }
}