# AgendaYa — Reserva de Citas y Servicios Locales

* **Asignatura:** Tópicos Avanzados de Programación (SCD-1027)
* **Institución:** Tecnológico Nacional de México (TecNM) — Campus Querétaro
* **Periodo:** Agosto - Diciembre 2026
* **PRD Seleccionado:** AgendaYa (Plataforma de gestión de citas, disponibilidad atómica y geolocalización de servicios locales)
* **Estudiante:** Paola Cortes Valdes — 25140174

---

## 1. Visión General y Roles de Usuario

**AgendaYa** resuelve la descoordinación en la reserva de servicios locales (barberías, tutorías, talleres y consultorios) evitando el empalme de horarios (*double-booking*), sincronizando los eventos directamente en el calendario nativo del dispositivo y facilitando la navegación GPS hacia el establecimiento.

### Roles Implementados:
1. **Cliente:** Explora el catálogo de servicios locales publicados en tiempo real, consulta la ubicación del establecimiento y traza rutas óptimas GPS, agenda citas seleccionando fecha y hora, adjunta fotografías de comprobante o diagnóstico mediante la cámara y recibe sincronización automática en su calendario y notificaciones locales previas a la cita.
2. **Prestador de Servicios:** Administra su catálogo de servicios (alta y baja), define horarios de atención y fija la ubicación exacta de su local mediante GPS nativo o selección interactiva en el mapa, además de gestionar el estatus de las citas recibidas (`confirmada`, `completada`, `cancelada`) y visualizar los comprobantes enviados por los clientes.

---

## 2. Matriz de Requisitos Técnicos

| Módulo / Requisito | Tecnología / Implementación en AgendaYa | Estado |
| :--- | :--- | :---: |
| **Autenticación y Roles** | Firebase Authentication (Correo/Contraseña) + control de perfiles en Cloud Firestore (`cliente` / `proveedor`). | Completado |
| **Persistencia NoSQL y Transacciones** | Cloud Firestore con colecciones `usuarios`, `servicios`, `citas` y bloqueo atómico (`runTransaction`) en `slots_ocupados` contra *double-booking*. | Completado |
| **Captura y Almacenamiento Multimedia** | `ActivityResultContracts.TakePicturePreview` (Cámara nativa) con compresión JPEG y codificación Base64 almacenada en `comprobante_url`. | Completado |
| **Ubicación, Mapas y Rutas** | `FusedLocationProviderClient` (GPS nativo), visualización interactiva con OpenStreetMap (`osmdroid`) y navegación *turn-by-turn* mediante Intents nativos. | Completado |
| **Calendario y Notificaciones** | Inserción directa mediante `CalendarContract.Events` y recordatorios locales programados con `AlarmManager` + `BroadcastReceiver`. | Completado |
| **Arquitectura de Software** | Separación modular en paquetes `model`, `repository`, `utils` y vistas por rol (`ui.auth`, `ui.cliente`, `ui.proveedor`) con ViewBinding. | Completado |

---

## 3. Demostración Visual

| Inicio de Sesión y Roles | Panel del Prestador | Catálogo del Cliente | Mapa y Ruta GPS |
| :---: | :---: | :---: | :---: |
| ![Login](docs/login.png) | ![Prestador](docs/prestador.png) | ![Cliente](docs/cliente.png) | ![Mapa](docs/mapa1.png) || ![Mapa](docs/mapa2.png) || ![Mapa](docs/mapa3.png) |

---

## 4. Instrucciones de Compilación y Ejecución

### Prerrequisitos:
* **Android Studio:** Ladybug / Meerkat o superior.
* **JDK:** Versión 17.
* **SDK Android:** Mínimo Android 8.0 (API 26), compilado con API 35/37.
* **Dispositivo / Emulador:** Con Google Play Services y conexión a Internet.

### Pasos de Instalación:
1. Clonar el repositorio:
   ```bash
   git clone [https://github.com/](https://github.com/)[TU-USUARIO]/AgendaYa.git
