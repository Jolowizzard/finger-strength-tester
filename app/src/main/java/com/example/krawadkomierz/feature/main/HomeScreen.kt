package com.example.krawadkomierz.feature.main

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun HomeScreen(
    onTestClick: (Screen) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(
        factory = HomeViewModel.provideFactory(LocalContext.current)
    )
){

    val showInfoDialog = viewModel.shouldShowInfoDialog.collectAsStateWithLifecycle()

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Krawądkomierz", fontSize = 34.sp, fontWeight = FontWeight.Bold)
        Text("Wybierz test")
        TestCard("RFD", "Jak szybko narasta siła po sygnale") { onTestClick(Screen.RFD) }
        TestCard("Max Force", "Maksymalna siła palców") { onTestClick(Screen.MAX_FORCE) }
        TestCard("Repeaters", "Powtórzenia na wybranym % Twojej siły max") { onTestClick(Screen.REPEATERS) }
        if (showInfoDialog.value) {
            AlertDialog(
                onDismissRequest = { },
                title = { Text("Witaj w aplikacji!") },
                text = {  Text("Aplikacja działa z siłomierzem WH-C06 \n" +
                        "Siłomierz paruje się automatycznie i nie wymaga specjalnego parowania w ustawieniach Bluetooth. Wystarczy włączyć Bluetooth w telefonie, uruchomić siłomierz," +
                        "a aplikacja sama zacznie odbierać pomiary\n" +
                        "Po wejściu w wybrany test albo trening, pod tytułem pojawi się napis \"Siłomierz: WH-C06\", co oznacza, że wszystko działa. Jeśli widzisz \"Brak siłomierza\"," +
                        "sprawdź, czy siłomierz i Bluetooht są włączone. W razie problemów, warto uruchomić siłomierz i Bluetooth w telefonie ponownie.")},
                confirmButton = {
                    TextButton(onClick = { viewModel.dismissInfoDialogForSession()}) {
                        Text("Rozumiem")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.deactivateInfoDialogForever() }) {
                        Text("Rozumiem, nie pokazuj ponownie")
                    }
                }
            )
        }
    }
}

@Composable
fun TestCard(title: String, description: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(description)
        }
    }
}