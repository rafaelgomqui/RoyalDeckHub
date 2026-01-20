package com.royaldeckhub.app.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.royaldeckhub.app.R
import com.royaldeckhub.app.data.model.Element

@Composable
fun FavListScreen(
    elements: List<Element>,
    favoriteIds: List<Int>,
    onElementClick: (Element) -> Unit,
    onRemoveFav: (Int) -> Unit,
    modifier: Modifier = Modifier,
    isExpanded: Boolean = false
) {
    val favElements = elements.filter { favoriteIds.contains(it.id) }
    
    var showDialog by remember { mutableStateOf(false) }
    var elementToDeleteId by remember { mutableStateOf<Int?>(null) }

    if (favElements.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.no_favorites),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    } else {
        ElemListScreen(
            elements = favElements,
            favoriteIds = favoriteIds,
            searchText = "",
            onSearchChange = {},
            onElementClick = onElementClick,
            onFavClick = { id -> 
                elementToDeleteId = id
                showDialog = true
            },
            modifier = modifier,
            isExpanded = isExpanded
        )
    }
    
    if (showDialog && elementToDeleteId != null) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(stringResource(R.string.delete_favorite_title)) },
            text = { Text(stringResource(R.string.delete_favorite_msg)) },
            confirmButton = {
                Button(
                    onClick = {
                        elementToDeleteId?.let { onRemoveFav(it) }
                        showDialog = false
                        elementToDeleteId = null
                    }
                ) {
                    Text(stringResource(R.string.confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}
