package com.rmztech.tripmate.ui
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.Alignment

@Composable fun Page(title:String, back:(()->Unit)?=null, content:@Composable ColumnScope.()->Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement=Arrangement.spacedBy(16.dp)) {
        if(back!=null) TextButton(onClick=back){Text("‹ Back")}
        Text(title, style=MaterialTheme.typography.headlineLarge, fontWeight=FontWeight.Bold)
        content()
        Spacer(Modifier.height(12.dp))
    }
}
@Composable fun Field(value:String, onChange:(String)->Unit, label:String) {
    OutlinedTextField(value,onChange,Modifier.fillMaxWidth(),label={Text(label)},singleLine=true)
}
@Composable fun Panel(content:@Composable ColumnScope.()->Unit) {
    Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surfaceVariant.copy(alpha=.55f))) {
        Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(9.dp),content=content)
    }
}
@Composable fun Primary(label:String, onClick:()->Unit) { Button(onClick,Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(label)} }
@Composable fun Choice(label:String, values:List<String>, selected:String, onSelect:(String)->Unit) {
    Text(label,style=MaterialTheme.typography.labelLarge)
    androidx.compose.foundation.lazy.LazyRow(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
        items(values.size) { i -> FilterChip(selected==values[i], {onSelect(values[i])}, label={Text(values[i])}) }
    }
}
