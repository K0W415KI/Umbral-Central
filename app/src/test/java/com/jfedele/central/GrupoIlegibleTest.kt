package com.jfedele.central

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/**
 * M4 del informe de QA: un grupo guardado ilegible (una escritura cortada) dejaba la casa «vacía» y el primero que
 * llegaba por Tailscale pasaba a administrar, pisando el original. Ver [Grupo.ilegible].
 */
@RunWith(AndroidJUnit4::class)
class GrupoIlegibleTest {
    @Test fun grupoIlegibleNoDejaLaCasaAbierta() {
        val c = CasaDePrueba()
        try {
            val (admin, _, _) = c.primerAdmin()
            val original = c.guardaGrupo.grupo!!
            val cortado = original.dropLast(5)                                // se cortó la escritura
            c.guardaGrupo.grupo = cortado
            val r = c.deApp("/api/v1/vincular", JSONObject().put("dispositivo", "Intruso").put("usuario", "intruso").put("contrasena", "clave-del-intruso"))
            // Antes: vincular=201 (el intruso quedaba como admin) y la clave del admin anterior daba 401.
            assertNotEquals(201, r.codigo)
            assertEquals(503, r.codigo)
            assertEquals("grupo_ilegible", r.error)
            c.relojServidor.avanzar(61_000)
            // Con el grupo ilegible no hay cómo reconocer la clave del administrador: lo más seguro es que no entre
            // nadie (tampoco él) y no perder datos. Se le dice el motivo (503), no «clave» (401): con 401 Umbral
            // mostraba «la Central ya no reconoce este celular. Volvé a vincularlo» (QA-9), que es falso.
            val conSuClave = c.pedir("GET", "/api/v1/grupo", admin)
            assertEquals(503, conSuClave.codigo)
            assertEquals("grupo_ilegible", conSuClave.error)
            // Y no cuenta como intento fallido: un celular de la casa que insiste no queda bloqueado.
            repeat(12) { assertEquals(503, c.pedir("GET", "/api/v1/grupo", admin).codigo) }
            // Tampoco se entra con usuario, ni al panel; también con su motivo.
            val entrar = c.deApp("/api/v1/entrar", JSONObject().put("usuario", "juan").put("contrasena", "una-clave-larga-1").put("dispositivo", "X"))
            assertEquals(503, entrar.codigo)
            assertEquals("grupo_ilegible", entrar.error)
            c.relojServidor.avanzar(61_000)
            assertEquals(503, c.pedir("POST", "/api/v1/sesion", cuerpo = JSONObject().put("usuario", "juan").put("contrasena", "una-clave-larga-1").toString()).codigo)
            // El original no se pisó y quedó una copia aparte.
            assertEquals(cortado, c.guardaGrupo.grupo)
            assertEquals(cortado, c.guardaGrupo.grupoIlegible)
            // El aviso para el panel (con la clave de administración del QR).
            val info = c.pedir("GET", "/api/v1/admin/central", c.claveAdmin)
            assertEquals(200, info.codigo)
            assertTrue(info.json.getBoolean("grupoIlegible"))
            // Con el código de la Central tampoco se crea una cuenta de panel nueva.
            assertEquals(503, c.pedir("POST", "/api/v1/admin/usuario", c.claveAdmin, JSONObject().put("usuario", "otro").put("contrasena", "otra-clave-larga-3").toString()).codigo)

            // Si el grupo vuelve a poder leerse, todo sigue como antes.
            c.guardaGrupo.grupo = original
            assertEquals(200, c.pedir("GET", "/api/v1/grupo", admin).codigo)
            assertFalse(c.pedir("GET", "/api/v1/admin/central", c.claveAdmin).json.getBoolean("grupoIlegible"))
        } finally { c.cerrar() }
    }
}
