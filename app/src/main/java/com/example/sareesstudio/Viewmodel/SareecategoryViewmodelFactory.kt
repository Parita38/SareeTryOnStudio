package com.example.sareesstudio.Viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class SareecategoryViewmodelFactory (private val repository: SareeCategoryDataRepository) : ViewModelProvider.Factory {
  /*  override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SareecategoryDataViewModel::class.java)) {
            return SareecategoryDataViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }*/
}