package com.campusresolve.app.ui.screens.home

import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.campusresolve.app.ui.components.CampusPage
import com.campusresolve.app.ui.components.CampusPrimaryButton
import com.campusresolve.app.ui.components.Eyebrow
import com.campusresolve.app.ui.components.EmptyState
import com.campusresolve.app.ui.components.ReportCard
import com.campusresolve.app.ui.components.ReportLoadState
import com.campusresolve.app.ui.components.SectionHeader
import com.campusresolve.app.ui.theme.CampusNavy
import com.campusresolve.app.ui.theme.CampusTeal
import com.campusresolve.app.viewModel.IssueViewModel

@Composable
fun HomeScreen(viewModel: IssueViewModel, onReportIssue: () -> Unit, onMyReports: () -> Unit, onReportSelected: (String) -> Unit = {}) {
    val reports by viewModel.issues.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val loadError by viewModel.loadError.collectAsState()
    val context = LocalContext.current
    val recent = reports.sortedByDescending { it.createdAt?.seconds ?: 0L }.take(3)
    val openCount = reports.count { !it.status.equals("Resolved", true) }

    CampusPage {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Eyebrow("CampusResolve")
            Text("STUDENT PORTAL", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(18.dp))
        Surface(color = CampusNavy, shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.fillMaxWidth().padding(22.dp)) {
                Eyebrow("Your campus, your voice", Color(0xFF9BC7C0))
                Spacer(Modifier.height(12.dp))
                Text("Notice something?\nLet’s get it fixed.", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                Spacer(Modifier.height(9.dp))
                Text("A clear report helps the right campus team act.", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = .78f))
                Spacer(Modifier.height(20.dp))
                CampusPrimaryButton("＋  Submit a report", onReportIssue, Modifier.fillMaxWidth())
            }
        }
        Spacer(Modifier.height(16.dp))
        Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .65f), shape = RoundedCornerShape(10.dp)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Your open reports", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(openCount.toString(), style = MaterialTheme.typography.headlineSmall, color = CampusNavy)
                }
                Box(Modifier.background(CampusTeal.copy(alpha=.12f), RoundedCornerShape(8.dp)).padding(horizontal=12.dp, vertical=8.dp)) {
                    Text(if (openCount == 0) "All caught up" else "Still open", style = MaterialTheme.typography.labelMedium, color = CampusTeal)
                }
            }
        }
        Spacer(Modifier.height(28.dp))
        SectionHeader("Recent reports", "View all", onMyReports)
        Spacer(Modifier.height(12.dp))
        if (isLoading || loadError != null) {
            ReportLoadState(isLoading, loadError, viewModel::retryObservingIssues)
        } else if (recent.isEmpty()) {
            EmptyState("Your first report starts here", "When you submit a concern, its status and updates will appear in this list.")
        } else recent.forEach { report ->
            val date = report.createdAt?.let { DateFormat.getMediumDateFormat(context).format(it.toDate()) }
            ReportCard(report.title, report.location, report.status, date, onClick = { onReportSelected(report.id) })
            Spacer(Modifier.height(10.dp))
        }
    }
}
