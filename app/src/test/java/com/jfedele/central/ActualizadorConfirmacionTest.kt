package com.jfedele.central

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf

/**
 * QA-10 (22/12/2026, emulador): cuando Android pide confirmar la instalación, la Central intentaba abrir esa pantalla
 * desde segundo plano y Android la bloqueaba («Background activity launch blocked»). Quedaba «Esperando que alguien
 * confirme la instalación en la pantalla de la Central» sin nada que tocar. Tiene que quedar un aviso para tocar y la
 * versión anotada para que la pantalla de la Central muestre «Instalar».
 */
@RunWith(AndroidJUnit4::class)
class ActualizadorConfirmacionTest {
    private val ctx: Context = ApplicationProvider.getApplicationContext()
    private val almacen get() = Almacen(ctx)
    private val avisos get() = shadowOf(ctx.getSystemService(NotificationManager::class.java))

    @After fun limpiar() { Actualizador.olvidarConfirmacion(ctx); almacen.actPendiente = null; almacen.actEstado = null }

    private fun resultado(estado: Int, confirmar: Intent? = null, mensaje: String? = null) =
        ResultadoInstalacion().onReceive(ctx, Intent().putExtra(PackageInstaller.EXTRA_STATUS, estado).apply {
            confirmar?.let { putExtra(Intent.EXTRA_INTENT, it) }
            mensaje?.let { putExtra(PackageInstaller.EXTRA_STATUS_MESSAGE, it) }
        })

    private val pantallaDeAndroid = Intent("android.content.pm.action.CONFIRM_INSTALL").setPackage("com.google.android.packageinstaller")

    @Test fun siAndroidPideConfirmacionQuedaUnAvisoParaTocarYLaVersionAnotada() {
        almacen.actPendiente = "1.7.3"
        val antes = Almacen.cambios.value
        resultado(PackageInstaller.STATUS_PENDING_USER_ACTION, pantallaDeAndroid)

        assertEquals("1.7.3", almacen.actEsperaConfirmacion)                 // la pantalla de la Central muestra «Instalar»
        assertTrue(Almacen.cambios.value > antes)                            // y se entera sin reabrirla
        assertEquals(Actualizador.ESTADO_ESPERA, almacen.actEstado)          // lo que ven el panel y Umbral
        assertNotNull(Actualizador.confirmacionPendiente)
        val aviso = avisos.getNotification(Actualizador.AVISO_CONFIRMAR)
        assertNotNull("tiene que quedar un aviso para tocar", aviso)
        assertNotNull("con grupo propio, para que Android no lo junte con «Central activa»", aviso.group)
        assertTrue(shadowOf(aviso).contentText.toString().contains("1.7.3"))
        // Tocar el aviso abre directamente la confirmación de Android (un toque en un aviso sí puede abrir pantallas).
        assertEquals("android.content.pm.action.CONFIRM_INSTALL", shadowOf(aviso.contentIntent).savedIntent.action)
    }

    @Test fun siAndroidNoDaLaPantallaElAvisoAbreLaCentral() {
        almacen.actPendiente = "1.7.3"
        resultado(PackageInstaller.STATUS_PENDING_USER_ACTION, confirmar = null)
        val abre = shadowOf(avisos.getNotification(Actualizador.AVISO_CONFIRMAR).contentIntent).savedIntent
        assertEquals(MainActivity::class.java.name, abre.component?.className)
        assertTrue(abre.getBooleanExtra(Actualizador.EXTRA_CONFIRMAR, false))
        assertEquals("1.7.3", almacen.actEsperaConfirmacion)
    }

    @Test fun desdeLaPantallaSeAbreLaConfirmacionGuardada() {
        almacen.actPendiente = "1.7.3"
        resultado(PackageInstaller.STATUS_PENDING_USER_ACTION, pantallaDeAndroid)
        val app = shadowOf(ctx as android.app.Application)
        while (app.nextStartedActivity != null) { /* lo que se intentó desde segundo plano no cuenta */ }
        Actualizador.confirmar(ctx)
        assertEquals("android.content.pm.action.CONFIRM_INSTALL", app.nextStartedActivity?.action)
    }

    @Test fun alInstalarseOFallarSeLimpiaTodo() {
        almacen.actPendiente = "1.7.3"
        resultado(PackageInstaller.STATUS_PENDING_USER_ACTION, pantallaDeAndroid)
        resultado(PackageInstaller.STATUS_SUCCESS)
        assertNull(almacen.actEsperaConfirmacion)
        assertNull(Actualizador.confirmacionPendiente)
        assertNull(avisos.getNotification(Actualizador.AVISO_CONFIRMAR))

        almacen.actPendiente = "1.7.3"
        resultado(PackageInstaller.STATUS_PENDING_USER_ACTION, pantallaDeAndroid)
        resultado(PackageInstaller.STATUS_FAILURE_ABORTED)
        assertNull(almacen.actEsperaConfirmacion)
        assertNull(avisos.getNotification(Actualizador.AVISO_CONFIRMAR))
        assertEquals(Actualizador.ESTADO_CANCELADA, almacen.actEstado)
        assertNull(almacen.actPendiente)

        resultado(PackageInstaller.STATUS_FAILURE, mensaje = "INSTALL_FAILED_INSUFFICIENT_STORAGE")
        assertEquals("No se pudo instalar: INSTALL_FAILED_INSUFFICIENT_STORAGE", almacen.actEstado)
    }
}
