# MPAZ PRO — Aplicación Móvil Educativa (2.° Básico)

Aplicación móvil nativa desarrollada en **Kotlin** y **Jetpack Compose** bajo arquitectura **MVVM**, diseñada para apoyar la gestión curricular, evaluación pedagógica y seguimiento de Objetivos de Aprendizaje (OA) en 2.° Básico.

---

## Integrantes del Equipo
* **[Aidmith Ayala]** — Desarrollo Frontend Compose, Arquitectura MVVM y Pruebas Unitarias
* **[Renato Diaz]** — Integración Microservicios, Seguridad JWT y Recursos Nativos

---

## Arquitectura y Tecnologías
* **Lenguaje y UI:** Kotlin + Jetpack Compose (Material Design 3)
* **Arquitectura:** MVVM (`ViewModel`, `Repository`, `StateFlow`, Room Database local + Retrofit remoto)
* **Seguridad y Sesión:** Autenticación basada en **JWT** con `SessionManager` (Login, Registro de usuarios, Recuperación de contraseña y Modificación de perfil)
* **Roles del Sistema:** Administrador, Jefatura UTP, Docente y Estudiante
* **Recursos Nativos Integrados:**
    * **Text-to-Speech (`TtsManager`):** Lectura guiada en español (`es-CL` / `es-ES`) para accesibilidad de estudiantes de 2.° Básico.
    * **Cámara y Galería (`ActivityResultContracts`):** Captura fotográfica con solicitud de permiso `CAMERA` en tiempo de ejecución y selección de material visual desde galería.

---

## Conexión con Microservicios (Backend)
La aplicación se conecta a 3 microservicios independientes mediante **Retrofit** (compatible con emulador `10.0.2.2` y dispositivo físico USB mediante `adb reverse`):

| Microservicio | Puerto | Función Principal |
| :--- | :---: | :--- |
| **Auth & Usuarios** | `9091` | Inicio de sesión JWT, registro, recuperación de contraseña y actualización de perfil |
| **Gestión Académica (OA)** | `9092` | Creación, publicación, deshabilitación y consulta de Objetivos de Aprendizaje |
| **Progreso y Evaluaciones** | `9093` | Registro de intentos de estudiantes, revisión y retroalimentación docente |

### Comandos para dispositivo físico por USB
```bash
adb reverse tcp:9091 tcp:9091
adb reverse tcp:9092 tcp:9092
adb reverse tcp:9093 tcp:9093