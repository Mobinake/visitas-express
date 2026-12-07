# Visitas Express

![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Compose%20BOM-2026.02.01-4285F4?logo=jetpackcompose&logoColor=white)
![Material 3](https://img.shields.io/badge/Material%203-Edge--to--Edge-0061A4)
![Min SDK](https://img.shields.io/badge/Android-API%2028%2B-3DDC84?logo=android&logoColor=white)
![Tests](https://img.shields.io/badge/Unit%20Tests-19%20JVM%20passing-success)

Aplicación **Android nativa moderna (MAD)** construida con **Kotlin + Jetpack Compose + Material 3**. Funciona como una mini-agenda y ficha rápida de visitas enfocada en los fundamentos propios del sistema operativo Android: flujo unidireccional de estado (**UDF**), navegación **type-safe**, supervivencia a cambios de configuración y ***Process Death***, persistencia ligera con **Preferences DataStore** e interacción con otras apps del teléfono mediante **`Intent` implícitos**.

---

## Funcionalidades

- **Listado reactivo con búsqueda y filtros persistidos:**
  - Buscador en tiempo real por título, teléfono, fecha/hora o notas (respaldado en `SavedStateHandle`).
  - Filtros por estado (`Todas`, `Pendientes`, `Completadas`) con `FilterChip`, persistidos entre cierres completos mediante **Preferences DataStore**.
  - Cambio rápido de estado directamente desde cada tarjeta.
- **Detalle de visita y acciones nativas:**
  - Ficha completa con estado reactivo sincronizado con la lista y manejo explícito de visita no encontrada (`VisitDetailUiState.NotFound`).
  - **Recordatorio por WhatsApp:** construye enlaces `https://wa.me/<digitos>?text=...` mediante `Intent.ACTION_VIEW` con manejo seguro de `ActivityNotFoundException`.
  - **Compartir resumen:** abre el *Share Sheet* nativo del sistema (`Intent.ACTION_SEND` + `Intent.createChooser`).
- **Formulario reutilizable de alta y edición:**
  - Mismo destino tipado (`VisitFormDestination(visitId: String? = null)`) para crear desde el `FAB` o editar desde el detalle.
  - **Selector nativo de fecha y hora:** `DatePickerDialog` + `DatePicker` y `TimePicker` 24h de Material 3, preseleccionando la fecha de hoy y `10:00` al crear una visita nueva, con conversión explícita `ZoneOffset.UTC` para evitar corrimientos de día.
  - Validación en tiempo real (título ≥ 3 caracteres, teléfono 8–15 dígitos ASCII, fecha válida) y guarda contra doble tap al guardar.
  - Borrador completo respaldado en `SavedStateHandle` (con flag de inicialización para no sobrescribir cambios no guardados tras *Process Death*).

---

## Arquitectura (MAD + UDF)

La app sigue la **Guide to App Architecture** con **Single-Activity** (`enableEdgeToEdge()`), **Unidirectional Data Flow** y **State Hoisting** (cada pantalla separa un conector `*Route` con `ViewModel` + `collectAsStateWithLifecycle()` de un Composable `*Screen` *stateless* con `@Preview`).

```mermaid
flowchart LR
    UI["Compose UI (Stateless Screen)"] -->|Eventos de usuario| VM["ViewModel (StateFlow / UDF)"]
    VM -->|UiState inmutable| UI
    VM --> SSH["SavedStateHandle (Borrador y búsqueda)"]
    VM --> VRepo["VisitRepository (StateFlow en memoria)"]
    VM --> PRepo["UserPreferencesRepository (Preferences DataStore)"]
```

### Decisiones técnicas destacadas
- **Sin librerías de DI pesadas en este alcance:** `VisitasExpressApplication` mantiene las instancias compartidas del proceso y las inyecta con `ViewModelProvider.Factory` (`viewModelFactory` + `APPLICATION_KEY`).
- **Conversión UTC segura en `DatePicker`:** Material 3 `DatePicker` entrega milisegundos en medianoche UTC; `VisitDateTime.kt` los convierte con `ZoneOffset.UTC` y parsea fechas en modo `ResolverStyle.STRICT` (`dd/MM/uuuu HH:mm`).
- **Testabilidad pura en JVM:** `VisitDetailViewModel` y `VisitFormViewModel` reciben IDs y abstracciones por constructor (extrayendo `toRoute` en el `Factory`), permitiendo ejecutar la suite unitaria completa sin emulador ni Robolectric.

---

## Stack técnico

Versiones centralizadas en [`gradle/libs.versions.toml`](gradle/libs.versions.toml):

| Componente | Versión / Referencia | Uso principal |
| :--- | :--- | :--- |
| **Android Gradle Plugin (AGP)** | `9.5.3` | Compilación (`minSdk 28`, `compileSdk / targetSdk 37`) |
| **Kotlin** | `2.2.10` | Lenguaje, coroutines y `kotlinx.serialization` |
| **Jetpack Compose BOM** | `2026.02.01` | UI declarativa + Material 3 + `material-icons-core` |
| **AndroidX Lifecycle** | `2.11.1` | `ViewModel`, `SavedStateHandle` y `collectAsStateWithLifecycle()` |
| **Navigation Compose** | `2.10.2` | Rutas tipadas con `@Serializable` y `launchSingleTop` |
| **Kotlinx Serialization JSON** | `1.9.0` | Serialización de destinos de navegación |
| **Preferences DataStore** | `1.3.0` | Persistencia asíncrona del filtro activo |
| **Kotlinx Coroutines Test** | `1.11.0` | Tests unitarios de `ViewModel`s y `StateFlow` |

---

## Estructura del proyecto

```text
app/src/
├── main/java/com/tufdora/visitasexpress/
│   ├── MainActivity.kt                  # Activity única Edge-to-Edge
│   ├── VisitasExpressApplication.kt     # Contenedor de dependencias de aplicación
│   ├── model/
│   │   └── Visit.kt                     # Visit, VisitStatus y VisitFilter
│   ├── data/
│   │   ├── VisitRepository.kt           # Contrato reactivo de visitas
│   │   ├── InMemoryVisitRepository.kt   # Repositorio en memoria + SeedVisits
│   │   └── UserPreferencesRepository.kt # Persistencia de filtro con DataStore
│   ├── navigation/
│   │   ├── AppRoutes.kt                 # Destinos @Serializable
│   │   └── VisitasNavHost.kt            # Grafo de navegación Compose
│   ├── ui/
│   │   ├── visits/                      # VisitsListViewModel + VisitsListScreen
│   │   ├── detail/                      # VisitDetailViewModel + VisitDetailScreen
│   │   ├── form/                        # VisitFormViewModel + VisitFormScreen
│   │   └── theme/                       # Material 3 Theme, Color, Type
│   └── util/
│       ├── VisitDateTime.kt             # Conversión UTC, formateo y parseo estricto
│       └── VisitIntents.kt              # Intents implícitos (WhatsApp y Share Sheet)
└── test/java/com/tufdora/visitasexpress/
    ├── MainDispatcherRule.kt
    ├── data/                            # FakeUserPreferencesRepository, InMemoryVisitRepositoryTest
    ├── ui/                              # VisitsListViewModelTest, VisitDetailViewModelTest, VisitFormViewModelTest
    └── util/                            # VisitDateTimeTest, VisitIntentsTest
```

---

## Cómo compilar y probar

### Requisitos
- **Android Studio** reciente (o **JDK 21/25** compatible con Gradle 9.9 y Android SDK 37).
- Dispositivo Android (API 28+) o emulador con KVM para ejecución visual.

### Comandos

```bash
# Compilar APK debug
./gradlew :app:assembleDebug

# Ejecutar los 19 tests unitarios JVM (6 suites)
./gradlew :app:testDebugUnitTest
```

### Probar *Process Death* con `adb`
1. Abrí **Nueva visita** (o escribí texto en el buscador de la lista) y dejá un borrador sin guardar.
2. Enviá la app a segundo plano con el botón/gesto **Home**.
3. Ejecutá desde la terminal:
   ```bash
   adb shell am kill com.tufdora.visitasexpress
   ```
4. Volvé a abrir la app desde **Recientes**: el borrador del formulario y el texto buscado se restauran desde `SavedStateHandle`.

---

> **Alcance de esta etapa:** las visitas se almacenan en memoria (precargadas con 6 registros de ejemplo en `SeedVisits`), mientras que el filtro seleccionado persiste en disco mediante **Preferences DataStore**.
