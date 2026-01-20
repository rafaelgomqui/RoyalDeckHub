package com.royaldeckhub.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.royaldeckhub.app.R
import com.royaldeckhub.app.data.model.Element
import com.royaldeckhub.app.ui.components.ElementCard

@Composable
fun ElemListScreen(
    elements: List<Element>,
    favoriteIds: List<Int>,
    searchText: String,
    onSearchChange: (String) -> Unit,
    onElementClick: (Element) -> Unit,
    onFavClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    isExpanded: Boolean = false
) {
    Column(modifier = modifier.fillMaxSize()) {
        // Search Bar
        OutlinedTextField(
            value = searchText,
            onValueChange = onSearchChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            placeholder = { Text(stringResource(R.string.search_placeholder)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            singleLine = true
        )

        val columns = if (isExpanded) GridCells.Fixed(1) else GridCells.Fixed(2)

        LazyVerticalGrid(
            columns = columns,
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(elements) { element ->
                ElementCard(
                    element = element,
                    isFavorite = favoriteIds.contains(element.id),
                    onElementClick = { onElementClick(element) },
                    onFavClick = onFavClick
                )
            }
        }
    }
}
