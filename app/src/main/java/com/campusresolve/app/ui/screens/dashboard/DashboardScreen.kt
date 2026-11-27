package com.campusresolve.app.ui.screens.dashboard

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.campusresolve.app.ui.components.CampusPage
import com.campusresolve.app.ui.components.Eyebrow
import com.campusresolve.app.ui.components.EmptyState
import com.campusresolve.app.ui.components.PageHeading
import com.campusresolve.app.ui.components.ReportCard
import com.campusresolve.app.ui.components.ReportLoadState
import com.campusresolve.app.ui.components.SectionHeader
import com.campusresolve.app.ui.components.StatusDistribution
import com.campusresolve.app.ui.theme.CampusNavy
import com.campusresolve.app.viewModel.IssueViewModel

@Composable
fun DashboardScreen(viewModel: IssueViewModel, role: String? = "student", onReportSelected: (String) -> Unit = {}) {
    val reports by viewModel.issues.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val loadError by viewModel.loadError.collectAsState()
    val pending = reports.count { it.status.equals("Pending", true) }
    val inProgress = reports.count { it.status.contains("progress", true) }
    val resolved = reports.count { it.status.contains("resolv", true) }
    val isAdmin = role == "admin"
    val context = LocalContext.current

    if (isAdmin) {
        val needsAttention = reports.filter { !it.status.equals("Resolved", true) }
            .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }.take(4)
        CampusPage {
            Eyebrow("Campus operations")
            Spacer(Modifier.height(10.dp))
            PageHeading("Issues that need\na response", "Review open reports in the order they arrived.")
            Spacer(Modifier.height(20.dp))
            StatusDistribution(pending, inProgress, resolved, "Live report queue")
            Spacer(Modifier.height(28.dp))
            SectionHeader("Needs attention")
            Spacer(Modifier.height(12.dp))
            if (isLoading || loadError != null) {
                ReportLoadState(isLoading, loadError, viewModel::retryObservingIssues)
            } else if (needsAttention.isEmpty()) EmptyState("Queue is clear", "New student reports will appear here.")
            else needsAttention.forEach { report ->
                val date = report.createdAt?.let { DateFormat.getMediumDateFormat(context).format(it.toDate()) }
                ReportCard(report.title, report.location, report.status, date, report.description, onClick = { onReportSelected(report.id) })
                Spacer(Modifier.height(10.dp))
            }
        }
    } else {
        val recent = reports.sortedByDescending { it.createdAt?.seconds ?: 0L }.take(5)
        CampusPage {
            Eyebrow("Your activity")
            Spacer(Modifier.height(10.dp))
            PageHeading("A clear view of\nyour reports.", "See what’s moving and what still needs attention.")
            Spacer(Modifier.height(20.dp))
            StatusDistribution(pending, inProgress, resolved, "Your report progress")
            Spacer(Modifier.height(24.dp))
            val completed = if (reports.isEmpty()) 0 else (resolved * 100 / reports.size)
            Surface(color = CampusNavy, shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)) {
                Column(Modifier.fillMaxWidth().padding(18.dp)) {
                    Eyebrow("Resolved so far", Color(0xFFA9D0CA))
                    Spacer(Modifier.height(7.dp))
                    Text("$completed%", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    Spacer(Modifier.height(6.dp))
                    Text(if (reports.isEmpty()) "Your report progress will appear here." else "$resolved of ${reports.size} reports resolved", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha=.8f))
                }
            }
            Spacer(Modifier.height(28.dp))
            SectionHeader("Recent activity")
            Spacer(Modifier.height(10.dp))
            if (isLoading || loadError != null) {
                ReportLoadState(isLoading, loadError, viewModel::retryObservingIssues)
            } else if (recent.isEmpty()) EmptyState("No activity yet", "Submit a report to start tracking its progress.")
            else recent.forEachIndexed { index, report ->
                val date = report.createdAt?.let { DateFormat.getMediumDateFormat(context).format(it.toDate()) }
                ReportCard(report.title, report.location, report.status, date, onClick = { onReportSelected(report.id) })
                if (index < recent.lastIndex) Spacer(Modifier.height(10.dp))
            }
        }
    }
}
