package com.example.poetryapp.Response

import com.example.poetryapp.Models.PoetryModel

data class GetPoetryResponse(
    val status: String,
    val message: String,
    val data: List<PoetryModel>
)
