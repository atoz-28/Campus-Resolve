package com.campusresolve.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.campusresolve.app.ui.theme.CampusBorder
import com.campusresolve.app.ui.theme.CampusMuted
import com.campusresolve.app.ui.theme.CampusNavy
import com.campusresolve.app.ui.theme.CampusSpacing
import com.campusresolve.app.ui.theme.CampusSuccess
import com.campusresolve.app.ui.theme.CampusTeal
import com.campusresolve.app.ui.theme.CampusWarning

@Composable
fun CampusPage(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Box(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.fillMaxWidth().widthIn(max=760.dp).verticalScroll(androidx.compose.foundation.rememberScrollState()).padding(horizontal=CampusSpacing.PageHorizontal, vertical=CampusSpacing.PageVertical), content=content)
    }
}

@Composable
fun PageHeading(title: String, subtitle: String? = null) {
    Text(title, style=MaterialTheme.typography.headlineSmall, fontWeight=FontWeight.SemiBold)
    if (subtitle != null) {
        Spacer(Modifier.height(CampusSpacing.XSmall))
        Text(subtitle, style=MaterialTheme.typography.bodyMedium, color=MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun Eyebrow(text:String, color:Color=CampusTeal) {
    Text(text.uppercase(), style=MaterialTheme.typography.labelSmall, color=color, fontWeight=FontWeight.Bold, letterSpacing=MaterialTheme.typography.labelSmall.letterSpacing*1.15f)
}

@Composable
fun SectionHeader(title:String, action:String?=null, onAction:(()->Unit)?=null) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween, verticalAlignment=Alignment.CenterVertically) {
        Row(verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            Box(Modifier.width(3.dp).height(20.dp).background(CampusTeal, RoundedCornerShape(2.dp)))
            Text(title, style=MaterialTheme.typography.titleLarge)
        }
        if(action!=null && onAction!=null) Text(action, Modifier.clickable(onClick=onAction).padding(vertical=8.dp,horizontal=4.dp), style=MaterialTheme.typography.labelLarge, color=CampusTeal)
    }
}

@Composable
fun CampusPrimaryButton(text:String, onClick:()->Unit, modifier:Modifier=Modifier, enabled:Boolean=true, containerColor:Color=CampusTeal) {
    Button(onClick=onClick, modifier=modifier.heightIn(min=52.dp), enabled=enabled, shape=RoundedCornerShape(10.dp), colors=ButtonDefaults.buttonColors(containerColor=containerColor,contentColor=Color.White)) { Text(text,style=MaterialTheme.typography.labelLarge) }
}

@Composable
fun CampusTextField(value:String,onValueChange:(String)->Unit,label:String,modifier:Modifier=Modifier,placeholder:String?=null,singleLine:Boolean=true,minLines:Int=1,maxLines:Int=if(singleLine)1 else 6,enabled:Boolean=true) {
    OutlinedTextField(value=value,onValueChange=onValueChange,modifier=modifier,label={Text(label)},placeholder=if(placeholder==null)null else { { Text(placeholder) } },singleLine=singleLine,minLines=minLines,maxLines=maxLines,shape=RoundedCornerShape(10.dp),enabled=enabled)
}

@Composable
fun StatusBadge(status:String,inverse:Boolean=false) {
    val color=when { status.contains("resolv",true)->CampusSuccess; status.contains("progress",true)->CampusTeal; else->CampusWarning }
    Surface(color=if(inverse) Color.White.copy(alpha=.14f) else color.copy(alpha=.12f),shape=RoundedCornerShape(6.dp)) {
        Text(status,Modifier.padding(horizontal=10.dp,vertical=5.dp),color=if(inverse) Color.White else color,style=MaterialTheme.typography.labelMedium,fontWeight=FontWeight.SemiBold)
    }
}

@Composable
fun ReportCard(title:String,location:String,status:String,date:String?=null,description:String?=null,onClick:()->Unit) {
    val statusColor=when { status.contains("resolv",true)->CampusSuccess; status.contains("progress",true)->CampusTeal; else->CampusWarning }
    Surface(Modifier.fillMaxWidth().clickable(onClick=onClick),color=MaterialTheme.colorScheme.surface,shape=RoundedCornerShape(12.dp),border=BorderStroke(1.dp,CampusBorder)) {
        Row {
            Box(Modifier.width(4.dp).heightIn(min=110.dp).align(Alignment.CenterVertically).background(statusColor))
            Column(Modifier.weight(1f).padding(horizontal=15.dp,vertical=14.dp)) {
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                    if(date!=null) Text(date,style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
                    StatusBadge(status)
                }
                Spacer(Modifier.height(8.dp))
                Text(title,style=MaterialTheme.typography.titleMedium,maxLines=2)
                if(!description.isNullOrBlank()) { Spacer(Modifier.height(4.dp)); Text(description,style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant,maxLines=2) }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                    Text(location,style=MaterialTheme.typography.labelMedium,color=CampusNavy)
                    Text("View  →",style=MaterialTheme.typography.labelMedium,color=CampusTeal)
                }
            }
        }
    }
}

@Composable
fun StatusDistribution(pending:Int,inProgress:Int,resolved:Int,title:String="Reports by status") {
    val total=pending+inProgress+resolved
    Surface(color=MaterialTheme.colorScheme.surface,shape=RoundedCornerShape(14.dp),border=BorderStroke(1.dp,CampusBorder)) {
        Column(Modifier.fillMaxWidth().padding(18.dp)) {
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                Text(title,style=MaterialTheme.typography.titleMedium)
                Text("$total total",style=MaterialTheme.typography.labelMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth().height(9.dp),horizontalArrangement=Arrangement.spacedBy(3.dp)) {
                val values=listOf(pending,inProgress,resolved)
                val colors=listOf(CampusWarning,CampusTeal,CampusSuccess)
                values.forEachIndexed { index,value ->
                    if(value>0) Box(Modifier.weight(value.toFloat()).fillMaxHeight().background(colors[index],CircleShape))
                    else Box(Modifier.weight(.15f).fillMaxHeight().background(CampusBorder,CircleShape))
                }
                if(total==0) Box(Modifier.weight(1f).fillMaxHeight().background(CampusBorder,CircleShape))
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                StatusCount("Pending",pending,CampusWarning)
                StatusCount("In progress",inProgress,CampusTeal)
                StatusCount("Resolved",resolved,CampusSuccess)
            }
        }
    }
}
@Composable
private fun StatusCount(label:String,count:Int,color:Color) {
    Column(verticalArrangement=Arrangement.spacedBy(3.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)) {
            Box(Modifier.size(7.dp).background(color,CircleShape))
            Text(label,style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(count.toString(),style=MaterialTheme.typography.titleLarge,color=CampusNavy)
    }
}
@Composable
fun ReportProgress(status:String) {
    val step=when { status.contains("resolv",true)->2; status.contains("progress",true)->1; else->0 }
    val labels=listOf("Submitted","In progress","Resolved")
    Column {
        Row(verticalAlignment=Alignment.CenterVertically) {
            labels.indices.forEach { index ->
                Box(Modifier.size(13.dp).background(if(index<=step)CampusTeal else CampusBorder,CircleShape))
                if(index<labels.lastIndex) Box(Modifier.weight(1f).height(2.dp).background(if(index<step)CampusTeal else CampusBorder))
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
            labels.forEachIndexed { index,label -> Text(label,style=MaterialTheme.typography.labelSmall,color=if(index==step)CampusNavy else CampusMuted,fontWeight=if(index==step)FontWeight.Bold else FontWeight.Normal) }
        }
    }
}
@Composable
fun NavigationGlyph(kind:String,tint:Color,modifier:Modifier=Modifier) {
    Canvas(modifier.size(22.dp)) {
        val w=size.width; val h=size.height; val stroke=Stroke(width=1.8.dp.toPx(),cap=StrokeCap.Round)
        when(kind) {
            "home" -> {
                val roof=Path().apply { moveTo(w*.12f,h*.48f);lineTo(w*.5f,h*.14f);lineTo(w*.88f,h*.48f) }
                drawPath(roof,tint,style=stroke)
                drawLine(tint,Offset(w*.25f,h*.43f),Offset(w*.25f,h*.88f),strokeWidth=1.8.dp.toPx())
                drawLine(tint,Offset(w*.75f,h*.43f),Offset(w*.75f,h*.88f),strokeWidth=1.8.dp.toPx())
                drawLine(tint,Offset(w*.25f,h*.88f),Offset(w*.75f,h*.88f),strokeWidth=1.8.dp.toPx())
                drawLine(tint,Offset(w*.47f,h*.64f),Offset(w*.47f,h*.88f),strokeWidth=1.8.dp.toPx())
            }
            "dashboard" -> {
                val s=w*.34f
                listOf(Offset(w*.13f,h*.13f),Offset(w*.54f,h*.13f),Offset(w*.13f,h*.54f),Offset(w*.54f,h*.54f)).forEach { drawRoundRect(tint,it,Size(s,s),androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()),style=stroke) }
            }
            "reports" -> {
                drawRoundRect(tint,Offset(w*.22f,h*.1f),Size(w*.56f,h*.8f),androidx.compose.ui.geometry.CornerRadius(3.dp.toPx()),style=stroke)
                listOf(.38f,.52f,.66f).forEach { y->drawLine(tint,Offset(w*.35f,h*y),Offset(w*.65f,h*y),strokeWidth=1.6.dp.toPx(),cap=StrokeCap.Round) }
            }
            "profile" -> {
                drawCircle(tint,radius=w*.17f,center=Offset(w*.5f,h*.31f),style=stroke)
                val body=Path().apply { moveTo(w*.17f,h*.88f);cubicTo(w*.17f,h*.64f,w*.83f,h*.64f,w*.83f,h*.88f) }
                drawPath(body,tint,style=stroke)
            }
        }
    }
}
@Composable
fun ReportLoadState(isLoading: Boolean, error: String?, onRetry: () -> Unit) {
    if (isLoading) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 20.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.material3.CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            Spacer(Modifier.width(10.dp))
            Text("Loading reports...", style = MaterialTheme.typography.bodyMedium)
        }
    } else if (error != null) {
        EmptyState("Reports could not be loaded", error)
        androidx.compose.material3.TextButton(onClick = onRetry) {
            Text("Try again")
        }
    }
}

@Composable
fun EmptyState(title:String,message:String,modifier:Modifier=Modifier) {
    Surface(modifier.fillMaxWidth(),color=MaterialTheme.colorScheme.surfaceVariant.copy(alpha=.48f),shape=RoundedCornerShape(12.dp)) {
        Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
            Text(title,style=MaterialTheme.typography.titleMedium)
            Text(message,style=MaterialTheme.typography.bodyMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
