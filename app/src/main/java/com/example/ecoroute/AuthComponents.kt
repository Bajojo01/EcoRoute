package com.example.ecoroute

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ecoroute.ui.theme.AuthBackground
import com.example.ecoroute.ui.theme.AuthGreen
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign

// Text field na may maliit na label
@Composable
fun AuthTextField(
    label: String,                       // text sa taas ng box
    value: String,                       // yung tinytype
    onValueChange: (String) -> Unit,     //
    isPassword: Boolean = false,         // true = tuldok yung makikita
    keyboardType: KeyboardType = KeyboardType.Text,
    readOnly: Boolean = false            // true = shown but can't be editedoardType.Text
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = label, color = AuthGreen, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(4.dp))

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            readOnly = readOnly,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),   // roundness nung box
            visualTransformation = if (isPassword) PasswordVisualTransformation()
            else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(
                keyboardType = if (isPassword) KeyboardType.Password else keyboardType
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,// typed text is black
                unfocusedTextColor = Color.Black,
                focusedBorderColor = AuthGreen,
                unfocusedBorderColor = AuthGreen,
                cursorColor = AuthGreen
            )
        )
    }
}

// Green na button
@Composable
fun GreenButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(containerColor = AuthGreen)
    ) {
        Text(text = text, color = Color.White, fontWeight = FontWeight.Bold)
    }
}

// error popup. icon and color can be changed (used for "wrong password")
@Composable
fun AuthErrorDialog(
    title: String,
    icon: ImageVector = Icons.Filled.PriorityHigh,
    accentColor: Color = AuthGreen,
    onTryAgain: () -> Unit
) {
    Dialog(onDismissRequest = onTryAgain) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AuthBackground, RoundedCornerShape(16.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // colored circle with the icon
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(accentColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }

            Text(
                text = title,
                color = accentColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            GreenButton(text = "Try again", onClick = onTryAgain)
        }
    }
}