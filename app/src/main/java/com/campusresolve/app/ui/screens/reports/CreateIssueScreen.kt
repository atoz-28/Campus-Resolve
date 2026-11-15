package com.campusresolve.app.ui.screens.reports

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.campusresolve.app.ui.components.CampusPage
import com.campusresolve.app.ui.components.CampusTextField
import com.campusresolve.app.ui.components.Eyebrow
import com.campusresolve.app.ui.components.PageHeading
import com.campusresolve.app.viewModel.IssueViewModel

@Composable
fun CreateIssueScreen(viewModel:IssueViewModel,onBack:()->Unit) {
    var title by rememberSaveable{mutableStateOf("")}
    var description by rememberSaveable{mutableStateOf("")}
    var location by rememberSaveable{mutableStateOf("")}
    var isSubmitting by rememberSaveable{mutableStateOf(false)}
    var validationMessage by rememberSaveable{mutableStateOf<String?>(null)}
    val context=LocalContext.current
    CampusPage {
        TextButton(onClick=onBack){Text("←  Back")}
        Eyebrow("New report")
        Spacer(Modifier.height(8.dp))
        PageHeading("Help us understand\nthe issue.","A few clear details help the right campus team respond.")
        Spacer(Modifier.height(18.dp))
        HorizontalDivider(color=MaterialTheme.colorScheme.outline)
        Spacer(Modifier.height(18.dp))
        Eyebrow("01  /  The issue")
        Spacer(Modifier.height(11.dp))
        Column(verticalArrangement=Arrangement.spacedBy(15.dp)) {
            CampusTextField(title,{title=it;validationMessage=null},"Short title",Modifier.fillMaxWidth(),"For example, a broken classroom light",enabled=!isSubmitting)
            CampusTextField(description,{description=it;validationMessage=null},"What happened?",Modifier.fillMaxWidth(),"Describe what you noticed",singleLine=false,minLines=4,maxLines=6,enabled=!isSubmitting)
        }
        Spacer(Modifier.height(24.dp))
        Eyebrow("02  /  Where to find it")
        Spacer(Modifier.height(11.dp))
        CampusTextField(location,{location=it;validationMessage=null},"Campus location",Modifier.fillMaxWidth(),"Building, floor, or room",enabled=!isSubmitting)
        Spacer(Modifier.height(8.dp))
        Text("Be as specific as you can so staff can locate the issue.",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
        if(validationMessage!=null) {
            Spacer(Modifier.height(10.dp))
            Text(validationMessage.orEmpty(),color=MaterialTheme.colorScheme.error,style=MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(22.dp))
        HorizontalDivider(color=MaterialTheme.colorScheme.outline)
        Spacer(Modifier.height(16.dp))
        Button(onClick={
            validationMessage=when {
                title.isBlank()->"Add a short title for this report."
                description.isBlank()->"Describe the issue before submitting."
                location.isBlank()->"Add a location so it can be found."
                else->null
            }
            if(validationMessage==null) {
                isSubmitting=true
                viewModel.addIssue(title.trim(),description.trim(),location.trim(),
                    onSuccess={isSubmitting=false;title="";description="";location="";Toast.makeText(context,"Report submitted",Toast.LENGTH_SHORT).show();onBack()},
                    onFailure={error->isSubmitting=false;validationMessage=error.localizedMessage ?: "The report could not be submitted. Try again."})
            }
        },modifier=Modifier.fillMaxWidth().height(52.dp),enabled=!isSubmitting,shape=androidx.compose.foundation.shape.RoundedCornerShape(10.dp)) {
            if(isSubmitting) CircularProgressIndicator(Modifier.height(20.dp),strokeWidth=2.dp) else Text("Submit report")
        }
    }
}
