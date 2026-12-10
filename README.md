# GestorTareas

Aplicación Android para organizar tareas personales. Es el proyecto final de la materia **Desarrollo de Aplicaciones Móviles** (UTNA), con el docente Gerardo Martínez Martínez.

- **Integrantes:** Alan de Jesus Davila Lopez, Guadalupe Marisol Ortiz Mendoza, Arleth Mariana Ramirez Rodriguez, Elvia de la Luz Ramos Ayala
- **Grupo:** 4B
- **Repositorio:** https://github.com/ALANN154/GestorTareas.git

## Qué hace la app

- Crear cuenta e iniciar sesión. La sesión se queda guardada aunque se cierre la app o se reinicie el celular.
- Crear, consultar, editar y eliminar tareas. Cada tarea tiene nombre, descripción, prioridad (Alta, Media, Baja), categoría (Escuela, Personal, Trabajo, Otro), si es urgente y su estado (Pendiente, En progreso, Completada).
- Marcar una tarea como completada con el casillero de su tarjeta.
- Buscar por nombre, filtrar por estado, prioridad y categoría, y ordenar por más recientes, prioridad o nombre.
- Pantalla de configuración: modo claro u oscuro, notificaciones, idioma (español e inglés), dirección del servidor, restablecer la configuración y cerrar sesión.
- Registro de la cuenta también en un servidor por HTTP (con Retrofit) y una prueba de conexión con el servidor.
- Dos sensores: el acelerómetro (agitar) y el sensor de luz.

## Requisitos

- Android Studio reciente. Versión usada por el equipo: Android Studio Rabbit 1 | 2026.2.1.
- Un celular o emulador con **Android 8.0 (API 26) o más nuevo**.
- Para la parte del servidor: estar en la misma red Wi-Fi que el servidor y conocer su dirección. Sin servidor la app sigue funcionando (ver "Manejo de errores").

## Cómo abrirla y ejecutarla

**Desde el código**

1. Clonar el repositorio o descomprimir el proyecto.
2. En Android Studio: **File > Open** y elegir la carpeta del proyecto.
3. Esperar a que termine el **Sync** de Gradle.
4. Elegir un celular o emulador y darle **Run**.

**Con el APK**

1. Pasar `app-debug.apk` al celular.
2. Abrirlo y permitir la instalación de apps de orígenes desconocidos si lo pide.
3. Si ya había una versión instalada y marca conflicto, desinstalar la anterior primero.

## Configuración necesaria

La única configuración es la **dirección del servidor**. En la app: **Configuración > Servidor**, escribir la dirección (por ejemplo `http://192.168.1.118:3000/`) y tocar **Guardar y probar conexión**. La dirección que viene por defecto es la del servidor de clase, y como cambia según la red, se puede cambiar desde la app sin recompilar.

En el repositorio no hay contraseñas, tokens ni llaves. Solo está esa dirección de red local, que no es un dato secreto.

## Arquitectura y componentes

Se usa una arquitectura tipo MVC con una capa de repositorio: las pantallas (Activities y sus layouts XML) no hablan directo con la base de datos ni con el servidor, sino a través de repositorios.

```
com.example.gestortareas
├── (raíz)           Activities: MainActivity (login), RegisterActivity,
│                    TaskListActivity, TaskFormActivity, SettingsActivity.
│                    GestorTareasApp (aplica las preferencias al abrir la app),
│                    ApiService, RetrofitClient y los modelos del servidor
├── data             Room: AppDatabase, UserEntity, TaskEntity, UserDao, TaskDao
│                    DataStore: PreferencesManager
├── repository       UserRepository, TaskRepository, ServidorRepository
├── logic            Validador, Opciones, ErroresRed, DireccionServidor
├── adaptadores      TareasAdapter (las tarjetas de la lista)
├── sensores         DetectorDeLuz
└── utilidades       Ajuste de márgenes y teclado
```

Librerías principales: Room 2.8.5, DataStore 1.1.3, Retrofit 2.11.0 con Gson, OkHttp (logging) 4.12.0, corrutinas 1.8.1 y Material Components.

## Modelo de datos (Room)

**users**

| Campo | Tipo | Nota |
|---|---|---|
| id | Int | llave primaria, autogenerada |
| nombre | texto | |
| email | texto | no se repite (se revisa sin distinguir mayúsculas) |
| password | texto | se guarda cifrada (SHA-256), no en texto normal |

**tasks**

| Campo | Tipo | Nota |
|---|---|---|
| id | Int | llave primaria, autogenerada |
| titulo | texto | obligatorio, máximo 50 caracteres, no se repite por usuario |
| descripcion | texto | opcional |
| prioridad | texto | Alta, Media o Baja |
| categoria | texto | Escuela, Personal, Trabajo u Otro |
| urgente | Boolean | |
| estado | texto | Pendiente, En progreso o Completada |
| userId | Int | llave foránea hacia `users.id`, con borrado en cascada |

Cada consulta de tareas lleva el `userId`, así que cada usuario solo ve las suyas. Hay un índice sobre `userId`, y la búsqueda, los filtros y el orden se hacen en SQL.

## Preferencias guardadas (DataStore)

| Clave | Para qué sirve | Valor por defecto |
|---|---|---|
| user_id, user_name, is_logged_in | sesión iniciada | sin sesión |
| modo_oscuro | tema claro u oscuro | claro |
| notificaciones | interruptor de notificaciones | activado |
| idioma | español o inglés | es |
| servidor | dirección del servidor | `http://192.168.1.118:3000/` |

**Restablecer configuración** devuelve el tema, las notificaciones y el idioma a sus valores por defecto. No toca la sesión ni la dirección del servidor. El interruptor de notificaciones guarda la preferencia, pero la app todavía no envía notificaciones.

## Servicio HTTP (Retrofit)

Se usa la API del profesor, "API de usuarios, grupos y tareas", cuya documentación (Swagger) está en `/docs` del servidor. Esa API no tiene autenticación. De ahí se usan dos peticiones:

| Petición | Qué hace | Quién la activa |
|---|---|---|
| `POST /users` | Registra el usuario en el servidor. Se manda `name`, `email`, `password` y `photoUrl`. | Botón **Crear cuenta** |
| `GET /health` | Comprueba que el servidor responde. | Botón **Guardar y probar conexión** en Configuración |

Las tareas se guardan solo en el teléfono, con Room. Como el servidor no tiene login, la contraseña se revisa en el teléfono.

Cómo se muestra el resultado:

- **200 o 201:** "Cuenta creada" o "Servidor conectado (código 200)".
- **409** (correo ya existente): se avisa, y la cuenta se crea de todos modos en el teléfono.
- **Otro código:** se muestra el número del error.
- **Sin conexión o tiempo agotado:** mensaje claro, sin cerrar la app. Los tiempos de espera son 10 segundos para conectar y 15 para leer.
- Mientras espera, el botón se desactiva y aparece una barra de progreso.

## Sensores

- **Acelerómetro:** en el login, al agitar el celular con fuerza, pregunta si se quieren limpiar los campos.
- **Sensor de luz:** en la lista de tareas, si hay poca luz (menos de 10 lux) y el modo oscuro está apagado, sugiere activarlo con un botón.

Ninguno pide permisos. Si el dispositivo no tiene el sensor, la app funciona igual sin esa función. Los dos se activan al entrar a la pantalla y se liberan al salir.

## Manejo de errores y estados

- **Lista vacía:** mensaje distinto si no hay tareas todavía o si ningún resultado coincide con la búsqueda o los filtros.
- **Carga:** barra de progreso al registrarse y texto "Probando conexión..." al probar el servidor.
- **Éxito:** mensajes al crear cuenta, guardar, actualizar y eliminar tareas.
- **Errores:** mensajes entendibles para campos vacíos, correo inválido, contraseña corta, nombre de tarea repetido, errores del servidor y falta de conexión.
- **Sin conexión:** se puede crear cuenta (queda guardada en el teléfono) e iniciar sesión, y todas las tareas funcionan porque se guardan en el celular.
- **Acciones destructivas:** eliminar una tarea pide confirmación.
- Los botones se desactivan mientras guardan, para no mandar dos veces la misma acción. Las operaciones de base de datos y de red se hacen con corrutinas, fuera del hilo principal.

## Seguridad y accesibilidad

- Las contraseñas se guardan cifradas con SHA-256 y el registro de red no deja las contraseñas en Logcat.
- Cada usuario solo ve sus tareas.
- El servidor de clase usa `http` y no `https`, por eso el manifest permite tráfico sin cifrar. Para una app real habría que usar HTTPS.
- Los campos tienen etiqueta y los botones tienen un tamaño cómodo para tocar. Las pantallas se desplazan, suben cuando sale el teclado y se adaptan a tabletas.

## Pruebas realizadas

Se probaron a mano, en un emulador y en un Samsung Galaxy A56:

1. Crear cuenta e iniciar sesión, con datos válidos e inválidos.
2. Crear, editar, completar y eliminar tareas. Buscar, filtrar y ordenar.
3. Cerrar la app por completo y abrirla: siguen la sesión, el tema y el idioma.
4. Cambiar modo oscuro e idioma, y restablecer la configuración.
5. Sin conexión (modo avión): crear cuenta avisa del problema sin cerrar la app.
6. Con servidor, en clase: registrar una cuenta y comprobar que aparece en el Swagger, y probar la conexión.
7. Agitar el celular en el login y tapar el sensor de luz en la lista de tareas.

## Limitaciones y mejoras posibles

- Las contraseñas llevan SHA-256 sin "sal". Se podría mejorar con un algoritmo diseñado para contraseñas.
- Las tareas no se sincronizan con el servidor. Se podría agregar.
- Las notificaciones solo guardan la preferencia.
- Se podría agregar una papelera para recuperar tareas eliminadas.
