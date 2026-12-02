


# MPAZ PRO 2.° — Aplicación Móvil Educativa (Android)

## 1. Integrantes del Equipo
* **[Renato Diaz 1]** — Desarrollo Android (Jetpack Compose, Room, Retrofit, Pruebas Unitarias) y Seguridad JWT.
* **[Aidmith Ayala 2]** — Microservicio Backend (Spring Boot, MySQL, Docker), Documentación y Gestión Trello.

---

## 2. Funcionalidades Principales
Aplicación móvil nativa desarrollada en **Kotlin** y **Jetpack Compose** bajo arquitectura **MVVM**, orientada a la gestión y evaluación de Objetivos de Aprendizaje (OA) para 2.° Básico con persistencia híbrida (Room local + Spring Boot/MySQL remoto):

* **Control de Acceso por Roles:** Navegación diferenciada para **Jefatura UTP**, **Docente** y **Estudiante**.
* **Módulo Jefatura UTP:** Creación, validación, publicación y deshabilitación de Objetivos de Aprendizaje con control de intentos máximos y trazabilidad.
* **Módulo Estudiante:** Visualización de OA publicados, asistencia auditiva (*Text-to-Speech*), evaluaciones interactivas con cálculo automático de puntaje y sincronización inmediata con MySQL.
* **Módulo Docente:** Monitoreo en tiempo real del progreso estudiantil, registro de observaciones pedagógicas (`PUT`) y depuración de registros (`DELETE`).
* **Seguridad JWT Automatizada:** Interceptor OkHttp en `ProgresoRetrofitInstance` que gestiona e inyecta automáticamente el token `Bearer` en cada petición al backend.
* **Pruebas Unitarias ($\ge 80\%$ Cobertura):** 13 pruebas unitarias implementadas con **JUnit 4**, **MockK** y **Coroutines Test** sobre `ProgresoRepository`, `ProgresoViewModel` y `LoginViewModel`.

---

## 3. Endpoints Utilizados

### Microservicio Propio (`producto-service` — `http://10.0.2.2:9093/`)
* `POST /auth/login` — Obtención automática de token JWT.
* `GET /progreso` — Consulta de resultados almacenados en MySQL.
* `POST /progreso` — Envío de evaluaciones rendidas por el estudiante.
* `PUT /progreso/{id}` — Actualización de observaciones y validación docente.
* `DELETE /progreso/{id}` — Eliminación de registros de progreso.

### API Externa
* `GET https://apis.digital.gob.cl/fl/feriados` — Consulta de feriados legales de Chile para el calendario escolar.

---

## 4. Pasos para Ejecutar la Aplicación
1. Levantar previamente el backend `producto-service` con Docker (`docker compose up -d --build`) en el puerto `9093`.
2. Abrir la carpeta `MiApp` en **Android Studio** y sincronizar Gradle.
3. Para ejecutar las pruebas unitarias y verificar cobertura: clic derecho en `app/src/test/java/com/example/miapp` > **Run 'Tests in com.example.miapp' with Coverage**.
4. Iniciar un emulador Android (API 26+) y ejecutar la app con **Run (`Shift + F10`)**.

---

## 5. Compilación y Firma de APK (`Release`)
La aplicación fue compilada y firmada digitalmente mediante Android Studio (*Build > Generate Signed App Bundle or APK*), dejando los artefactos operativos en el repositorio:

* **Certificado Keystore (`.jks`):** `mpaz_release.jks` (Alias: `mpaz_key`).
* **APK Firmado:** `app/release/app-release.apk` (tarea `:app:assembleRelease` verificada con `BUILD SUCCESSFUL`).