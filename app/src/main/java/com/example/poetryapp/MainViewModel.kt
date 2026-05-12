package com.example.poetryapp

import androidx.lifecycle.ViewModel
import com.example.poetryapp.Data.PoemRepository
import com.example.poetryapp.Models.Poem
import com.example.poetryapp.Models.Poet
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class MainViewModel(private val repository: PoemRepository) : ViewModel() {
    private val _poemOfTheDay = MutableStateFlow<Poem?>(null)
    val poemOfTheDay: StateFlow<Poem?> = _poemOfTheDay

    private val _poets = MutableStateFlow<List<Poet>>(emptyList())
    val poets: StateFlow<List<Poet>> = _poets

    private val _selectedPoetPoems = MutableStateFlow<List<Poem>>(emptyList())
    val selectedPoetPoems: StateFlow<List<Poem>> = _selectedPoetPoems

    private val _selectedPoet = MutableStateFlow<Poet?>(null)
    val selectedPoet: StateFlow<Poet?> = _selectedPoet

    private val _currentPoem = MutableStateFlow<Poem?>(null)
    val currentPoem: StateFlow<Poem?> = _currentPoem

    private val _allPoems = MutableStateFlow<List<Poem>>(emptyList())
    val allPoems: StateFlow<List<Poem>> = _allPoems

    private val _userName = MutableStateFlow("Guest")
    val userName: StateFlow<String> = _userName

    private val _userEmail = MutableStateFlow("")
    val userEmail: StateFlow<String> = _userEmail

    init {
        loadContent()
    }

    private fun loadContent() {
        _poemOfTheDay.value = repository.getPoemOfTheDay()
        _poets.value = repository.getPoets()
        _allPoems.value = repository.getPoems()
    }

    fun updateUserInfo(name: String, email: String) {
        _userName.value = name
        _userEmail.value = email
    }

    fun loadPoemsByPoet(poetName: String) {
        _selectedPoetPoems.value = repository.getPoemsByPoet(poetName)
        _selectedPoet.value = repository.getPoetByName(poetName)
    }

    fun loadPoemById(poemId: Int) {
        _currentPoem.value = repository.getPoemById(poemId)
    }
}
