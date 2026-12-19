package com.rmztech.tripmate.ui
import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import com.rmztech.tripmate.domain.Trip
import com.rmztech.tripmate.presentation.TripStore
@Composable fun ExpensesScreen(t:Trip,store:TripStore,back:()->Unit) {
    var id by remember{mutableStateOf("")};var title by remember{mutableStateOf("")};var amount by remember{mutableStateOf("")};var category by remember{mutableStateOf("Transport")}
    Page("Expenses",back) {
        Panel {
            Text("Spent",style=MaterialTheme.typography.labelLarge);Text(store.format(t.spentCents,t.currency),style=MaterialTheme.typography.headlineLarge)
            Text("Remaining: "+store.format(t.remainingCents,t.currency))
            store.categories().forEach{c -> val sum=t.expenses.filter{it.category==c}.sumOf{it.cents};if(sum>0)Text("$c  ·  "+store.format(sum,t.currency))}
        }
        Panel {
            Text(if(id.isEmpty())"Add expense" else "Edit expense")
            Field(title,{title=it},"Expense");Field(amount,{amount=it},"Amount (${t.currency})")
            Choice("Category",store.categories(),category){category=it}
            Primary("Save expense"){if(store.saveExpense(t.id,id,title,category,amount)){id="";title="";amount=""}}
        }
        t.expenses.forEach{ x -> Panel{
            Text(x.title,style=MaterialTheme.typography.titleLarge);Text(x.category+"  •  "+store.format(x.cents,t.currency))
            Row {TextButton({id=x.id;title=x.title;amount=store.amount(x.cents);category=x.category}){Text("Edit")}
                TextButton({store.removeExpense(t.id,x.id);if(id==x.id){id="";title="";amount=""}}){Text("Remove")}}
        } }
    }
}
