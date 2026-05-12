package com.example.poetryapp.Adapter

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import androidx.recyclerview.widget.RecyclerView
import com.example.poetryapp.APi.ApiClient
import com.example.poetryapp.APi.ApiInterface
import com.example.poetryapp.Models.PoetryModel
import com.example.poetryapp.R
import com.example.poetryapp.Response.DeleteResponse
import com.example.poetryapp.UpdateActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class PoetryAdapter(private val context: Context, private val poetryModels: MutableList<PoetryModel>) :
    RecyclerView.Adapter<PoetryAdapter.ViewHolder>() {

    private val apiInterface: ApiInterface = ApiClient.getclient().create(ApiInterface::class.java)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.poetry_list_design, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, @SuppressLint("RecyclerView") position: Int) {
        holder.poetName.text = poetryModels[position].poet_name
        holder.poetry.text = poetryModels[position].poetry_data
        holder.dateTime.text = poetryModels[position].date_time

        holder.deleteBtn.setOnClickListener {
            deletePoetry(poetryModels[position].id.toString(), position)
        }

        holder.updateBtn.setOnClickListener {
            val intent = Intent(context, UpdateActivity::class.java)
            intent.putExtra("p_id", poetryModels[position].id)
            intent.putExtra("p_data", poetryModels[position].poetry_data)
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int {
        return poetryModels.size
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val poetName: TextView = itemView.findViewById(R.id.poetName)
        val poetry: TextView = itemView.findViewById(R.id.poetryData)
        val dateTime: TextView = itemView.findViewById(R.id.poetryDateTime)
        val updateBtn: AppCompatButton = itemView.findViewById(R.id.updateBTN)
        val deleteBtn: AppCompatButton = itemView.findViewById(R.id.deleteBTN)
    }

    private fun deletePoetry(id: String, position: Int) {
        apiInterface.deletepoetry(id).enqueue(object : Callback<DeleteResponse> {
            override fun onResponse(call: Call<DeleteResponse>, response: Response<DeleteResponse>) {
                try {
                    if (response.body()?.status == "1") {
                        poetryModels.removeAt(position)
                        notifyDataSetChanged()
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, e.localizedMessage, Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<DeleteResponse>, t: Throwable) {
                Toast.makeText(context, t.localizedMessage, Toast.LENGTH_SHORT).show()
            }
        })
    }
}
