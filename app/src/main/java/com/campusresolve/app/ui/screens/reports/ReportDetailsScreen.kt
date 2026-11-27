package com.campusresolve.app.ui.screens.reports

import android.text.format.DateFormat
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.campusresolve.app.ui.components.CampusPage
import com.campusresolve.app.ui.components.CampusTextField
import com.campusresolve.app.ui.components.Eyebrow
import com.campusresolve.app.ui.components.EmptyState
import com.campusresolve.app.ui.components.PageHeading
import com.campusresolve.app.ui.components.ReportProgress
import com.campusresolve.app.ui.components.ReportLoadState
import com.campusresolve.app.ui.components.StatusBadge
import com.campusresolve.app.ui.theme.CampusNavy
import com.campusresolve.app.ui.theme.CampusTeal
import com.campusresolve.app.viewModel.IssueViewModel

@Composable
fun ReportDetailsScreen(reportId:String,viewModel:IssueViewModel,isAdmin:Boolean=false,onBack:()->Unit={}) {
    val reports by viewModel.issues.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val loadError by viewModel.loadError.collectAsState()
    val report=reports.firstOrNull{it.id==reportId}
    val context=LocalContext.current
    var editing by rememberSaveable{mutableStateOf(false)}
    var confirmingDelete by rememberSaveable{mutableStateOf(false)}
    var editTitle by rememberSaveable{mutableStateOf("")}
    var editDescription by rememberSaveable{mutableStateOf("")}
    var editLocation by rememberSaveable{mutableStateOf("")}

    CampusPage {
        TextButton(onClick=onBack) { Text("←  Back to reports",color=CampusTeal) }
        if (report == null && (isLoading || loadError != null)) {
            ReportLoadState(isLoading, loadError, viewModel::retryObservingIssues)
        } else if(report==null) {
            Eyebrow("Report")
            Spacer(Modifier.height(8.dp))
            PageHeading("Report unavailable")
            EmptyState("This report isn’t available","It may have been removed or is no longer available to your account.")
        } else {
            Eyebrow(if(isAdmin)"ADMIN REVIEW  /  REPORT" else "YOUR REPORT")
            Spacer(Modifier.height(8.dp))
            androidx.compose.material3.Surface(color=CampusNavy,shape=RoundedCornerShape(14.dp)) {
                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                        Text("CASE",style=MaterialTheme.typography.labelSmall,color=Color.White.copy(alpha=.72f))
                        StatusBadge(report.status,true)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(report.title,style=MaterialTheme.typography.headlineSmall,color=Color.White)
                    Spacer(Modifier.height(5.dp))
                    Text(report.location,style=MaterialTheme.typography.bodyMedium,color=Color.White.copy(alpha=.8f))
                }
            }
            Spacer(Modifier.height(20.dp))
            Text("Progress",style=MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(13.dp))
            ReportProgress(report.status)
            Spacer(Modifier.height(22.dp))
            HorizontalDivider(color=MaterialTheme.colorScheme.outline)
            Spacer(Modifier.height(18.dp))
            Eyebrow("Description")
            Spacer(Modifier.height(7.dp))
            Text(report.description,style=MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                androidx.compose.material3.Surface(Modifier.weight(1f),color=MaterialTheme.colorScheme.surfaceVariant.copy(alpha=.65f),shape=RoundedCornerShape(10.dp)) {
                    Column(Modifier.padding(14.dp)) {
                        Text("LOCATION",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(5.dp))
                        Text(report.location,style=MaterialTheme.typography.labelLarge,color=CampusNavy)
                    }
                }
                androidx.compose.material3.Surface(Modifier.weight(1f),color=MaterialTheme.colorScheme.surfaceVariant.copy(alpha=.65f),shape=RoundedCornerShape(10.dp)) {
                    Column(Modifier.padding(14.dp)) {
                        Text("SUBMITTED",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(5.dp))
                        Text(report.createdAt?.let{DateFormat.getMediumDateFormat(context).format(it.toDate())} ?: "Date unavailable",style=MaterialTheme.typography.labelLarge,color=CampusNavy)
                    }
                }
            }
            if(isAdmin) {
                Spacer(Modifier.height(24.dp))
                HorizontalDivider(color=MaterialTheme.colorScheme.outline)
                Spacer(Modifier.height(16.dp))
                Eyebrow("Management")
                Spacer(Modifier.height(10.dp))
                Text("Update status",style=MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                    listOf("Pending","In Progress","Resolved").forEach { status ->
                        FilterChip(report.status.equals(status,true),{
                            viewModel.updateIssueStatus(report.id,status,
                                onSuccess={Toast.makeText(context,"Status updated",Toast.LENGTH_SHORT).show()},
                                onFailure={Toast.makeText(context,"Update failed",Toast.LENGTH_SHORT).show()})
                        },label={Text(status)})
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick={
                        editTitle=report.title;editDescription=report.description;editLocation=report.location;editing=true
                    }) { Text("Edit details") }
                    TextButton(onClick={confirmingDelete=true}) { Text("Delete report",color=MaterialTheme.colorScheme.error) }
                }
            }
        }
    }

    if(editing && report!=null) AlertDialog(
        onDismissRequest={editing=false},title={Text("Edit report")},
        text={Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
            CampusTextField(editTitle,{editTitle=it},"Title")
            CampusTextField(editDescription,{editDescription=it},"Description",singleLine=false,minLines=3,maxLines=5)
            CampusTextField(editLocation,{editLocation=it},"Location")
        }},
        confirmButton={TextButton(onClick={
            if(editTitle.isBlank()||editDescription.isBlank()||editLocation.isBlank()) Toast.makeText(context,"Complete all fields",Toast.LENGTH_SHORT).show()
            else viewModel.updateIssueDetails(report.id,editTitle.trim(),editDescription.trim(),editLocation.trim(),
                onSuccess={editing=false;Toast.makeText(context,"Report updated",Toast.LENGTH_SHORT).show()},
                onFailure={Toast.makeText(context,"Edit failed",Toast.LENGTH_SHORT).show()})
        }) { Text("Save changes") }},
        dismissButton={TextButton(onClick={editing=false}){Text("Cancel")}}
    )
    if(confirmingDelete && report!=null) AlertDialog(
        onDismissRequest={confirmingDelete=false},
        title={Text("Delete this report?")},
        text={Text("This removes the report from the campus queue and cannot be undone.")},
        confirmButton={TextButton(onClick={
            viewModel.deleteIssue(report.id,
                onSuccess={confirmingDelete=false;Toast.makeText(context,"Report deleted",Toast.LENGTH_SHORT).show();onBack()},
                onFailure={Toast.makeText(context,"Delete failed",Toast.LENGTH_SHORT).show()})
        }) { Text("Delete",color=MaterialTheme.colorScheme.error) }},
        dismissButton={TextButton(onClick={confirmingDelete=false}){Text("Cancel")}}
    )
}
