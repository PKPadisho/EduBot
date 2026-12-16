package com.edubot.app

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    onLogout: () -> Unit,
    onHome: () -> Unit
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()

    var settings by remember { mutableStateOf(false) }
    var dlg by remember { mutableStateOf("") }
    var f by remember { mutableStateOf(Api.meta.optString("first_name")) }
    var l by remember { mutableStateOf(Api.meta.optString("last_name")) }
    var y by remember { mutableStateOf(Api.meta.optString("year")) }

    fun toast(m: String) =
        Toast.makeText(ctx, m, Toast.LENGTH_LONG).show()

    Page(bg = Deep, scroll = true) {
        if (!settings) {
            // Header: Profile title and close icon
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Profile",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Image(
                    painter = painterResource(R.drawable.cross),
                    contentDescription = "Close profile",
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable {
                            onHome()
                        }
                )
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF4B98DE))
                            .border(
                                2.dp,
                                Color.White.copy(alpha = 0.65f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = f.trim().firstOrNull()
                                ?.uppercaseChar()?.toString() ?: "?",
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.width(16.dp))

                    Column {
                        Text(
                            text = "$f $l".trim().ifBlank { "Student" },
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Year: $y",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 18.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            GlassButton("Settings") {
                settings = true
            }

            Spacer(Modifier.height(20.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Title("Support And Information")

                    val supportItems = listOf(
                        "Feedback",
                        "Rate Application",
                        "About Us",
                        "Privacy Policy"
                    )

                    supportItems.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { item ->
                                Box(Modifier.weight(1f)) {
                                    GlassButton(
                                        text = item,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        toast("$item: coming soon")
                                    }
                                }
                            }

                            if (rowItems.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        } else {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Settings",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Image(
                    painter = painterResource(R.drawable.back),
                    contentDescription = "Back to Profile",
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable {
                            settings = false
                        }
                        .padding(8.dp)
                )
            }

            GlassButton("Reset password", Modifier.padding(vertical = 6.dp)) {
                scope.launch {
                    runCatching {
                        Api.resetPassword(Api.user!!.optString("email"))
                    }.onSuccess {
                        toast("Reset link sent to your email")
                    }.onFailure {
                        toast(it.message ?: "Error")
                    }
                }
            }

            GlassButton("Update Information", Modifier.padding(vertical = 6.dp)) {
                dlg = "update"
            }

            GlassButton("Account deletion", Modifier.padding(vertical = 6.dp)) {
                dlg = "delete"
            }
        }

        Spacer(Modifier.weight(1f))

        GlassButton(
            text = "Sign Out",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
        ) {
            Api.signOut()
            onLogout()
        }
    }

    if (dlg == "update") {
        AlertDialog(
            onDismissRequest = { dlg = "" },
            title = { Text("Update information") },
            text = {
                Column {
                    OutlinedTextField(
                        value = f,
                        onValueChange = { f = it },
                        label = { Text("First name") }
                    )
                    OutlinedTextField(
                        value = l,
                        onValueChange = { l = it },
                        label = { Text("Last name") }
                    )
                    OutlinedTextField(
                        value = y,
                        onValueChange = {
                            y = it.filter(Char::isDigit).take(1)
                        },
                        label = { Text("Year of study") }
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (f.isBlank() || l.isBlank() || y.isBlank()) {
                            toast("All fields are required")
                        } else {
                            scope.launch {
                                runCatching {
                                    Api.updateInfo(f.trim(), l.trim(), y)
                                }.onSuccess {
                                    toast("Updated")
                                    dlg = ""
                                }.onFailure {
                                    toast(it.message ?: "Error")
                                }
                            }
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { dlg = "" }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (dlg == "delete") {
        AlertDialog(
            onDismissRequest = { dlg = "" },
            title = { Text("Delete account?") },
            text = {
                Text("This permanently deletes your account and all your data.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            runCatching {
                                Api.deleteAccount()
                            }.onSuccess {
                                onLogout()
                            }.onFailure {
                                toast(it.message ?: "Error")
                            }
                        }
                    }
                ) {
                    Text("Delete", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { dlg = "" }) {
                    Text("Cancel")
                }
            }
        )
    }
}
