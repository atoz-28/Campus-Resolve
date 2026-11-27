package com.campusresolve.app.ui.screens.admin

import android.text.format.DateFormat
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.campusresolve.app.data.repository.IssueReport
import com.campusresolve.app.ui.components.Eyebrow
import com.campusresolve.app.ui.components.EmptyState
import com.campusresolve.app.ui.components.PageHeading
import com.campusresolve.app.ui.components.ReportCard
import com.campusresolve.app.ui.components.ReportLoadState
import com.campusresolve.app.ui.theme.CampusNavy
import com.campusresolve.app.viewModel.IssueViewModel

private val reportStatuses=listOf("All","Pending","In Progress","Resolved")

@Composable
fun AdminScreen(viewModel:IssueViewModel,onReportSelected:(String)->Unit) {
    val reports by viewModel.issues.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val loadError by viewModel.loadError.collectAsState()
    val context=LocalContext.current
    var search by rememberSaveable{mutableStateOf("")}
    var selectedStatus by rememberSaveable{mutableStateOf("All")}
    val filtered=reports.filter { report ->
        (search.isBlank() || report.title.contains(search,true) || report.description.contains(search,true) || report.location.contains(search,true)) &&
            (selectedStatus=="All" || report.status.equals(selectedStatus,true))
    }.sortedWith(compareBy<IssueReport>({ when { it.status.equals("Pending",true)->0; it.status.contains("progress",true)->1; else->2 } },{it.createdAt?.seconds ?: Long.MAX_VALUE}))

    Column(Modifier.fillMaxSize().padding(horizontal=22.dp)) {
        Column(Modifier.padding(top=20.dp,bottom=10.dp)) {
            Eyebrow("Campus operations")
            Spacer(Modifier.height(7.dp))
            PageHeading("Report management","Search, filter, and review the campus queue.")
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                QueueMetric("Pending",reports.count{it.status.equals("Pending",true)},Modifier.weight(1f))
                QueueMetric("In progress",reports.count{it.status.contains("progress",true)},Modifier.weight(1f))
                QueueMetric("Resolved",reports.count{it.status.contains("resolv",true)},Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(search,{search=it},Modifier.fillMaxWidth(),singleLine=true,label={Text("Search reports")},placeholder={Text("Title, description, or location")})
            Spacer(Modifier.height(6.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(7.dp)) {
                reportStatuses.forEach { status -> FilterChip(selectedStatus==status,{selectedStatus=status},label={Text(status)}) }
            }
        }
        if (isLoading || loadError != null) {
            ReportLoadState(isLoading, loadError, viewModel::retryObservingIssues)
        } else if(filtered.isEmpty()) {
            EmptyState(if(reports.isEmpty())"The queue is clear" else "No matching reports",if(reports.isEmpty())"New student submissions will appear here." else "Try another search term or status.")
        } else {
            LazyColumn(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                items(filtered,key={it.id}) { report ->
                    val date=report.createdAt?.let{DateFormat.getMediumDateFormat(context).format(it.toDate())}
                    ReportCard(report.title,report.location,report.status,date,report.description,onClick={onReportSelected(report.id)})
                }
            }
        }
    }
}

@Composable
private fun QueueMetric(label:String,value:Int,modifier:Modifier=Modifier) {
    androidx.compose.material3.Surface(modifier,color=MaterialTheme.colorScheme.surface,shape=androidx.compose.foundation.shape.RoundedCornerShape(10.dp),border=androidx.compose.foundation.BorderStroke(1.dp,MaterialTheme.colorScheme.outline)) {
        Column(Modifier.padding(horizontal=12.dp,vertical=10.dp)) {
            Text(value.toString(),style=MaterialTheme.typography.titleLarge,color=CampusNavy)
            Text(label,style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.onSurfaceVariant,maxLines=1)
        }
    }
}
