package com.example.poetryapp

import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.appcompat.widget.Toolbar
import com.example.poetryapp.APi.ApiClient
import com.example.poetryapp.APi.ApiInterface
import com.example.poetryapp.Response.DeleteResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AddPoetry : AppCompatActivity() {

    private lateinit var toolbar: Toolbar
    private lateinit var addPoetryData: EditText
    private lateinit var addPoetName: EditText
    private lateinit var submitBtn: AppCompatButton
    private lateinit var apiInterface: ApiInterface

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_poetry)

        initialization()
        setupToolbar()

        submitBtn.setOnClickListener {
            val poetryDataString = addPoetryData.text.toString()
            val poetNameString = addPoetName.text.toString()

            if (poetryDataString.isEmpty()) {
                addPoetryData.error = "Field is empty"
            } else {
                if (poetNameString.isEmpty()) {
                    addPoetName.error = "Field is empty"
                } else {
                    callApi(poetryDataString, poetNameString)
                    Toast.makeText(this@AddPoetry, "Calling Api", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun initialization() {
        toolbar = findViewById(R.id.add_poetry_toolbar)
        addPoetryData = findViewById(R.id.add_poetryData)
        addPoetName = findViewById(R.id.add_poetName)
        submitBtn = findViewById(R.id.submitDataBtn)
        val retrofit = ApiClient.getclient()
        apiInterface = retrofit.create(ApiInterface::class.java)
    }

    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }
    }

    private fun callApi(poetryData: String, poetName: String) {
        apiInterface.addpoetry(poetryData, poetName).enqueue(object : Callback<DeleteResponse> {
            override fun onResponse(call: Call<DeleteResponse>, response: Response<DeleteResponse>) {
                try {
                    if (response.body()?.status == "1") {
                        Toast.makeText(this@AddPoetry, response.body()?.message, Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this@AddPoetry, response.body()?.message, Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@AddPoetry, e.localizedMessage, Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<DeleteResponse>, t: Throwable) {
                Toast.makeText(this@AddPoetry, t.localizedMessage, Toast.LENGTH_SHORT).show()
            }
        })
    }
}
