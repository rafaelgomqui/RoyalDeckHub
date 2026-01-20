package com.royaldeckhub.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.royaldeckhub.app.data.model.Comment
import com.royaldeckhub.app.data.model.Element
import com.royaldeckhub.app.data.repository.MockRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class MainViewModel : ViewModel() {

    private val _searchText = MutableStateFlow("")
    val searchText: StateFlow<String> = _searchText.asStateFlow()
    
    // We expose a flow of favorites, elements, login state from repository
    // In a real app we would collect flows from repository, here we will just expose methods/properties wrapping repository
    // Since MockRepository uses mutableStateOf/mutableStateListOf, we can just read them in Composable, 
    // but for ViewModel pattern we might want to expose them as Flows or State.
    // However, given MockRepository is already "Reactive" via Compose State, we validly can use it.
    // But to follow requirements of "Control de Estado" and "ViewModel", let's wrap logic.

    val elements = MockRepository.elements
    
    // Derived state for filtered elements
    val filteredElements: StateFlow<List<Element>> = _searchText
        .combine(MutableStateFlow(elements)) { text, list ->
            if (text.isBlank()) {
                list
            } else {
                list.filter { 
                    it.name.contains(text, ignoreCase = true) 
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), elements)

    fun onSearchTextChange(text: String) {
        _searchText.value = text
    }

    // Favorites
    // Expose favorites as a list of elements
    val favoriteElements: List<Element>
        get() = elements.filter { MockRepository.isFavorite(it.id) }
        
    fun isFavorite(id: Int): Boolean = MockRepository.isFavorite(id)
    
    fun toggleFavorite(id: Int) {
        MockRepository.toggleFavorite(id)
    }

    // Login
    val isLoggedIn: Boolean
        get() = MockRepository.isLoggedIn.value
        
    fun toggleLogin() {
        MockRepository.toggleLogin()
    }
    
    // Comments
    fun getComments(elementId: Int): List<Comment> = MockRepository.getCommentsFor(elementId)
    
    fun addComment(elementId: Int, text: String, author: String) {
        MockRepository.addComment(elementId, text, author)
    }
    
    fun getElementByName(name: String): Element? {
        return MockRepository.getElementByName(name)
    }

    // Selection State for Master-Detail (Expanded Mode)
    private val _selectedElement = MutableStateFlow<Element?>(null)
    val selectedElement: StateFlow<Element?> = _selectedElement.asStateFlow()

    fun selectElement(element: Element?) {
        _selectedElement.value = element
    }
}
