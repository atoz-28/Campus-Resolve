package com.campusresolve.app.ui.screens.reports

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.campusresolve.app.ui.components.Eyebrow
import com.campusresolve.app.ui.components.EmptyState
import com.campusresolve.app.ui.components.PageHeading
import com.campusresolve.app.ui.components.ReportCard
import com.campusresolve.app.ui.components.ReportLoadState
import com.campusresolve.app.viewModel.IssueViewModel

private val reportFilters = listOf("All", "Pending", "In Progress", "Resolved")

@Composable
fun ReportsScreen(viewModel: IssueViewModel, onReportSelected: (String) -> Unit) {
    val reports by viewModel.issues.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val loadError by viewModel.loadError.collectAsState()
    val context = LocalContext.current
    var selected by rememberSaveable { mutableStateOf("All") }
    val sorted = reports.sortedByDescending { it.createdAt?.seconds ?: 0L }.filter { selected == "All" || it.status.equals(selected, true) }
    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp)) {
        Column(Modifier.padding(top = 22.dp, bottom = 8.dp)) {
            Eyebrow("Student portal")
            Spacer(Modifier.height(8.dp))
            PageHeading("Your reports", "Every concern you’ve raised, in one place.")
            Spacer(Modifier.height(18.dp))
            Text("${reports.size} reports submitted", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(reportFilters.size) { index ->
                    val filter = reportFilters[index]
                    FilterChip(selected == filter, { selected = filter }, label = { Text(filter) })
                }
            }
        }
        if (isLoading || loadError != null) {
            ReportLoadState(isLoading, loadError, viewModel::retryObservingIssues)
        } else if (sorted.isEmpty()) {
            EmptyState(if (reports.isEmpty()) "No reports yet" else "No reports match this status", if (reports.isEmpty()) "Submit a campus concern and its progress will be easy to follow here." else "Choose another status to see more reports.", Modifier.padding(top = 12.dp))
        } else {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(sorted, key = { it.id }) { report ->
                    val date = report.createdAt?.let { DateFormat.getMediumDateFormat(context).format(it.toDate()) }
                    ReportCard(report.title, report.location, report.status, date, report.description, onClick = { onReportSelected(report.id) })
                }
            }
        }
    }
}
