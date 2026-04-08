package com.example.android.advancedcoroutines.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Green
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewModelScope
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.example.android.advancedcoroutines.PlantListViewModel
import com.example.android.advancedcoroutines.R
import com.example.android.advancedcoroutines.ui.theme.AdvancedAndroidCoroutinesTheme
import com.example.android.advancedcoroutines.utils.Injector
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: PlantListViewModel by viewModels {
        Injector.providePlantListViewModelFactory(this)
    }

    @OptIn(ExperimentalGlideComposeApi::class, ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AdvancedAndroidCoroutinesTheme {
                val listOfPlants by viewModel.plants.observeAsState(initial = emptyList())
                val showSpinner by viewModel.spinner.observeAsState(initial = true)
                val snackbarText by viewModel.snackbar.observeAsState()
                var openViewDialog by remember { mutableStateOf(false) }
                var openModal by remember { mutableStateOf(false) }
                var openModalA by remember { mutableStateOf(false) }
                // Show a snackbar whenever the [snackbar] is updated a non-null value
                LaunchedEffect(snackbarText) {
                    snackbarText?.let {
                        // A snackbar would be shown here. For now, we just consume the event.
                        viewModel.onSnackbarShown()
                    }
                }

                fun updateOpenModal(modal: Boolean): Unit {
                    openModal = modal
                }

                fun updateOpenModalA(modal: Boolean): Unit {
                    openModalA = modal
                }

                fun updateData() {
                    with(viewModel) {
                        viewModelScope.launch {
                            if (isFiltered()) {
                                clearGrowZoneNumber()
                            } else {
                                setGrowZoneNumber(9)
                            }
                        }

                    }
                }
                val drawerState: DrawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val scope = rememberCoroutineScope()
                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        ModalDrawerSheet { /* Drawer content */
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Spacer(Modifier.height(12.dp))
                                Text("Drawer Title", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.titleLarge)
                                HorizontalDivider()

                                Text("Section 1", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium)
                                NavigationDrawerItem(
                                    label = { Text("Item 1") },
                                    selected = false,
                                    onClick = { /* Handle click */ }
                                )
                                NavigationDrawerItem(
                                    label = { Text("Item 2") },
                                    selected = false,
                                    onClick = { /* Handle click */ }
                                )}

                        }
                    },
                ) {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        topBar = {
                            TopAppBar(
                                title = { Text(text = "Advanced Coroutines on Android") },
                                navigationIcon = {
                                    IconButton(onClick = {
                                        //openViewDialog = true
                                        scope.launch {
                                            drawerState.open()
                                        }
                                    }
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_menu),
                                            contentDescription = "Filter Menu"
                                        )
//                                    Icon(
//                                        imageVector = Icons.Filled.Menu,
//                                        contentDescription = "Localized description"
//                                    )
//                                    Icon(
//                                        //imageVector = Icons.AutoMirrored.Filled.ArrowBack,
//                                        imageVector = Icons.Default.Menu,
//                                        contentDescription = "Localized description"
//                                    )
                                    }
                                },
                                actions = {
                                    IconButton(onClick = { if(openModal) openModal = false else openModal = true }) {
                                        Image(
                                            painter = painterResource(id = R.drawable.vertical_menu),
                                            contentDescription = "Filter plants",
                                            modifier = Modifier.background(Green)
                                        )
                                    }
                                    IconButton(onClick = { updateData() }) {
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_filter_list_24dp),
                                            contentDescription = "Filter plants"
                                        )
                                    }

                                },

                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = Green
                                )
                            )
                        },
                        floatingActionButton = {
                            ExtendedFloatingActionButton(
                                text = { Text("Show drawer") },
                                icon = { Icon(Icons.Filled.Add, contentDescription = "") },
                                onClick = {
                                    scope.launch {
                                        drawerState.apply {
                                            if (isClosed) open() else close()
                                        }
                                    }
                                }
                            )
                        }
                    )
                    { innerPadding ->

                        if (openViewDialog) {
                            //openAlertDialog.value -> {
                            AlertDialogExample(
                                onDismissRequest = { openViewDialog = false },
                                onConfirmation = {
                                    openViewDialog = false
                                    println("Confirmation registered") // Add logic here to handle confirmation.
                                },
                                dialogTitle = "Alert dialog example",
                                dialogText = "This is an example of an alert dialog with buttons.",
                                icon = Icons.Default.Info
                            )
                            //}
                        }
                        if (openModal) {
                            Surface(
                                modifier = Modifier.fillMaxSize(),
                                color =  Color(0Xff000000).copy(alpha = 0.5f)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center
                                ) {
                                    CustomModal(updateOpenModal = { open ->
                                        updateOpenModal(open)
                                    }, openModal = openModal)
                                }
                            }
                            return@Scaffold
                        }
                        if (openModalA) {
                            Surface(
                                modifier = Modifier.fillMaxSize(),
                                color =  Color(0Xff000000).copy(alpha = 0.5f)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center
                                ) {
                                    CustomModalA(updateOpenModal = { open ->
                                        updateOpenModalA(open)
                                    }, openModal = openModalA)
                                }
                            }
                            return@Scaffold
                        }

                        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2)
                            ) {
                                items(listOfPlants) { plant ->
                                    Column(
                                        Modifier.size(width = 100.dp, height = 160.dp)
                                            .background(color = Green).padding(10.dp)
                                    ) {
                                        Box(Modifier.weight(0.7f)) {
                                            GlideImage(
                                                model = plant.imageUrl,
                                                contentDescription = plant.name,
                                                contentScale = ContentScale.FillWidth
                                            )
                                        }
                                        Box(
                                            Modifier.weight(0.3f).background(color = White)
                                                .fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(text = plant.name)
                                        }
                                    }
                                }

                            }
                            if (showSpinner) {
                                CircularProgressIndicator(
                                    modifier = Modifier.align(Alignment.BottomEnd).padding(30.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AlertDialogExample(
    onDismissRequest: () -> Unit,
    onConfirmation: () -> Unit,
    dialogTitle: String,
    dialogText: String,
    icon: ImageVector,
) {
    AlertDialog(
        icon = {
            Icon(icon, contentDescription = "Example Icon")
        },
        title = {
            Text(text = dialogTitle)
        },
        text = {
            Text(text = dialogText)
        },
        onDismissRequest = {
            onDismissRequest()
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirmation()
                }
            ) {
                Text("Confirm")
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onDismissRequest()
                }
            ) {
                Text("Dismiss")
            }
        }
    )
}
@Composable
fun CustomModal(updateOpenModal: (Boolean) -> Unit, openModal: Boolean) {
    Surface(
        color = Green,
        shape = RoundedCornerShape(10.dp) // 원하는 만큼 라운드코너
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("All")
            Text("Active")
            Text("Completed")
            Image(
                modifier = Modifier
                    .size(48.dp)
                    .align(Alignment.End)
                    .clickable { updateOpenModal(!openModal) },
                painter = painterResource(id = R.drawable.cancel),
                contentDescription = "modal_close",
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
@Composable
fun CustomModalA(updateOpenModal: (Boolean) -> Unit, openModal: Boolean) {
    Surface(
        color = Green,
        shape = RoundedCornerShape(10.dp) // 원하는 만큼 라운드코너
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Clear completed")
            Text("Refresh")
            Image(
                modifier = Modifier
                    .size(48.dp)
                    .align(Alignment.End)
                    .clickable { updateOpenModal(!openModal) },
                painter = painterResource(id = R.drawable.cancel),
                contentDescription = "modal_close",
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}