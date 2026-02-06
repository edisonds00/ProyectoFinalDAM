# Moodle Mobile Client  
**Aplicación Android cliente para Moodle mediante API REST y Autenticación Unificada**

[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com)
[![Java](https://img.shields.io/badge/Language-Java-orange.svg)](https://www.java.com)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

Proyecto Integrador - Asignatura: Programación de Dispositivos Móviles  
**Universidad de Guayaquil** - Carrera de Ingeniería en Software  
Autores: Jahirí Nancy Castro Vélez · Edison Mateo Delgado Solano  
Tutor: Ing. Francisco Álvarez Solís, MSc.  
Fecha: Febrero 2026

## Descripción 📱

Esta aplicación Android actúa como cliente móvil para una instancia local de **Moodle**, consumiendo su **API REST** (Web Services) para funcionalidades académicas clave.  

Simula el escenario real de una institución educativa que necesita una app conectada a su campus virtual.  

**Funcionalidades implementadas (alcance obligatorio):**
- Autenticación con **Google Sign-In** (OAuth 2.0) + validación del correo en Moodle.
- Listado de cursos matriculados del usuario estudiante.
- Detalle de curso: actividades (tareas, foros, recursos) con fechas, estado y tipo.
- Visualización y **envío de entregas de tareas** (texto en línea).
- Interacción con foros: listar discusiones, leer posts y **publicar intervenciones**.

**No implementado (opcional, pero valorado):** notificaciones push (Firebase), modo offline, adjuntar archivos en tareas, backend intermedio.

La app se conecta **directamente** a Moodle local (sin backend proxy), usando Retrofit para las llamadas REST y token de servicio para autenticación de operaciones.

## Tecnologías utilizadas 🛠️

- **Lenguaje:** Java (Android nativo)
- **IDE:** Android Studio
- **HTTP/JSON:** Retrofit 2 + Gson
- **Autenticación:** Google Sign-In (Google Play Services)
- **UI:** Activities + RecyclerView + Adapters personalizados
- **Arquitectura:** Capas básicas (Presentación → Servicios API → Modelos)
- **Backend:** Moodle local (Web Services REST habilitados)
- **Entorno de pruebas:** XAMPP (Windows) + Moodle 4.x + IP local (ej. http://192.168.x.x/moodle)

## Requisitos previos para ejecutar el proyecto ⚙️

1. **Moodle local configurado:**
   - Instala XAMPP (Apache + MySQL + PHP).
   - Instala Moodle en `C:\xampp\htdocs\moodle`.
   - Accesible desde red local: `http://TU_IP_LOCAL/moodle`.
   - Crea curso de pruebas, usuario estudiante y admin.
   - Habilita Web Services + protocolo REST.
   - Crea servicio externo con funciones:  
     `core_course_*`, `mod_assign_*`, `mod_forum_*` (lista completa en el código).
   - Genera **tokens** (uno para admin: validación correo; uno para estudiante: operaciones).

2. **Configuración en la app:**
   - En `ApiClient.java` o similar: actualiza `BASE_URL` a tu IP local (ej. `"http://192.168.1.100/moodle/webservice/rest/server.php"`).
   - En variables o strings.xml: agrega `moodleWsToken` (token del estudiante).
   - Configura **Google Sign-In**:
     - Crea proyecto en Firebase/Google Cloud Console.
     - Agrega SHA-1 de tu app (debug y release).
     - Descarga `google-services.json` y ponlo en `app/`.
     - Web client ID para OAuth (en strings.xml).

3. **Dependencias (build.gradle):**
   ```gradle
   implementation 'com.squareup.retrofit2:retrofit:2.9.0'
   implementation 'com.squareup.retrofit2:converter-gson:2.9.0'
   implementation 'com.google.android.gms:play-services-auth:20.7.0'
   // etc.

## Instalación y ejecución 🚀
Clona el repositorio:Bashgit clone https://github.com/TU_USUARIO/TU_REPOSITORIO.git
cd TU_REPOSITORIO
Abre en Android Studio.
Configura local.properties o strings.xml con:
Tu IP de Moodle.
Token de servicio (estudiante).
Client ID de Google si aplica.

Sincroniza Gradle → Run en emulador o dispositivo (misma red WiFi que Moodle).

## Estructura del proyecto 📂
```gradle
├── java/com/practicas/proyectofinal/
│   ├── adapter/          → Adapters RecyclerView
│   ├── api/              → Retrofit + MoodleApiService
│   ├── model/            → POJOs para respuestas JSON
│   └── *Activities*      → Main (login), CourseList, CourseDetail, TaskDetail, Forum, etc.
└── res/layout/           → XML de pantallas y items
