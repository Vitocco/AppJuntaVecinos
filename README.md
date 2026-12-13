# Junta Zaror

App Android de la **Junta de Vecinos Población Zaror** para reservar las sedes comunitarias y dar
transparencia financiera a los vecinos, con un backend de microservicios en Spring Boot.

## Pasos para ejecutar

**Backend** (requiere Docker Desktop)

```bash
cd backend
cp .env.example .env          # completar los valores (ver backend/README.md)
docker compose up -d --build
```

> Si el puerto **3306** está ocupado (por ejemplo, el MySQL de XAMPP), detenerlo antes de
> `docker compose up`: el contenedor de MySQL publica ese puerto en el PC.

Esperar **1 minuto** y revisar <http://localhost:8761>: deben aparecer MS-AUTH, MS-USUARIO,
MS-RESERVA, MS-FINANZA y MS-GATEWAY.

**App**

1. Abrir la carpeta raíz del repositorio en Android Studio.
2. Hacer **Gradle Sync**.
3. **Run** en el emulador.

> El backend usa el **mirror de Google para Maven Central** (la red de DUOC bloquea Maven Central)
> en Maven/Docker (`settings.xml` de cada microservicio). La app apunta a `http://10.0.2.2:8080/`, que es el PC visto
> desde el **emulador** de Android.

## Pruebas unitarias

**78 pruebas** con JUnit 4 + MockK + `kotlinx-coroutines-test`, todas pasan. Cobertura medida con **Kover**
sobre los ViewModel y los Repository (la lógica de la app; las pantallas Compose no se miden):

| Líneas | Instrucciones | Métodos | Ramas |
|--------|---------------|---------|-------|
| **89,7 %** | 87,9 % | 80,7 % | 64,7 % |

**Cómo correrlas** (desde la raíz del repositorio):

```bash
./gradlew testDebugUnitTest koverHtmlReportDebug
```

- Resultados: `app/build/reports/tests/testDebugUnitTest/index.html`
- Cobertura: `app/build/reports/kover/htmlDebug/index.html`

> En Windows usar `.\gradlew`. Si falla con *"jlink executable ... does not exist"*, usar el JDK de
> Android Studio: `$env:JAVA_HOME="C:\Program Files\Android\Android Studio\jbr"`.

![Cobertura](docs/cobertura.png)

Todas siguen el mismo esquema **Preparar / Ejecutar / Verificar**: el repositorio o la API se reemplazan
por un *mock* de MockK, así las pruebas no necesitan el backend ni un emulador.

| Archivo de prueba | Qué prueba |
|-------------------|------------|
| `LoginViewModelTest` | Login correcto entrega el rol; clave incorrecta; campos vacíos o inválidos no llaman al repositorio |
| `RegistroViewModelTest` | Registro válido; email repetido (409) bajo el campo correo; contraseñas distintas; campos obligatorios |
| `RecuperarViewModelTest` | Recuperar contraseña con éxito; error del backend; validación que no llama al repositorio |
| `PerfilViewModelTest` | Guardar perfil (teléfono con +56); error del backend; datos inválidos |
| `VecinoInicioViewModelTest` | Resumen y próximas reservas; feriados futuros (máx. 5); sin conexión |
| `SolicitarArriendoViewModelTest` | Reserva válida; choque de horario (409); horas y campos inválidos |
| `MisReservasViewModelTest` | Orden de reservas; cancelar; pagar con Webpay; error al cargar |
| `PagoWebpayViewModelTest` | URL inicial; "Intentar de nuevo" pide otra transacción; error al reintentar |
| `FinanzasViewModelTest` | Movimientos del más nuevo al más viejo; error en informes |
| `DirectivaViewModelsTest` | Inicio de la Directiva (pendientes, aprobar y recargar) y Solicitudes |
| `SedesViewModelsTest` | Calendario de ocupación, detalle de sede y detalle de informe |
| `TesoreroViewModelsTest` | Inicio del tesorero, Movimientos (anular), Pagos e Informes |
| `RegistrarMovimientoViewModelTest` | Gasto con foto comprimida; monto 0; sin categoría; error del servidor |
| `RegistrarPagoViewModelTest` | Pago válido con foto; campos faltantes; error del servidor |
| `NuevoInformeViewModelTest` | Informe válido; título corto y fechas al revés; error del servidor |
| `AuthRepositoryTest` | Login guarda la sesión; sin red no la guarda; recuperar contraseña (éxito y error 400) |
| `ReservaRepositoryTest` / `SedeRepositoryTest` | Guardan en Room y, con la API caída, devuelven la caché |
| `FinanzasRepositoryTest` / `PagoRepositoryTest` / `InformeRepositoryTest` | Llamadas a la API, envío de fotos (multipart) y errores |
| `UsuarioRepositoryTest` | Editar perfil actualiza el nombre de la sesión (y no la toca si falla) |
| `FeriadoRepositoryTest` | Feriados de la API externa Nager.Date; sin internet |

## Usuarios de prueba

Contraseña de todos: **`1234`**

| Correo | Rol |
|--------|-----|
| `camila@zaror.cl` | Vecina |
| `luis@zaror.cl` | Vecino |
| `directiva@zaror.cl` | Directiva |
| `tesorero@zaror.cl` | Tesorero |

**Tarjeta de prueba de Webpay** (ambiente de integración de Transbank, sin cobros reales):

| Dato | Valor |
|------|-------|
| Tarjeta VISA | `4051 8856 0044 6623` |
| CVV | `123` |
| Vencimiento | cualquier fecha futura |
| RUT (banco) | `11.111.111-1` |
| Clave | `123` |

## Integrantes

Victor Cortez y Catalina Correa · DSY1105 · grupo 10

## Funcionalidades

**Vecino**
- Registro e inicio de sesión
- Recuperar la contraseña con el correo y la fecha de nacimiento
- Inicio con saldo de la junta y próximos feriados (API Nager.Date)
- Solicitar arriendo de una sede (fecha, horario, motivo y asistentes)
- Ver sus reservas, cancelarlas y pagarlas con Webpay o ver los datos de transferencia
- Ver las finanzas del mes y los informes de rendición publicados
- Editar su perfil

**Directiva**
- Aprobar o rechazar solicitudes de arriendo con una observación
- Calendario de ocupación por sede
- Ver las finanzas y los informes

**Tesorero**
- Registrar ingresos y gastos con foto de la boleta (cámara o galería)
- Editar, anular y ver el comprobante de los movimientos
- Registrar pagos manuales de arriendos (transferencia o efectivo) y ver todos los pagos
- Crear informes de rendición (borrador o publicado)

## Arquitectura y POO

### Sistema

```
                         ┌───────────────────────────────┐
                         │  Gateway :8080  (valida JWT)  │──── Eureka :8761
App Android ─(Retrofit)─►│                               │
                         └──┬─────────┬─────────┬─────────┘
                            ▼         ▼         ▼         ▼
                         ms-auth  ms-usuario ms-reserva ms-finanza ──► Webpay (Transbank)
                            └─────────┴────┬────┴─────────┘
                                           ▼
                                      MySQL 8

App Android ─(Retrofit separado, sin token)─► API externa Nager.Date
```

### MVVM en la app

- **View** (`ui/screens`): pantallas Compose que solo dibujan el estado y avisan las acciones del usuario.
- **ViewModel** (`ui/viewmodel`): guarda el estado en `StateFlow`, valida los formularios y llama a los repositorios.
- **Repository** (`data/repository`): única puerta a los datos; usa Retrofit (`ApiService`) y la caché de Room.
- **Model** (`data/remote/dto`, `data/model`): data classes con los datos del backend y de los formularios.

### Herencia y polimorfismo

`GestionReservasViewModel` es una **clase abstracta** con la lógica común para aprobar o rechazar
solicitudes y una función abstracta `cargar()`. Dos pantallas de la Directiva la **heredan** y cada
una implementa `cargar()` a su manera (**override**):

```kotlin
abstract class GestionReservasViewModel(...) : AndroidViewModel(application) {
    abstract fun cargar()
    fun confirmarDecision(observacion: String) { ...; cargar() }   // llama a la versión de la hija
}

class DirectivaInicioViewModel(...) : GestionReservasViewModel(...) {
    override fun cargar() { /* pendientes, aprobadas del mes y próximas */ }
}

class SolicitudesViewModel(...) : GestionReservasViewModel(...) {
    override fun cargar() { /* solo las solicitudes pendientes */ }
}
```

`confirmarDecision()` está escrita una sola vez en la clase padre, pero al terminar llama a `cargar()`
y se ejecuta la versión de la hija que corresponda (**polimorfismo**).

### Clases selladas con `when`

- `sealed interface EstadoUi` (`Cargando`, `Listo`, `Error`) es el estado de cada pantalla que carga datos.
- `sealed class Resultado` (`Exito`, `Error`) es lo que devuelve cada función de los repositorios.

Como son selladas, el `when` obliga a cubrir todos los casos y no necesita `else`:

```kotlin
fun <T> Resultado<T>.aEstadoUi(): EstadoUi<T> = when (this) {
    is Resultado.Exito -> EstadoUi.Listo(datos, desdeCache)
    is Resultado.Error -> EstadoUi.Error(mensaje)
}
```

### Manejo de excepciones

Todas las llamadas al backend pasan por `llamarApi` (`data/remote/Resultado.kt`), que captura los errores
con `try/catch` y los convierte en `Resultado.Error`, así la app nunca se cae por un error de red:

| Excepción | Cuándo pasa | Qué muestra la app |
|-----------|-------------|--------------------|
| `HttpException` | El backend responde 4xx/5xx | El `mensaje` del JSON de error (ej: "Email o contraseña incorrectos") |
| `IOException` | Backend apagado, sin internet o timeout | "No se pudo conectar con el servidor" |
| `JsonParseException` | La respuesta no tiene el formato esperado | "La respuesta del servidor no tiene el formato esperado" |

`CancellationException` se vuelve a lanzar: si el usuario sale de la pantalla, la corrutina se cancela y eso no es un error.

## Endpoints utilizados

### Microservicios (vía gateway `http://10.0.2.2:8080/`)

Roles: **Todos** = cualquier usuario con sesión · **D** = Directiva · **T** = Tesorero.

| Método | Ruta | Rol | Para qué |
|--------|------|-----|----------|
| POST | `/api/auth/login` | Público | Iniciar sesión (devuelve el token JWT) |
| POST | `/api/auth/register` | Público | Registrarse como vecino |
| POST | `/api/auth/recuperar` | Público | Recuperar contraseña (correo + fecha de nacimiento + nueva clave) |
| GET | `/api/usuarios/me` | Todos | Ver mi perfil |
| PUT | `/api/usuarios/me` | Todos | Editar mi perfil |
| GET | `/api/sedes` | Todos | Listar sedes con fotos y precio |
| GET | `/api/sedes/{id}/disponibilidad?anio=&mes=` | Todos | Horarios ocupados de una sede |
| POST | `/api/reservas` | Todos | Solicitar un arriendo |
| GET | `/api/reservas/mias` | Todos | Mis reservas |
| GET | `/api/reservas?estado=` | D, T | Todas las reservas (filtro por estado) |
| PUT | `/api/reservas/{id}/estado` | D | Aprobar o rechazar una reserva |
| DELETE | `/api/reservas/{id}` | Dueño | Cancelar mi reserva |
| GET | `/api/finanzas/resumen?anio=&mes=` | Todos | Saldo, ingresos y gastos del mes |
| GET | `/api/categorias` | T | Categorías de ingresos y gastos |
| GET | `/api/movimientos?anio=&mes=` | D, T | Movimientos del mes |
| POST | `/api/movimientos` | T | Registrar movimiento (multipart con foto opcional) |
| PUT | `/api/movimientos/{id}` | T | Editar movimiento |
| DELETE | `/api/movimientos/{id}` | T | Anular movimiento |
| GET | `/api/pagos` | D, T | Listar pagos |
| POST | `/api/pagos` | T | Registrar pago manual (multipart con comprobante) |
| POST | `/api/pagos/webpay/iniciar` | Vecino dueño | Iniciar el pago con Webpay |
| GET | `/api/informes` | Todos | Listar informes (el vecino solo ve los publicados) |
| GET | `/api/informes/{id}` | Todos | Detalle de un informe con totales |
| POST | `/api/informes` | T | Crear informe |

Las imágenes (`/api/sedes/fotos/{archivo}` y `/api/movimientos/{id}/comprobante`) se cargan con Coil.

### API externa

| Método | URL | Para qué |
|--------|-----|----------|
| GET | `https://date.nager.at/api/v3/publicholidays/{anio}/CL` | Feriados de Chile del año |

## APK firmado

- APK: [`apk/JuntaZaror-release.apk`](apk/JuntaZaror-release.apk)
- Llave: [`keystore/junta-zaror.jks`](keystore/junta-zaror.jks)
- Firma configurada en `app/build.gradle.kts` (`signingConfigs`).
- Las contraseñas **no se suben**: van en `keystore.properties` (en la raíz), que está en `.gitignore`.

![APK](docs/apk.png)

![Keystore](docs/jks.png)
