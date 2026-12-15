# ADR-000 — Stack e architettura

## Contesto
App Android per analisi informativa di immagini della pelle (non diagnostica).
Requisiti: analisi on-device (privacy GDPR su dati sanitari), consegna su repo GitHub
esistente dell'utente, coerenza con il progetto Android Kotlin già in uso (App-riposo).

## Decisioni

- **Stack**: Kotlin nativo, AGP 8.5.2, Kotlin 1.9.24, compileSdk/targetSdk 34, minSdk 24,
  Java 17 — allineato ad App-riposo.
- **UI**: Jetpack Compose + Material 3 + Navigation Compose (standard produzione per nuove app).
- **Architettura**: Clean Architecture a layer `presentation / domain / data / core`,
  con DI via Hilt. Le dipendenze puntano solo verso l'interno; `domain` non dipende da data/presentation.
- **Inferenza**: TensorFlow Lite on-device (nessun dato sanitario esce dal dispositivo).
- **Fotocamera**: CameraX (core, camera2, lifecycle, view).
- **Persistenza sensibile**: EncryptedSharedPreferences (androidx.security) ora; SQLCipher nelle
  iterazioni con cronologia.
- **CI**: GitHub Actions — build + testDebugUnitTest + lintDebug su push e PR.

## Alternative scartate
- React Native + Expo: modello TFLite on-device più laborioso, nessun riuso di codice con App-riposo.
- Analisi cloud: scartata per privacy (dati sanitari) e GDPR.

## Stato
Accettato — Iteration 0.
