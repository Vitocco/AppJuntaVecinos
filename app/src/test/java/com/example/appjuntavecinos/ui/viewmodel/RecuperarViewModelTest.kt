package com.example.appjuntavecinos.ui.viewmodel

import com.example.appjuntavecinos.apoyo.ReglaCorrutinas
import com.example.appjuntavecinos.data.remote.Resultado
import com.example.appjuntavecinos.data.remote.dto.MensajeResponse
import com.example.appjuntavecinos.data.remote.dto.RecuperarRequest
import com.example.appjuntavecinos.data.repository.AuthRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class RecuperarViewModelTest {

    @get:Rule
    val corrutinas = ReglaCorrutinas()

    private val repositorio = mockk<AuthRepository>()

    private fun crear() = RecuperarViewModel(repositorio) { it.contains("@") && it.contains(".") }

    private fun RecuperarViewModel.llenarValido() {
        actualizarEmail(" camila@zaror.cl ")
        actualizarFechaNacimiento(LocalDate.of(1995, 11, 2))
        actualizarNuevaPassword("abcd")
        actualizarConfirmarPassword("abcd")
    }

    @Test
    fun `datos validos envian la solicitud y avisan el exito`() = runTest {
        // Preparar
        val enviada = slot<RecuperarRequest>()
        coEvery { repositorio.recuperar(capture(enviada)) } returns
            Resultado.Exito(MensajeResponse("Contraseña actualizada correctamente"))
        val vm = crear()
        vm.llenarValido()
        var mensajeExito: String? = null

        // Ejecutar
        vm.recuperar { mensajeExito = it }
        advanceUntilIdle()

        // Verificar
        assertEquals("¡Contraseña actualizada! Ya puedes iniciar sesión", mensajeExito)
        assertEquals(RecuperarRequest("camila@zaror.cl", "1995-11-02", "abcd"), enviada.captured)
        assertNull(vm.mensajeError.value)
        assertFalse(vm.cargando.value)
    }

    @Test
    fun `datos que no coinciden muestran el mensaje del backend`() = runTest {
        // Preparar
        coEvery { repositorio.recuperar(any()) } returns
            Resultado.Error("Los datos no coinciden con una cuenta registrada", 400)
        val vm = crear()
        vm.llenarValido()
        var exito = false

        // Ejecutar
        vm.recuperar { exito = true }
        advanceUntilIdle()

        // Verificar
        assertFalse(exito)
        assertEquals("Los datos no coinciden con una cuenta registrada", vm.mensajeError.value)
        assertFalse(vm.cargando.value)
    }

    @Test
    fun `formulario invalido marca los errores y no llama al repositorio`() = runTest {
        // Preparar
        val vm = crear()
        vm.actualizarEmail("camila")
        vm.actualizarNuevaPassword("12")
        vm.actualizarConfirmarPassword("21")

        // Ejecutar
        vm.recuperar { }
        advanceUntilIdle()

        // Verificar
        val e = vm.errores.value
        assertEquals("Formato inválido. Ej: nombre@correo.com", e.email)
        assertEquals("Debe seleccionar una fecha", e.fechaNacimiento)
        assertEquals("Debe tener al menos 4 caracteres", e.nuevaPassword)
        assertEquals("Las contraseñas no coinciden", e.confirmarPassword)
        assertTrue(vm.mensajeError.value == null)
        coVerify(exactly = 0) { repositorio.recuperar(any()) }
    }
}
