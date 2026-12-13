package com.example.appjuntavecinos.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.appjuntavecinos.ui.components.BotonAccion
import com.example.appjuntavecinos.ui.components.BotonVolver
import com.example.appjuntavecinos.ui.components.CampoFecha
import com.example.appjuntavecinos.ui.components.CampoTexto
import com.example.appjuntavecinos.ui.components.DosColumnas
import com.example.appjuntavecinos.ui.components.FondoZaror
import com.example.appjuntavecinos.ui.components.MensajeError
import com.example.appjuntavecinos.ui.components.TextoConPunto
import com.example.appjuntavecinos.ui.theme.AppJuntaVecinosTheme
import com.example.appjuntavecinos.ui.theme.GrisCalido
import com.example.appjuntavecinos.ui.viewmodel.RecuperarViewModel
import com.example.appjuntavecinos.util.Fechas

/**
 * Recuperar contraseña: correo + fecha de nacimiento (para confirmar que la cuenta es suya)
 * + nueva contraseña. Al terminar bien vuelve al login con un mensaje de éxito.
 */
@Composable
fun RecuperarScreen(
    onVolver: () -> Unit = {},
    onRecuperado: (String) -> Unit = {},
    viewModel: RecuperarViewModel = viewModel()
) {
    val formulario by viewModel.formulario.collectAsState()
    val errores by viewModel.errores.collectAsState()
    val cargando by viewModel.cargando.collectAsState()
    val mensajeError by viewModel.mensajeError.collectAsState()

    FondoZaror {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            BotonVolver(onClick = onVolver)
            TextoConPunto("Recuperar contraseña", estilo = MaterialTheme.typography.displaySmall)
            Text(
                "Ingresa tu correo y tu fecha de nacimiento para crear una nueva contraseña.",
                style = MaterialTheme.typography.bodyMedium,
                color = GrisCalido
            )

            DosColumnas(
                espacio = 14.dp,
                izquierda = {
                    CampoTexto(
                        etiqueta = "Correo electrónico",
                        valor = formulario.email,
                        onValorChange = viewModel::actualizarEmail,
                        placeholder = "nombre@correo.com",
                        icono = Icons.Outlined.Email,
                        tipoTeclado = KeyboardType.Email,
                        error = errores.email
                    )
                    CampoFecha(
                        etiqueta = "Fecha de nacimiento",
                        fecha = formulario.fechaNacimiento,
                        onFecha = viewModel::actualizarFechaNacimiento,
                        error = errores.fechaNacimiento,
                        hasta = Fechas.hoy()      // no deja elegir fechas futuras
                    )
                },
                derecha = {
                    CampoTexto(
                        etiqueta = "Nueva contraseña",
                        valor = formulario.nuevaPassword,
                        onValorChange = viewModel::actualizarNuevaPassword,
                        placeholder = "••••",
                        icono = Icons.Outlined.Lock,
                        esPassword = true,
                        error = errores.nuevaPassword
                    )
                    CampoTexto(
                        etiqueta = "Confirmar contraseña",
                        valor = formulario.confirmarPassword,
                        onValorChange = viewModel::actualizarConfirmarPassword,
                        placeholder = "••••",
                        icono = Icons.Outlined.Lock,
                        esPassword = true,
                        error = errores.confirmarPassword
                    )

                    MensajeError(mensajeError)
                    BotonAccion(
                        texto = "Cambiar contraseña",
                        cargando = cargando,
                        onClick = { viewModel.recuperar(onExito = onRecuperado) }
                    )
                    Spacer(Modifier.height(8.dp))
                }
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun RecuperarScreenPreview() {
    AppJuntaVecinosTheme { RecuperarScreen() }
}
