
package com.example.mindspaceindividual.repo

import com.example.mindspaceindividual.model.UserModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class UserRepoImpl : UserRepo {

    private val auth = FirebaseAuth.getInstance()

    private val usersRef =
        FirebaseDatabase.getInstance().getReference("users")

    override fun register(
        email: String,
        password: String,
        callback: (Boolean, String, String) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->

                if (task.isSuccessful) {
                    callback(
                        true,
                        "Registration successful",
                        auth.currentUser?.uid ?: ""
                    )
                } else {
                    callback(
                        false,
                        task.exception?.message ?: "Registration failed",
                        ""
                    )
                }
            }
    }

    override fun login(
        email: String,
        password: String,
        callback: (Boolean, String, String) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->

                if (task.isSuccessful) {
                    callback(
                        true,
                        "Login successful",
                        auth.currentUser?.uid ?: ""
                    )
                } else {
                    callback(
                        false,
                        task.exception?.message ?: "Login failed",
                        ""
                    )
                }
            }
    }

    override fun addUserToDatabase(
        userId: String,
        model: UserModel,
        callback: (Boolean, String) -> Unit
    ) {
        usersRef.child(userId).setValue(model)
            .addOnCompleteListener { task ->

                if (task.isSuccessful) {
                    callback(true, "Account created")
                } else {
                    callback(
                        false,
                        task.exception?.message ?: "Could not save user"
                    )
                }
            }
    }

    override fun getUserById(
        userId: String,
        callback: (UserModel?, Boolean, String) -> Unit
    ) {
        usersRef.child(userId)
            .addListenerForSingleValueEvent(
                object : ValueEventListener {

                    override fun onDataChange(snapshot: DataSnapshot) {
                        val user =
                            snapshot.getValue(UserModel::class.java)

                        if (user != null) {
                            callback(user, true, "Fetched")
                        } else {
                            callback(null, false, "User not found")
                        }
                    }

                    override fun onCancelled(error: DatabaseError) {
                        callback(null, false, error.message)
                    }
                }
            )
    }

    override fun logout(
        callback: (Boolean, String) -> Unit
    ) {
        try {
            auth.signOut()
            callback(true, "Logged out")
        } catch (e: Exception) {
            callback(false, e.message ?: "Logout failed")
        }
    }
}
