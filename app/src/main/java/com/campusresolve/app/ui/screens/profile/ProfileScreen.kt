package com.campusresolve.app.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.campusresolve.app.ui.components.CampusPage
import com.campusresolve.app.ui.components.Eyebrow
import com.campusresolve.app.ui.components.PageHeading
import com.campusresolve.app.ui.theme.CampusNavy
import com.campusresolve.app.ui.theme.CampusTeal

@Composable
fun ProfileScreen(email:String?,role:String?,reportCount:Int=0,onLogout:()->Unit) {
    val displayName=email?.substringBefore("@")?.replace('.',' ')?.replace('_',' ') ?: "Campus member"
    val initials=displayName.split(' ').filter{it.isNotBlank()}.take(2).mapNotNull{it.firstOrNull()?.uppercaseChar()}.joinToString("")
    val roleLabel=if(role=="admin")"Administrator" else "Student"
    CampusPage {
        Eyebrow("Account")
        Spacer(Modifier.height(8.dp))
        PageHeading("Your profile")
        Spacer(Modifier.height(20.dp))
        Surface(color=CampusNavy,shape=RoundedCornerShape(16.dp)) {
            Column(Modifier.fillMaxWidth().padding(20.dp)) {
                Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(14.dp)) {
                    Surface(Modifier.size(58.dp),color=CampusTeal,shape=CircleShape) {
                        androidx.compose.foundation.layout.Box(contentAlignment=Alignment.Center) {
                            Text(initials.ifBlank{"CR"},color=Color.White,style=MaterialTheme.typography.titleLarge)
                        }
                    }
                    Column(Modifier.weight(1f)) {
                        Text(displayName,style=MaterialTheme.typography.titleLarge,color=Color.White)
                        Text(email ?: "No email available",style=MaterialTheme.typography.bodySmall,color=Color.White.copy(alpha=.78f))
                    }
                }
                Spacer(Modifier.height(18.dp))
                HorizontalDivider(color=Color.White.copy(alpha=.18f))
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                    Column {
                        Eyebrow(roleLabel,Color(0xFFA9D0CA))
                        Spacer(Modifier.height(3.dp))
                        Text(if(role=="admin")"Campus operations access" else "Campus community account",style=MaterialTheme.typography.bodySmall,color=Color.White.copy(alpha=.78f))
                    }
                    Column(horizontalAlignment=Alignment.End) {
                        Text(reportCount.toString(),style=MaterialTheme.typography.titleLarge,color=Color.White)
                        Text(if(role=="admin")"reports" else "submitted",style=MaterialTheme.typography.labelSmall,color=Color.White.copy(alpha=.72f))
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        Text("Account details",style=MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))
        Surface(color=MaterialTheme.colorScheme.surface,shape=RoundedCornerShape(12.dp),border=androidx.compose.foundation.BorderStroke(1.dp,MaterialTheme.colorScheme.outline)) {
            Column(Modifier.fillMaxWidth().padding(horizontal=16.dp,vertical=4.dp)) {
                DetailLine("Email",email ?: "Not available")
                HorizontalDivider(color=MaterialTheme.colorScheme.outline)
                DetailLine("Account type",roleLabel)
                HorizontalDivider(color=MaterialTheme.colorScheme.outline)
                DetailLine("Reports",reportCount.toString())
            }
        }
        Spacer(Modifier.height(22.dp))
        Surface(color=MaterialTheme.colorScheme.surfaceVariant.copy(alpha=.65f),shape=RoundedCornerShape(12.dp)) {
            Row(Modifier.fillMaxWidth().padding(16.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                Text("?",style=MaterialTheme.typography.titleLarge,color=CampusTeal)
                Column {
                    Text("Need a hand?",style=MaterialTheme.typography.titleMedium)
                    Text("Contact your campus support team for account or report assistance.",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Spacer(Modifier.height(22.dp))
        OutlinedButton(onClick=onLogout,modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(10.dp)) { Text("Log out") }
    }
}

@Composable
private fun DetailLine(label:String,value:String) {
    Row(Modifier.fillMaxWidth().padding(vertical=13.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
        Text(label,style=MaterialTheme.typography.bodyMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value,style=MaterialTheme.typography.labelLarge,color=CampusNavy)
    }
}
