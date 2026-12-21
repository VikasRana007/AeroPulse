package com.vikas.create

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.vikas.create.contract.CreateWatchlistUiEffect
import com.vikas.create.contract.CreateWatchlistUiIntent
import com.vikas.create.contract.CreateWatchlistUiState
import com.vikas.domain.model.Priority
import com.vikas.uicomponents.R
import com.vikas.uicomponents.component.AeroPulseBodyText
import com.vikas.uicomponents.component.AeroPulseLabelText
import com.vikas.uicomponents.component.AeroPulseTitleText
import kotlinx.coroutines.flow.collectLatest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateWatchlistScreen(
    viewModel: CreateWatchlistViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val savedMessage = stringResource(R.string.watchlist_saved_toast)

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collectLatest { effect ->
            when (effect) {
                is CreateWatchlistUiEffect.NavigateBack -> onNavigateBack()
                is CreateWatchlistUiEffect.WatchlistSaved -> snackbarHostState.showSnackbar(savedMessage)
                is CreateWatchlistUiEffect.ShowSnackBar -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { AeroPulseTitleText(stringResource(R.string.create_watchlist_title)) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.onIntent(CreateWatchlistUiIntent.BackClicked) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        CreateWatchlistContent(
            state = state,
            onIntent = viewModel::onIntent,
            modifier = Modifier.padding(paddingValues)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateWatchlistContent(
    state: CreateWatchlistUiState,
    onIntent: (CreateWatchlistUiIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val agencies = remember { listOf("NASA", "SpaceX", "Blue Origin", "ESA", "General") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        val purple40 = androidx.compose.ui.graphics.Color(0xFF6650A4)

        OutlinedTextField(
            value = state.title,
            onValueChange = { onIntent(CreateWatchlistUiIntent.TitleChanged(it)) },
            label = { Text(stringResource(R.string.mission_title_label)) },
            isError = state.titleError != null,
            supportingText = {
                state.titleError?.let {
                    AeroPulseBodyText(text = it, color = MaterialTheme.colorScheme.error)
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                focusedBorderColor = purple40,
                unfocusedBorderColor = purple40.copy(alpha = 0.6f),
                cursorColor = purple40
            )
        )

        AeroPulseTitleText(stringResource(R.string.target_agency_label))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            agencies.forEach { agency ->
                FilterChip(
                    selected = state.selectedAgency == agency,
                    onClick = { onIntent(CreateWatchlistUiIntent.AgencySelected(agency)) },
                    label = { Text(agency) }
                )
            }
        }

        AeroPulseTitleText(stringResource(R.string.target_launch_date_label))
        val selectDateText = stringResource(R.string.select_launch_date)
        val formattedDate = remember(state.targetDateEpochMs, selectDateText) {
            state.targetDateEpochMs?.let {
                SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(it))
            } ?: selectDateText
        }
        OutlinedButton(
            onClick = { showDatePicker = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.CalendarToday, contentDescription = null)
            Spacer(modifier = Modifier.padding(4.dp))
            AeroPulseLabelText(formattedDate)
        }
        state.dateError?.let {
            AeroPulseBodyText(text = it, color = MaterialTheme.colorScheme.error)
        }

        AeroPulseTitleText(stringResource(R.string.watch_priority_label))
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            Priority.entries.forEachIndexed { index, priority ->
                SegmentedButton(
                    selected = state.priority == priority,
                    onClick = { onIntent(CreateWatchlistUiIntent.PrioritySelected(priority)) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = Priority.entries.size)
                ) {
                    Text(priority.name.lowercase().replaceFirstChar { it.uppercase() })
                }
            }
        }

        OutlinedTextField(
            value = state.notes,
            onValueChange = { onIntent(CreateWatchlistUiIntent.NotesChanged(it)) },
            label = { Text(stringResource(R.string.personal_notes_label)) },
            isError = state.notesError != null,
            supportingText = {
                state.notesError?.let {
                    AeroPulseBodyText(text = it, color = MaterialTheme.colorScheme.error)
                } ?: AeroPulseBodyText("${state.notes.length}/250")
            },
            maxLines = 4,
            modifier = Modifier.fillMaxWidth(),
            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                focusedBorderColor = purple40,
                unfocusedBorderColor = purple40.copy(alpha = 0.6f),
                cursorColor = purple40
            )
        )

        Button(
            onClick = { onIntent(CreateWatchlistUiIntent.SaveClicked) },
            enabled = state.isFormValid && !state.isSaving,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (state.isSaving) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
            } else {
                AeroPulseBodyText(stringResource(R.string.save_watchlist_button))
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        onIntent(CreateWatchlistUiIntent.DateSelected(it))
                    }
                    showDatePicker = false
                }) {
                    AeroPulseBodyText(stringResource(R.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    AeroPulseBodyText(stringResource(R.string.cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
