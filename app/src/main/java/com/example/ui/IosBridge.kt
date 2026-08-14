package com.example.ui

/**
 * AmorChat AI - Puente de Integración para iOS (Compose Multiplatform / KMP)
 *
 * En un entorno Kotlin Multiplatform (KMP), este archivo se ubica en:
 * `shared/src/iosMain/kotlin/com/example/ui/MainViewController.kt`
 *
 * Al compilar para iOS mediante Kotlin/Native, Compose Multiplatform genera
 * un `UIViewController` de UIKit nativo que SwiftUI consume directamente en:
 * `iosApp/iosApp/ContentView.swift` -> `MainViewControllerKt.MainViewController()`
 */
object IosBridgeConfig {
    const val APP_NAME = "AmorChat AI"
    const val BUNDLE_ID = "com.aistudio.amorchatai.ios"
    const val VERSION = "1.0.0"

    /**
     * Instrucciones de inicialización para iOS al cargar la vista de Compose
     */
    fun getInitializationNotes(): String {
        return "AmorChat AI inicializado para iOS. Las interfaces de Compose, " +
               "el motor de IA de Gemini y la gestión de créditos se ejecutan compartidos."
    }
}
