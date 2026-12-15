# DermaScan

App Android (Kotlin nativo) per l'analisi **informativa** di immagini della pelle
(lesioni, nei, unghie, irritazioni) tramite modello ML **on-device** (TensorFlow Lite).

> **Disclaimer medico**: DermaScan **non fornisce diagnosi mediche**. Gli esiti sono
> puramente informativi e non sostituiscono il parere di un medico o dermatologo.
> In caso di signaux di allarme (criteri ABCDE, sanguinamento, dolore, evoluzione rapida)
> l'app segnala un livello di urgenza e invita a consultare uno specialista.

## Stack

- Kotlin + Jetpack Compose (Material 3) + Navigation Compose
- Hilt (DI) + Clean Architecture (presentation / domain / data / core)
- CameraX per l'acquisizione, TensorFlow Lite per l'inferenza on-device
- Dati locali criptati (EncryptedSharedPreferences / SQLCipher in iterazioni successive)

Vedi `docs/adr/ADR-000-stack.md` per le decisioni architetturali.
