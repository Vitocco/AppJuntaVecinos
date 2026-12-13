package com.example.appjuntavecinos.ui.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appjuntavecinos.data.model.RecuperarModel
import com.example.appjuntavecinos.data.remote.Resultado
import com.example.appjuntavecinos.data.remote.RetrofitClient
import com.example.appjuntavecinos.data.remote.dto.RecuperarRequest
import com.example.appjuntavecinos.data.repository.AuthRepository
import com.example.appjuntavecinos.util.Fechas
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

// Un mensaje de error por campo. null = sin error
data class RecuperarErrores(
    val email: String? = null,
    val fechaNacimiento: String? = null,
    val nuevaPassword: String? = null,
    val confirmarPassword: String? = null
)

// Repositorio y validador de email por constructor (con valor por defecto) para las pruebas unitarias:
// Patterns es de Android y no existe en la JVM de los tests.
class RecuperarViewModel(
    private val repositorio: AuthRepository = AuthRepository(RetrofitClient.api),
    private val esEmailValido: (String) -> Boolean = { Patterns.EMAIL_ADDRESS.matcher(it).matches() }
) : ViewModel() {

    private val _formulario = MutableStateFlow(RecuperarModel())
    val formulario: StateFlow<RecuperarModel> = _formulario.asStateFlow()

    private val _errores = MutableStateFlow(RecuperarErrores())
    val errores: StateFlow<RecuperarErrores> = _errores.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    // Error del backend ("Los datos no coinciden con una cuenta registrada") o de conexión
    private val _mensajeError = MutableStateFlow<String?>(null)
    val mensajeError: StateFlow<String?> = _mensajeError.asStateFlow()

    fun actualizarEmail(valor: String) {
        if (valor == _formulario.value.email) return   // el teclado re-envió el mismo texto
        _formulario.value = _formulario.value.copy(email = valor)
        _errores.value = _errores.value.copy(email = null)
        _mensajeError.value = null
    }
    fun actualizarFechaNacimiento(valor: LocalDate) {
        _formulario.value = _formulario.value.copy(fechaNacimiento = valor)
        _errores.value = _errores.value.copy(fechaNacimiento = null)
        _mensajeError.value = null
    }
    fun actualizarNuevaPassword(valor: String) {
        if (valor == _formulario.value.nuevaPassword) return
        _formulario.value = _formulario.value.copy(nuevaPassword = valor)
        _errores.value = _errores.value.copy(nuevaPassword = null)
    }
    fun actualizarConfirmarPassword(valor: String) {
        if (valor == _formulario.value.confirmarPassword) return
        _formulario.value = _formulario.value.copy(confirmarPassword = valor)
        _errores.value = _errores.value.copy(confirmarPassword = null)
    }

    fun validarFormulario(): Boolean {
        val datos = _formulario.value
        var emailError: String? = null
        var fechaError: String? = null
        var passwordError: String? = null
        var confirmarError: String? = null

        if (datos.email.isBlank()) {
            emailError = "El correo es obligatorio"
        } else if (!esEmailValido(datos.email.trim())) {
            emailError = "Formato inválido. Ej: nombre@correo.com"
        }

        if (datos.fechaNacimiento == null) {
            fechaError = "Debe seleccionar una fecha"
        }

        if (datos.nuevaPassword.length < 4) {
            passwordError = "Debe tener al menos 4 caracteres"
        }
        if (datos.confirmarPassword != datos.nuevaPassword) {
            confirmarError = "Las contraseñas no coinciden"
        }

        val nuevosErrores = RecuperarErrores(
            email = emailError,
            fechaNacimiento = fechaError,
            nuevaPassword = passwordError,
            confirmarPassword = confirmarError
        )
        _errores.value = nuevosErrores
        return nuevosErrores == RecuperarErrores()
    }

    // 1° valida (si falla NO llama al backend), 2° POST api/auth/recuperar, 3° avisa el mensaje de éxito.
    fun recuperar(onExito: (String) -> Unit) {
        if (_cargando.value || !validarFormulario()) return
        val d = _formulario.value

        val solicitud = RecuperarRequest(
            email = d.email.trim(),
            fechaNacimiento = Fechas.aApi(d.fechaNacimiento!!),   // "1990-04-12"
            nuevaPassword = d.nuevaPassword
        )

        viewModelScope.launch {
            _cargando.value = true
            _mensajeError.value = null
            when (val r = repositorio.recuperar(solicitud)) {
                is Resultado.Exito -> onExito("¡Contraseña actualizada! Ya puedes iniciar sesión")
                is Resultado.Error -> _mensajeError.value = r.mensaje
            }
            _cargando.value = false
        }
    }
}
