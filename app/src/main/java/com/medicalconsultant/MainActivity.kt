package com.medicalconsultant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.medicalconsultant.ui.MedicalConsultantApp
import com.medicalconsultant.ui.theme.MedicalConsultantAITheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MedicalConsultantAITheme {
                MedicalConsultantApp()
            }
        }
    }
}
