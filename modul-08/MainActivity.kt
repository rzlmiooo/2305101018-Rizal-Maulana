package com.example.mywebserviceapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : AppCompatActivity() {

    private lateinit var apiService: ApiService
    private lateinit var etId: EditText
    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etJurusan: EditText
    private lateinit var tvResponse: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        etId = findViewById(R.id.etId)
        etName = findViewById(R.id.etName)
        etEmail = findViewById(R.id.etEmail)
        etJurusan = findViewById(R.id.etJurusan)
        tvResponse = findViewById(R.id.tvResponse)

        val btnSendData = findViewById<Button>(R.id.btnSendData)
        val btnFetchData = findViewById<Button>(R.id.btnFetchData)
        val btnUpdateData = findViewById<Button>(R.id.btnUpdateData)
        val btnDeleteData = findViewById<Button>(R.id.btnDeleteData)

        // 10.0.2.2 adalah alias localhost komputer dari Android Emulator
        val retrofit = Retrofit.Builder()
            .baseUrl("http://10.0.2.2:3000/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        apiService = retrofit.create(ApiService::class.java)

        btnSendData.setOnClickListener {
            val request = readUserInput() ?: return@setOnClickListener
            enqueueApiCall(apiService.sendData(request)) { body ->
                tvResponse.text = body?.message ?: "Berhasil"
                clearInputs()
            }
        }

        btnFetchData.setOnClickListener {
            enqueueApiCall(apiService.getData()) { body ->
                val dataList = body?.data.orEmpty()
                val message = body?.message.orEmpty()
                val formatted = if (dataList.isEmpty()) {
                    "(Kosong)"
                } else {
                    dataList.joinToString("\n\n") { item ->
                        "ID: ${item.id}\nNama: ${item.name}\nEmail: ${item.email}\nJurusan: ${item.jurusan}"
                    }
                }
                tvResponse.text = "$message\n\nData:\n$formatted"
            }
        }

        btnUpdateData.setOnClickListener {
            val id = readIdInput() ?: return@setOnClickListener
            val request = readUserInput() ?: return@setOnClickListener
            enqueueApiCall(apiService.updateData(id, request)) { body ->
                tvResponse.text = body?.message ?: "Data diupdate"
                clearInputs()
            }
        }

        btnDeleteData.setOnClickListener {
            val id = readIdInput() ?: return@setOnClickListener
            enqueueApiCall(apiService.deleteData(id)) { body ->
                tvResponse.text = body?.message ?: "Data dihapus"
                etId.text.clear()
            }
        }
    }

    private fun readIdInput(): Int? {
        val id = etId.text.toString().trim().toIntOrNull()
        if (id == null) {
            tvResponse.text = "ID harus diisi angka yang valid"
        }
        return id
    }

    private fun readUserInput(): UserRequest? {
        val name = etName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val jurusan = etJurusan.text.toString().trim()
        if (name.isEmpty() || email.isEmpty() || jurusan.isEmpty()) {
            tvResponse.text = "Nama, Email, dan Jurusan tidak boleh kosong"
            return null
        }
        return UserRequest(name = name, email = email, jurusan = jurusan)
    }

    private fun clearInputs() {
        etId.text.clear()
        etName.text.clear()
        etEmail.text.clear()
        etJurusan.text.clear()
    }

    private fun enqueueApiCall(call: Call<ApiResponse>, onSuccess: (ApiResponse?) -> Unit) {
        call.enqueue(object : Callback<ApiResponse> {
            override fun onResponse(call: Call<ApiResponse>, response: Response<ApiResponse>) {
                if (response.isSuccessful) {
                    onSuccess(response.body())
                } else {
                    tvResponse.text = "Error: ${response.code()}"
                }
            }

            override fun onFailure(call: Call<ApiResponse>, t: Throwable) {
                tvResponse.text = "Failure: ${t.message}"
            }
        })
    }
}
