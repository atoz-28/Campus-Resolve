package com.campusresolve.app.ui.screens.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.campusresolve.app.ui.components.Eyebrow
import com.campusresolve.app.ui.theme.CampusBorder
import com.campusresolve.app.ui.theme.CampusNavy
import com.campusresolve.app.ui.theme.CampusTeal
import com.campusresolve.app.viewModel.AuthViewModel

private enum class AccountType(val label:String,val detail:String) {
    Student("Student","Report a concern and follow its progress."),
    Admin("Administrator","Review submissions and manage the campus queue.")
}

@Composable
fun LoginScreen(viewModel:AuthViewModel,onLoginSuccess:()->Unit,onRegisterClick:()->Unit) {
    var email by rememberSaveable{mutableStateOf("")}
    var password by rememberSaveable{mutableStateOf("")}
    var passwordVisible by rememberSaveable{mutableStateOf(false)}
    var selectedType by rememberSaveable{mutableStateOf(AccountType.Student)}
    var isSubmitting by rememberSaveable{mutableStateOf(false)}
    var resetMessage by rememberSaveable{mutableStateOf<String?>(null)}
    val errorMessage by viewModel.errorMessage.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    LaunchedEffect(currentUser) { if(currentUser!=null) onLoginSuccess() }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).imePadding(),contentAlignment=Alignment.TopCenter) {
        Column(Modifier.fillMaxWidth().widthIn(max=500.dp).verticalScroll(rememberScrollState()).padding(horizontal=24.dp,vertical=28.dp)) {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)).background(CampusNavy),contentAlignment=Alignment.Center) {
                    Text("CR",color=Color.White,style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.Bold)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("CampusResolve",style=MaterialTheme.typography.titleLarge)
                    Eyebrow("Campus services",CampusTeal)
                }
            }
            Spacer(Modifier.height(38.dp))
            Eyebrow("Welcome back")
            Spacer(Modifier.height(7.dp))
            Text("Make campus\nbetter, together.",style=MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(8.dp))
            Text("Sign in to report an issue or manage campus updates.",style=MaterialTheme.typography.bodyLarge,color=MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(26.dp))
            Text("I’m signing in as",style=MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(9.dp))
            Surface(color=MaterialTheme.colorScheme.surface,shape=RoundedCornerShape(12.dp),border=BorderStroke(1.dp,CampusBorder)) {
                Row(Modifier.fillMaxWidth().padding(4.dp),horizontalArrangement=Arrangement.spacedBy(4.dp)) {
                    AccountChoice(AccountType.Student,selectedType==AccountType.Student,Modifier.weight(1f)){selectedType=AccountType.Student}
                    AccountChoice(AccountType.Admin,selectedType==AccountType.Admin,Modifier.weight(1f)){selectedType=AccountType.Admin}
                }
            }
            Spacer(Modifier.height(7.dp))
            Text(selectedType.detail,style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(21.dp))
            Text("Email",style=MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(email,{email=it;resetMessage=null},Modifier.fillMaxWidth(),placeholder={Text("Enter your email")},singleLine=true,enabled=!isSubmitting,shape=RoundedCornerShape(10.dp))
            Spacer(Modifier.height(13.dp))
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                Text("Password",style=MaterialTheme.typography.labelLarge)
                TextButton(onClick={viewModel.sendPasswordReset(email){resetMessage=it}},enabled=!isSubmitting) { Text("Forgot password?") }
            }
            OutlinedTextField(password,{password=it;resetMessage=null},Modifier.fillMaxWidth(),placeholder={Text("Enter your password")},singleLine=true,enabled=!isSubmitting,shape=RoundedCornerShape(10.dp),
                visualTransformation=if(passwordVisible)VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon={TextButton(onClick={passwordVisible=!passwordVisible}){Text(if(passwordVisible)"Hide" else "Show")}})
            val feedback=errorMessage?:resetMessage
            if(feedback!=null) {
                Spacer(Modifier.height(9.dp))
                Text(feedback,color=if(errorMessage!=null)MaterialTheme.colorScheme.error else CampusTeal,style=MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(19.dp))
            Button(onClick={isSubmitting=true;viewModel.login(email,password,selectedType.name.lowercase())},
                Modifier.fillMaxWidth().defaultMinSize(minHeight=54.dp),enabled=!isSubmitting&&email.isNotBlank()&&password.isNotBlank(),
                shape=RoundedCornerShape(10.dp),colors=ButtonDefaults.buttonColors(containerColor=CampusNavy)) {
                if(isSubmitting) CircularProgressIndicator(Modifier.size(20.dp),color=Color.White,strokeWidth=2.dp)
                else Text("Continue as ${selectedType.label}")
            }
            LaunchedEffect(errorMessage,currentUser) { if(errorMessage!=null||currentUser!=null)isSubmitting=false }
            if(selectedType==AccountType.Student) {
                Spacer(Modifier.height(12.dp))
                TextButton(onClick=onRegisterClick,Modifier.fillMaxWidth()){Text("New to CampusResolve?  Create student account")}
            } else {
                Spacer(Modifier.height(13.dp))
                Text("Administrator accounts are provisioned by your campus.",Modifier.fillMaxWidth(),style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun AccountChoice(type:AccountType,selected:Boolean,modifier:Modifier=Modifier,onClick:()->Unit) {
    val background=if(selected)CampusNavy else Color.Transparent
    val foreground=if(selected)Color.White else MaterialTheme.colorScheme.onSurface
    Surface(modifier=modifier.clip(RoundedCornerShape(9.dp)).clickable(onClick=onClick),color=background,shape=RoundedCornerShape(9.dp)) {
        Text(type.label,Modifier.fillMaxWidth().padding(vertical=12.dp),style=MaterialTheme.typography.labelLarge,color=foreground,fontWeight=if(selected)FontWeight.Bold else FontWeight.Medium,textAlign=androidx.compose.ui.text.style.TextAlign.Center)
    }
}
