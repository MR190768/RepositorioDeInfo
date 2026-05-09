# RepositorioDeInfo

Aplicación Android para gestionar y explorar recursos educativos en línea, con autenticación de usuarios, favoritos, calificaciones y administración de recursos.

## Descripción

`RepositorioDeInfo` es una app Android que permite a estudiantes y profesores interactuar con un repositorio de recursos educativos. Los usuarios pueden registrarse, iniciar sesión, buscar materiales, calificar recursos, agregar favoritos y los profesores pueden crear, editar y eliminar recursos.

## Características

- Registro e inicio de sesión de usuarios.
- Distintos paneles para *Profesor* y *Estudiante*.
- Uso de `DataStore` para guardar la sesión del usuario.
- Listado de recursos obtenido mediante una API REST con Retrofit.
- Creación, edición y eliminación de recursos para profesores.
- Calificación de recursos y guardado de promedio.
- Favoritos: los estudiantes pueden agregar y eliminar recursos favoritos.
- Búsqueda y filtrado por categorías y texto.
- Carga de imágenes con Coil.

## Tecnologías

- Kotlin
- Android SDK
- AndroidX
- Retrofit + Gson
- DataStore Preferences
- Coil
- RecyclerView
- ViewBinding

## Requisitos

- Android Studio
- Android SDK 36
- Kotlin 1.8+ (según el proyecto Gradle)
- Dispositivo o emulador Android con API 24+.

## Instalación y ejecución

1. Clona el repositorio:
   ```bash
   git clone <url-del-repositorio>
   ```
2. Abre el proyecto en Android Studio.
3. Sincroniza Gradle.
4. Ejecuta la app en un emulador o dispositivo Android.

## Uso

1. Abre la app.
2. Regístrate con nombre, correo, contraseña y rol.
3. Inicia sesión.
4. Si eres *Profesor*, accederás al panel donde puedes:
   - crear nuevos recursos
   - editar recursos existentes
   - eliminar recursos
   - filtrar y buscar recursos
5. Si eres *Estudiante*, accederás al panel donde puedes:
   - buscar recursos
   - ver detalles y abrir enlaces
   - calificar recursos
   - agregar recursos como favoritos
   - ver y administrar la lista de favoritos

## Estructura principal del proyecto

- `app/src/main/java/com/example/repositoriodeinfo/views/`
  - Actividades de la UI: `LoginActivity`, `RegisterActivity`, `StudentActivity`, `TeacherActivity`, `MainActivity`, `favoriteActivity`.
- `app/src/main/java/com/example/repositoriodeinfo/network/`
  - Configuración de Retrofit y servicios REST.
- `app/src/main/java/com/example/repositoriodeinfo/data/`
  - Gestión de sesión de usuario con DataStore.
- `app/src/main/java/com/example/repositoriodeinfo/controller/`
  - Lógica de negocio para usuarios y recursos.
- `app/src/main/java/com/example/repositoriodeinfo/models/`
  - Modelos de datos.

## Notas

- La app usa una API remota MockAPI (`https://68e99f48f1eeb3f856e47608.mockapi.io/DPS/api/`).
- Asegúrate de tener conexión a Internet al usar la app.
- La sesión del usuario se guarda localmente con DataStore.

## Contacto

Para más información, revisa el código fuente en el directorio `app/` y los componentes de la app.
