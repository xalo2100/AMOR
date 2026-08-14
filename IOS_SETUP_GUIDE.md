# 🍎 AmorChat AI - Guía de Compilación para iOS (iPhone / iPad)

Esta guía detalla cómo compilar y ejecutar **AmorChat AI** en dispositivos **iOS** utilizando **Compose Multiplatform** y **SwiftUI**.

---

## 📱 Estructura del Proyecto iOS

El proyecto cuenta con la arquitectura lista para iOS dentro del directorio `iosApp/`:

- `iosApp/iosApp/iOSApp.swift`: Punto de entrada principal en Swift con SwiftUI (`@main`).
- `iosApp/iosApp/ContentView.swift`: Vista contenedora de SwiftUI que enlaza el controlador de Compose de Kotlin (`ComposeUIViewController`).
- `iosApp/iosApp/Info.plist`: Configuración de permisos de iOS (cámara, galería, red, tema oscuro).
- `iosApp/Podfile`: Archivo de dependencias CocoaPods para vincular el framework compartido.
- `iosApp/ExportOptions.plist`: Configuración para exportar el paquete de instalación `.ipa` para TestFlight / App Store.

---

## 🛠️ Requisitos Previos

1. **Computadora con macOS** (MacBook, Mac Mini, iMac, Mac Studio).
2. **Xcode 15+** (descargable gratis desde la Mac App Store).
3. **Android Studio** o **JetBrains Fleet** con el plugin de *Kotlin Multiplatform Mobile (KMM)*.
4. **CocoaPods** (`sudo gem install cocoapods`) o integración directa de Frameworks en Xcode.

---

## 🚀 Pasos para Compilar y Ejecutar en iOS

### Paso 1: Descargar el Código
- En la interfaz de Google AI Studio, haz clic en el menú superior y selecciona **Export to ZIP** o haz push a tu repositorio de **GitHub**.
- Extrae el archivo ZIP en tu computadora Mac.

### Paso 2: Abrir en Xcode
1. Abre la terminal en la carpeta `iosApp`:
   ```bash
   cd iosApp
   pod install # (Opcional si usas CocoaPods)
   ```
2. Abre el proyecto en Xcode:
   ```bash
   open iosApp/iosApp.xcodeproj
   ```
   *(O abre `iosApp.xcworkspace` si utilizas CocoaPods)*.

### Paso 3: Configurar tu Cuenta de Desarrollador de Apple
1. En Xcode, selecciona el proyecto **iosApp** en el panel izquierdo.
2. Ve a la pestaña **Signing & Capabilities**.
3. En la sección **Team**, selecciona tu **Apple ID / Team de Desarrollador**.
4. Xcode generará automáticamente el perfil de aprovisionamiento (*Provisioning Profile*).

### Paso 4: Seleccionar Dispositivo y Ejecutar
1. En la barra superior de Xcode, selecciona tu simulador deseado (ej. **iPhone 15 Pro**, **iPhone 16**, o tu iPhone físico conectado por USB/Wi-Fi).
2. Presiona el botón de **Play (▶️ / Cmd + R)**.
3. Xcode compilará la aplicación y la desplegará en tu simulador o iPhone.

---

## 📦 Generar archivo IPA para TestFlight y App Store

Para distribuir la app a través de **Apple TestFlight** o publicarla en la **App Store**:

1. En Xcode, selecciona el target de compilación como **Any iOS Device (arm64)**.
2. En el menú superior, ve a **Product > Archive**.
3. Una vez finalizado el archivado, se abrirá el **Organizer de Xcode**.
4. Haz clic en **Distribute App** y selecciona **App Store Connect (TestFlight)** o **Direct Distribution**.
5. ¡Listo! La app estará disponible para que tus usuarios de iPhone la instalen.

---

## 🔑 Configuración de Gemini API Key en iOS
La clave de API de Gemini se puede configurar directamente dentro del **Super Admin Dashboard** de la app (iniciando sesión con `xalo2100@gmail.com` en la pestaña de *APIs de IA*) o definiendo la variable de entorno `GEMINI_API_KEY`.
