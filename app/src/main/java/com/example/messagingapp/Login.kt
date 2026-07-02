package com.example.messagingapp
import android.app.AlertDialog
import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class Login : AppCompatActivity() {
    private lateinit var edtEmail: EditText
    private lateinit var edtPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var btnSign_up: Button
    private lateinit var mAuth: FirebaseAuth
    private lateinit var handler: Handler
    private lateinit var runnable: Runnable
    private var startTime: Long = 0
    private var endTime: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        supportActionBar?.hide()
        mAuth = FirebaseAuth.getInstance()
        edtEmail = findViewById(R.id.edt_email)
        edtPassword = findViewById(R.id.edt_password)
        btnLogin = findViewById(R.id.btnLogin)
        btnSign_up = findViewById(R.id.btnSignup)

        btnSign_up.setOnClickListener {
            val intent = Intent(this, Sign_up::class.java)
            startActivity(intent)
        }

        btnLogin.setOnClickListener {
            val email = edtEmail.text.toString()
            val password = edtPassword.text.toString()

            login(email, password)
        }
    }

    override fun onBackPressed() {
        showLogoutDialog()
    }

    private fun login(email: String, password: String) {
        mAuth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    startTimer()
                    val intent = Intent(this@Login, MainActivity::class.java)
                    finish()
                    startActivity(intent)
                } else {
                    Toast.makeText(this@Login, "User does not exist", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun startTimer() {
        startTime = System.currentTimeMillis()

        handler = Handler()
        runnable = Runnable {
            val milliseconds = System.currentTimeMillis() - startTime
            val seconds = (milliseconds / 1000).toInt()
            val minutes = seconds / 60
            val remainingSeconds = seconds % 60
            val sessionTime = String.format("%02d:%02d", minutes, remainingSeconds)

            // Update session time in your preferred way (e.g., display in a TextView)
            // For example:
            // sessionTimeTextView.text = sessionTime

            handler.postDelayed(runnable, 1000)
        }

        handler.postDelayed(runnable, 0)
    }

    private fun stopTimer() {
        endTime = System.currentTimeMillis()
        handler.removeCallbacks(runnable)

        val milliseconds = endTime - startTime
        val seconds = (milliseconds / 1000).toInt()
        val minutes = seconds / 60
        val remainingSeconds = seconds % 60
        val sessionTime = String.format("%02d:%02d", minutes, remainingSeconds)

        // Show the dialog with the session time
        val dialogBuilder = AlertDialog.Builder(this)
        dialogBuilder.setTitle("Session Time")
            .setMessage("Total Session Time: $sessionTime")
            .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, _ ->
                dialog.dismiss()
            })
            .setOnDismissListener {
                // Clear session time or perform any other necessary cleanup
                // For example:
                // sessionTimeTextView.text = ""
            }
            .create()
            .show()
    }

    private fun showLogoutDialog() {
        val dialogBuilder = AlertDialog.Builder(this)
        dialogBuilder.setTitle("Logout")
            .setMessage("Are you sure you want to log out?")
            .setPositiveButton("Logout", DialogInterface.OnClickListener { dialog, _ ->
                dialog.dismiss()
                stopTimer()
                finish()
            })
            .setNegativeButton("Cancel", DialogInterface.OnClickListener { dialog, _ ->
                dialog.dismiss()
            })
            .create()
            .show()
    }
}

