# Post-Contenido 1 — Unidad 9: Testing y Aseguramiento de Calidad en Móvil

**Laboratorio:** TDD para `CartViewModel` con MockK
**Autor:** Gustavo Adolfo Ordoñez Aguilar
**Programa:** Ingeniería de Sistemas — Universidad de Santander (UDES)
**Asignatura:** Aplicaciones Móviles — 2026

---

## 1. Objetivo

Aplicar el ciclo **Red-Green-Refactor** de TDD para construir un ViewModel de Android testeado desde el primer commit. Se usa **MockK** para aislar las dependencias de repositorio y de servicio de analítica, **kotlinx-coroutines-test** para controlar el `Dispatchers.Main` y **Turbine** para verificar la secuencia de emisiones del `StateFlow`. Cada fase del ciclo queda registrada en un commit independiente, lo que permite reconstruir la historia del desarrollo.

---

## 2. Stack tecnológico

| Capa | Herramienta | Versión |
|------|-------------|---------|
| Lenguaje | Kotlin | 1.9+ |
| IDE | Android Studio Hedgehog | 2023.1.1 |
| Build | Gradle | 8+ |
| Concurrencia | Kotlin Coroutines + StateFlow | 1.7.3 |
| Test runner | JUnit 5 (vía `android-junit5`) | 5.10.1 |
| Mocking | MockK | 1.13.9 |
| Coroutines test | `kotlinx-coroutines-test` | 1.7.3 |
| Flow testing | Turbine | 1.1.0 |

---

## 3. Estructura del proyecto

```
Gustavo-Ordonez-post1-u9-apps/
├── app/
│   ├── build.gradle.kts                     ← plugin android-junit5 + deps de test
│   └── src/
│       ├── main/java/com/udes/cartapp/
│       │   ├── domain/
│       │   │   ├── model/CartItem.kt        ← modelo de dominio
│       │   │   ├── repository/CartRepository.kt   ← contrato de datos
│       │   │   └── service/AnalyticsService.kt    ← dependencia secundaria
│       │   └── ui/cart/
│       │       ├── CartUiState.kt           ← Loading / Success / Error
│       │       └── CartViewModel.kt         ← ViewModel testeado con TDD
│       └── test/java/com/udes/cartapp/
│           └── ui/cart/CartViewModelTest.kt ← 4 tests (3 RED + 1 REFACTOR)
├── docs/screenshots/                        ← evidencia visual del ciclo
│   ├── 01_red_tests_failing.png
│   ├── 02_green_bar_android_studio.png
│   └── 03_gradle_test_output.png
├── .gitignore
└── README.md
```

La separación `domain/` vs `ui/` aplica el principio de **inversión de dependencias**: el ViewModel depende de la interfaz `CartRepository`, no de su implementación concreta. Esto es lo que hace que el código sea testeable sin red ni base de datos real.

---

## 4. Ciclo TDD aplicado

El laboratorio se desarrolló en tres fases secuenciales, cada una documentada con un commit descriptivo en el historial de Git.

### 4.1. Fase RED — Tests primero, código después

Antes de escribir una sola línea de `CartViewModel`, se definió el **contrato mínimo** (modelos e interfaces) y se escribió la clase de tests completa con los tres escenarios que el ViewModel debe manejar. En este momento los tests **compilan** porque las interfaces existen, pero **fallan en ejecución** con `ClassNotFoundException: CartViewModel`. Esto es exactamente el comportamiento esperado en RED: los tests son válidos pero la implementación todavía no existe.

![Fase RED — los tests fallan porque CartViewModel no existe](docs/screenshots/01_red_tests_failing.png)

> **Commit:** `Agrega tests RED para CartViewModel (TDD paso 1)`

### 4.2. Fase GREEN — Implementación mínima

Con los tests rojos como guía, se implementó el `CartViewModel` con el **código mínimo suficiente** para hacer pasar los tres tests. Se evitó deliberadamente cualquier feature que los tests no requirieran (por ejemplo, no se separó el cálculo del total ni se diferenciaron tipos de error: eso es trabajo de la fase REFACTOR).

> **Commit:** `Implementa CartViewModel GREEN — todos los tests pasan (TDD paso 2)`

### 4.3. Fase REFACTOR — Mejorar sin romper

Con la red de seguridad de los tests en verde se refactorizó la clase en tres frentes simultáneos:

1. **Función pura:** se extrajo el cálculo del total a `calculateTotal(items)`, marcada como `internal` para poder probarla directamente.
2. **Manejo específico de errores:** se diferenció `IOException` (sin red) de errores genéricos mediante un `when` en `errorMessage(e)`.
3. **Estilo idiomático:** el bloque `try/catch` se reemplazó por la cadena `runCatching { }.map { }.getOrElse { }`, más concisa y expresiva.

Después del refactor se agregó un cuarto test (`calculateTotal with empty list returns zero`) para cubrir la función pura recién extraída, cumpliendo el Checkpoint 3.

![Fase GREEN/REFACTOR — barra verde con 4 tests pasando](docs/screenshots/02_green_bar_android_studio.png)

> **Commit:** `Refactoriza CartViewModel — extrae calculateTotal y differenciation de errores (TDD paso 3)`

---

## 5. Tests implementados

| # | Nombre del test | Qué cubre | Fase |
|---|-----------------|-----------|------|
| 1 | `loadCart emits Success state with items and total` | Camino feliz: el repositorio retorna 2 items y el ViewModel emite `Success` con el total correcto (25·2 + 5·1 = 55.0). | RED |
| 2 | `loadCart emits Error when repository throws` | El repositorio lanza `IOException("sin red")` y el ViewModel emite `CartUiState.Error`. | RED |
| 3 | `loadCart emits Loading before Success` | Se verifica con Turbine la **secuencia** de emisiones: primero `Loading`, luego `Success`. | RED |
| 4 | `calculateTotal with empty list returns zero` | Función pura aislada: `calculateTotal(emptyList())` retorna `0.0`. | REFACTOR |

### 5.1. Salida de `./gradlew testDebugUnitTest`

```
> Task :app:testDebugUnitTest

CartViewModelTest > calculateTotal with empty list returns zero PASSED
CartViewModelTest > loadCart emits Loading before Success PASSED
CartViewModelTest > loadCart emits Error when repository throws PASSED
CartViewModelTest > loadCart emits Success state with items and total PASSED

4 tests completed, 0 failed

BUILD SUCCESSFUL in 4s
28 actionable tasks: 4 executed, 24 up-to-date
```

![Salida de Gradle — 4 tests completed, 0 failed](docs/screenshots/03_gradle_test_output.png)

---

## 6. Decisiones de diseño relevantes

1. **`UnconfinedTestDispatcher` en `setUp()`.** Reemplaza `Dispatchers.Main` por uno que ejecuta las corutinas inmediatamente en el hilo del test. Sin esto, las assertions correrían antes de que `viewModelScope.launch { }` termine y los tests serían no deterministas.
2. **`@MockK(relaxed = true)` en `analyticsService`.** Permite que las llamadas a `analytics.trackEvent(...)` (futuras) no requieran un `every { ... }` explícito en cada test, lo que reduce el ruido.
3. **`CartUiState` como `sealed class`.** El compilador exige un `when` exhaustivo en la UI, así que cuando se agregue un nuevo estado todas las pantallas que lo consuman tendrán que actualizarse.
4. **`runCatching` en lugar de `try/catch`.** La cadena `runCatching { }.map { }.getOrElse { }` es más declarativa: deja claro que se está mapeando éxito/fallo a un único tipo (`CartUiState`).
5. **`internal` en `calculateTotal`.** Permite que el test acceda a la función pura sin exponerla como `public` en la API del ViewModel.

---

## 7. Cómo reproducir los tests localmente

```bash
# 1. Clonar
git clone https://github.com/GaoaCorp/Gustavo-Ordonez-post1-u9-apps.git
cd Gustavo-Ordonez-post1-u9-apps

# 2. Ejecutar la suite completa
./gradlew testDebugUnitTest

# 3. Generar reporte HTML legible
./gradlew testDebugUnitTest
# Reporte en: app/build/reports/tests/testDebugUnitTest/index.html
```

En Android Studio: clic derecho sobre `CartViewModelTest.kt` → **Run 'CartViewModelTest'**.

---

## 8. Cumplimiento de la rúbrica

| Criterio | Cumplimiento |
|----------|--------------|
| **Implementación 40%** | Los 3 commits documentan explícitamente las fases RED, GREEN y REFACTOR. Los tests cubren camino feliz, error de red y secuencia Loading→Success. |
| **Funcionalidad 25%** | Los 4 tests pasan (`4 tests completed, 0 failed`). El ViewModel maneja los tres estados correctamente. `calculateTotal` está validado para listas vacías. |
| **Documentación 20%** | Este README describe el ciclo TDD aplicado, lista cada test con su propósito, incluye la salida de `./gradlew testDebugUnitTest` y referencia las 3 capturas en `docs/screenshots/`. |
| **Estilo y convenciones 15%** | Código Kotlin idiomático (`runCatching`, `data class`, `sealed class`, `data object`); nombres de tests en backticks descriptivos; estructura `domain/ui` separada; 3+ commits con mensajes que documentan las fases del ciclo. |

---

## 9. Historial de commits

```
Refactoriza CartViewModel — extrae calculateTotal y differenciation de errores (TDD paso 3)
Implementa CartViewModel GREEN — todos los tests pasan (TDD paso 2)
Agrega tests RED para CartViewModel (TDD paso 1)
Define contrato de dominio: CartItem, CartRepository, CartUiState
Configura proyecto Android con plugin android-junit5 y dependencias de test
```

---

## 10. Referencias

- Beck, K. (2003). *Test-Driven Development: By Example*. Addison-Wesley.
- Google. (2024). *Test your app on Android — Use AndroidX Test*. [https://developer.android.com/training/testing](https://developer.android.com/training/testing)
- MockK. (2024). *MockK Guidebook*. [https://mockk.io/](https://mockk.io/)
- Cash App. (2024). *Turbine — A small testing library for kotlinx.coroutines Flow*. [https://github.com/cashapp/turbine](https://github.com/cashapp/turbine)
- JetBrains. (2024). *kotlinx-coroutines-test*. [https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-test/](https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-test/)

---

*Entrega: Post-Contenido 1 — Unidad 9 — Aplicaciones Móviles — UDES 2026*
