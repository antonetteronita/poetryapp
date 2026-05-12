package com.example.poetryapp

import android.os.Bundle
import android.util.Log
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

class UpdateActivity : AppCompatActivity() {
    private lateinit var toolbar: Toolbar
    private lateinit var poetryDataUpdate: EditText
    private lateinit var updateBtn: AppCompatButton
    private var poetryId: Int = 0
    private var poetryDataString: String? = null
    private lateinit var apiInterface: ApiInterface

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_update)
        initialization()
        setupActionBar()

        updateBtn.setOnClickListener {
            val pData = poetryDataUpdate.text.toString()
            if (pData == "") {
                poetryDataUpdate.error = "Field is empty"
            } else {
                callApi(pData, poetryId.toString())
            }
        }
    }

    private fun initialization() {
        toolbar = findViewById(R.id.update_poetry_toolbar)
        poetryDataUpdate = findViewById(R.id.update_poetryData)
        updateBtn = findViewById(R.id.updateDataBtn)
        poetryId = intent.getIntExtra("p_id", 0)
        poetryDataString = intent.getStringExtra("p_data")
        poetryDataUpdate.setText(poetryDataString)
        val retrofit = ApiClient.getclient()
        apiInterface = retrofit.create(ApiInterface::class.java)
    }

    private fun setupActionBar() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }
    }

    private fun callApi(pData: String, pId: String) {
        apiInterface.updatepoetry(pData, pId).enqueue(object : Callback<DeleteResponse> {
            override fun onResponse(call: Call<DeleteResponse>, response: Response<DeleteResponse>) {
                try {
                    if (response.body()?.status == "1") {
                        Toast.makeText(this@UpdateActivity, "Data Update Success", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this@UpdateActivity, "Data Not Updated", Toast.LENGTH_SHORT).show()
                        Log.e("Error", "Update failed")
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@UpdateActivity, e.localizedMessage, Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<DeleteResponse>, t: Throwable) {
                Toast.makeText(this@UpdateActivity, t.localizedMessage, Toast.LENGTH_SHORT).show()
            }
        })
    }
}
