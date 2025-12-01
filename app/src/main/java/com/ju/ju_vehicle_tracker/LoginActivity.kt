package com.ju.ju_vehicle_tracker

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.ju.ju_vehicle_tracker.databinding.ActivityLoginBinding // Import ViewBinding

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.loginButton.setOnClickListener {
            val password = binding.passwordEditText.text.toString()
            // IMPORTANT: In a real app, never hardcode passwords.
            // This is just for demonstration.
            if (password == "12345") {
                // Password is correct, open the map activity
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
                finish() // Close the login activity
            } else {
                // Password is wrong
                Toast.makeText(this, "Incorrect Password", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
    