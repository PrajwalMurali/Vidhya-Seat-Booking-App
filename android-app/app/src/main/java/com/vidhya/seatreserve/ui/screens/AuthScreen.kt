package com.vidhya.seatreserve.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vidhya.seatreserve.R
import com.vidhya.seatreserve.domain.model.UserRole
import com.vidhya.seatreserve.ui.theme.BmsCharcoal
import com.vidhya.seatreserve.ui.theme.BmsCrimson
import com.vidhya.seatreserve.ui.theme.TextMuted
import com.vidhya.seatreserve.ui.theme.TextPrimary

@Composable
fun AuthScreen(
    onSubmit: (name: String, phoneOrEmail: String, role: UserRole, isRegister: Boolean) -> Unit
) {
    var selectedRole by remember { mutableStateOf(UserRole.STUDENT) }
    var isRegister by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var phoneOrEmail by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BmsCharcoal)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.savidhya_logo),
            contentDescription = "SAVIDHYA Logo",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(84.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White)
        )

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "SAVIDHYA",
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = "Chandra Layout Study Hub • BookMyShow for Study Seats",
            color = Color(0xFFCBD5E1),
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(22.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Select Your Role",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RoleCard(
                        title = "Student",
                        subtitle = "Find & Book Seats",
                        selected = selectedRole == UserRole.STUDENT,
                        onClick = { selectedRole = UserRole.STUDENT },
                        modifier = Modifier.weight(1f)
                    )
                    RoleCard(
                        title = "Librarian",
                        subtitle = "Manage Study Hall",
                        selected = selectedRole == UserRole.LIBRARIAN,
                        onClick = { selectedRole = UserRole.LIBRARIAN },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                TabRow(selectedTabIndex = if (isRegister) 1 else 0) {
                    Tab(
                        selected = !isRegister,
                        onClick = { isRegister = false },
                        text = { Text("Login") }
                    )
                    Tab(
                        selected = isRegister,
                        onClick = { isRegister = true },
                        text = { Text("Register") }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (isRegister) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(if (selectedRole == UserRole.LIBRARIAN) "Owner / Library Name" else "Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                OutlinedTextField(
                    value = phoneOrEmail,
                    onValueChange = { phoneOrEmail = it },
                    label = {
                        Text(
                            if (selectedRole == UserRole.LIBRARIAN && !isRegister)
                                "Mobile or Registration ID (SVD-CL-XXXX)"
                            else
                                "Mobile Number or Email"
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        onSubmit(
                            name.ifBlank { if (selectedRole == UserRole.LIBRARIAN) "Chandra Layout Librarian" else "Student" },
                            phoneOrEmail.ifBlank { "9876543210" },
                            selectedRole,
                            isRegister
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BmsCrimson)
                ) {
                    Text(
                        text = "${if (isRegister) "Create Account" else "Continue"} as ${if (selectedRole == UserRole.LIBRARIAN) "Librarian" else "Student"}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun RoleCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = if (selected) Color(0xFFFFF1F2) else Color(0xFFF8FAFC),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) BmsCrimson else Color(0xFFE2E8F0)
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = if (selected) BmsCrimson else TextPrimary
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = TextMuted
            )
        }
    }
}
