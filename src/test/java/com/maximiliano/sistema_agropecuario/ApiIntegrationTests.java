package com.maximiliano.sistema_agropecuario;

import com.maximiliano.sistema_agropecuario.auth.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.*;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;
import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test") @Transactional
class ApiIntegrationTests extends ConfiguracionAutenticacionTest {
    @Autowired MockMvc mvc;
    @Autowired JsonMapper json;
    @Autowired UsuarioRepository usuarios;
    @Autowired PasswordEncoder passwords;
    private static final AtomicInteger IPS = new AtomicInteger();
    private static final String PASSWORD = PASSWORD_TEST;

    private MockHttpSession login(String email) throws Exception {
        return (MockHttpSession) mvc.perform(post("/api/auth/login").with(csrf())
                .with(r -> { r.setRemoteAddr("192.0.2." + IPS.incrementAndGet()); return r; })
                .param("email", email).param("password", PASSWORD))
                .andExpect(status().isOk()).andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andReturn().getRequest().getSession(false);
    }
    private MockHttpSession admin() throws Exception { return login("admin@agro.test"); }
    private ResultActions postJson(String path, Object body, MockHttpSession session) throws Exception {
        var request = post(path).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body));
        if (session != null) request.session(session);
        return mvc.perform(request);
    }
    private Map<String, String> datos(String email) {
        return Map.of("nombre", "Juan", "apellido", "Pérez", "email", email, "password", PASSWORD);
    }
    private long crearUsuario(MockHttpSession admin, String email, RolUsuario rol) throws Exception {
        String response = postJson("/api/usuarios", Map.of("datos", datos(email), "rol", rol), admin)
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return json.readTree(response).get("id").asLong();
    }

    @Test void requiereSesionYCcsrf() throws Exception {
        mvc.perform(get("/api/dashboard")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/empleados")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/csrf")).andExpect(status().isOk()).andExpect(jsonPath("$.token").isNotEmpty());
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(datos("nuevo@agro.test"))))
                .andExpect(status().isForbidden());
    }

    @Test void aceptaLosOrigenesLocalesYRechazaOrigenesNoAutorizados() throws Exception {
        for (String origin : java.util.List.of("http://localhost:5173", "http://127.0.0.1:5173")) {
            mvc.perform(post("/api/auth/login").with(csrf()).header("Origin", origin)
                    .with(r -> { r.setRemoteAddr("192.0.2." + IPS.incrementAndGet()); return r; })
                    .param("email", "admin@agro.test").param("password", PASSWORD))
                    .andExpect(status().isOk()).andExpect(header().string("Access-Control-Allow-Origin", origin));
        }
        mvc.perform(post("/api/auth/login").with(csrf()).header("Origin", "https://no-autorizado.example")
                .param("email", "admin@agro.test").param("password", PASSWORD)).andExpect(status().isForbidden());
    }

    @Test void registroPublicoEsPeonPendienteYNoPermiteEscalar() throws Exception {
        var datos = new java.util.HashMap<String, Object>(datos("NUEVO@agro.test"));
        datos.put("rol", "ADMINISTRADOR"); datos.put("activo", true);
        postJson("/api/auth/registro", datos, null).andExpect(status().isCreated());
        Usuario usuario = usuarios.findByEmail("nuevo@agro.test").orElseThrow();
        assertThat(usuario.getRol()).isEqualTo(RolUsuario.PEON);
        assertThat(usuario.isActivo()).isFalse();
        assertThat(passwords.matches(PASSWORD, usuario.getPasswordHash())).isTrue();
        assertThat(usuario.getPasswordHash()).isNotEqualTo(PASSWORD);
        mvc.perform(post("/api/auth/login").with(csrf()).param("email", usuario.getEmail()).param("password", PASSWORD))
                .andExpect(status().isUnauthorized());
        postJson("/api/auth/registro", datos("nuevo@agro.test"), null).andExpect(status().isConflict());
    }

    @Test void validaRegistroYPasswordEnBytes() throws Exception {
        postJson("/api/auth/registro", Map.of("nombre", "", "apellido", "Pérez", "email", "invalido", "password", "corta"), null)
                .andExpect(status().isBadRequest());
        postJson("/api/auth/registro", Map.of("nombre", "Juan", "apellido", "Pérez", "email", "unicode@agro.test", "password", "á".repeat(40)), null)
                .andExpect(status().isBadRequest());
    }

    @Test void administradorCreaCuentasYPeonTienePermisosLimitados() throws Exception {
        MockHttpSession admin = admin();
        crearUsuario(admin, "peon@agro.test", RolUsuario.PEON);
        crearUsuario(admin, "otro-admin@agro.test", RolUsuario.ADMINISTRADOR);
        MockHttpSession peon = login("peon@agro.test");
        mvc.perform(get("/api/dashboard").session(peon)).andExpect(status().isOk())
                .andExpect(jsonPath("$.resumen.usuariosPendientes").isEmpty());
        mvc.perform(get("/api/usuarios").session(peon)).andExpect(status().isForbidden());
        postJson("/api/usuarios", Map.of("datos", datos("intruso@agro.test"), "rol", "ADMINISTRADOR"), peon)
                .andExpect(status().isForbidden());
        postJson("/api/potreros", Map.of("nombre", "Sur", "superficieHa", 10, "capacidad", 20), peon)
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/animales").session(peon)).andExpect(status().isOk());
    }

    @Test void aprobarDesactivarYRevocarSesion() throws Exception {
        MockHttpSession admin = admin();
        postJson("/api/auth/registro", datos("pendiente@agro.test"), null).andExpect(status().isCreated());
        Long id = usuarios.findByEmail("pendiente@agro.test").orElseThrow().getId();
        mvc.perform(patch("/api/usuarios/{id}/estado", id).session(admin).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{\"activo\":true}"))
                .andExpect(status().isOk());
        MockHttpSession peon = login("pendiente@agro.test");
        mvc.perform(patch("/api/usuarios/{id}/estado", id).session(admin).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{\"activo\":false}"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/auth/me").session(peon)).andExpect(status().isUnauthorized());
    }

    @Test void noPermiteDesactivarCuentaPropiaNiGestionarlaPorEmpleado() throws Exception {
        MockHttpSession admin = admin();
        Usuario usuario = usuarios.findByEmail("admin@agro.test").orElseThrow();
        mvc.perform(patch("/api/usuarios/{id}/estado", usuario.getId()).session(admin).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"activo\":false}")).andExpect(status().isBadRequest());
        mvc.perform(patch("/api/empleados/{id}/estado", usuario.getEmpleado().getId()).session(admin).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"activo\":false}")).andExpect(status().isBadRequest());
    }

    @Test void logoutInvalidaSesion() throws Exception {
        MockHttpSession admin = admin();
        mvc.perform(post("/api/auth/logout").session(admin).with(csrf())).andExpect(status().isNoContent());
        assertThat(admin.isInvalid()).isTrue();
        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
    }

    @Test void cambiarPasswordRevocaOtrasSesiones() throws Exception {
        MockHttpSession admin = admin(), otra = admin();
        postJson("/api/auth/password", Map.of("actual", PASSWORD, "nueva", "NuevaClaveSegura456!"), admin)
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/auth/me").session(otra)).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/login").with(csrf()).param("email", "admin@agro.test").param("password", PASSWORD))
                .andExpect(status().isUnauthorized());
    }

    @Test void dashboardVacioNoInventaDatos() throws Exception {
        mvc.perform(get("/api/dashboard").session(admin())).andExpect(status().isOk())
                .andExpect(jsonPath("$.resumen.totalAnimales").value(0))
                .andExpect(jsonPath("$.resumen.pesoPromedio").value(0))
                .andExpect(jsonPath("$.actividad.length()").value(6))
                .andExpect(jsonPath("$.alertas").isEmpty());
    }

    @Test void limitaLosIntentosDeLogin() throws Exception {
        for (int i = 0; i < 10; i++) {
            mvc.perform(post("/api/auth/login").with(csrf())
                    .with(request -> { request.setRemoteAddr("198.51.100.1"); return request; })
                    .param("email", "desconocido@agro.test").param("password", "incorrecta"))
                    .andExpect(status().isUnauthorized());
        }
        mvc.perform(post("/api/auth/login").with(csrf())
                .with(request -> { request.setRemoteAddr("198.51.100.1"); return request; })
                .param("email", "desconocido@agro.test").param("password", "incorrecta"))
                .andExpect(status().isTooManyRequests()).andExpect(header().string("Retry-After", "60"));
    }

    @Test void validaEspecieIdentificadorUnicoYPotreroOpcional() throws Exception {
        MockHttpSession admin = admin();
        long raza = crear(admin, "/api/razas", Map.of("nombre", "Criollo", "especie", "EQUINO"));
        postJson("/api/animales/bovinos", Map.of("identificador", "B-001", "fechaNacimiento", "2024-01-01", "sexo", "HEMBRA",
                "razaId", raza, "categoriaBovino", "VACA", "aptitudBovino", "CARNE"), admin).andExpect(status().isBadRequest());
        long equino = crear(admin, "/api/animales/equinos", Map.of("identificador", " E-001 ", "fechaNacimiento", "2024-01-01", "sexo", "MACHO", "razaId", raza, "pelaje", "Zaino"));
        mvc.perform(get("/api/animales/equinos/{id}", equino).session(admin)).andExpect(status().isOk())
                .andExpect(jsonPath("$.identificador").value("E-001")).andExpect(jsonPath("$.pelaje").value("Zaino"))
                .andExpect(jsonPath("$.potrero").isEmpty());
        postJson("/api/animales/equinos", Map.of("identificador", "E-001", "fechaNacimiento", "2024-01-01", "sexo", "MACHO", "razaId", raza), admin)
                .andExpect(status().isConflict());
        postJson("/api/animales/equinos", Map.of("identificador", "E-002", "fechaNacimiento", "2024-01-01", "sexo", "MACHO", "razaId", raza, "peso", -3), admin)
                .andExpect(status().isBadRequest());
    }

    private long crear(MockHttpSession session, String path, Object body) throws Exception {
        return json.readTree(postJson(path, body, session).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString()).get("id").asLong();
    }

    @Test void flujoGanaderoYEstadisticasReales() throws Exception {
        MockHttpSession admin = admin();
        crearUsuario(admin, "operador@agro.test", RolUsuario.PEON);
        MockHttpSession peon = login("operador@agro.test");
        long raza = crear(admin, "/api/razas", Map.of("nombre", "Angus", "especie", "BOVINO"));
        long potrero = crear(admin, "/api/potreros", Map.of("nombre", "Norte", "superficieHa", 25, "capacidad", 50));
        long vet = crear(admin, "/api/empleados", Map.of("nombre", "Ana", "apellido", "López", "rolEmpleado", "VETERINARIO"));
        long insumo = crear(admin, "/api/insumos", Map.of("nombre", "Vacuna", "tipoInsumo", "VACUNA", "unidadMedida", "dosis"));
        long madre = crear(admin, "/api/animales/bovinos", Map.of("identificador", "A-001", "fechaNacimiento", "2024-01-01", "sexo", "HEMBRA",
                "peso", 400, "razaId", raza, "potreroId", potrero, "categoriaBovino", "VACA", "aptitudBovino", "CARNE"));
        mvc.perform(get("/api/animales/{id}", madre).session(peon)).andExpect(status().isOk())
                .andExpect(jsonPath("$.estadoAnimal").value("ACTIVO")).andExpect(jsonPath("$.raza.nombre").value("Angus"));
        long sanitario = crear(peon, "/api/sanidad", Map.of("animalId", madre, "tipoSanitario", "VACUNA", "fecha", LocalDate.now().minusDays(20).toString(),
                "proximaDosis", LocalDate.now().minusDays(1).toString(), "empleadoId", vet, "insumoId", insumo));
        mvc.perform(get("/api/sanidad/{id}", sanitario).session(peon)).andExpect(status().isOk())
                .andExpect(jsonPath("$.empleado.rolEmpleado").value("VETERINARIO"))
                .andExpect(jsonPath("$.insumo.tipoInsumo").value("VACUNA"));
        long servicio = crear(peon, "/api/reproduccion", Map.of("madreId", madre, "fechaServicio", LocalDate.now().minusDays(60).toString(),
                "tipoServicio", "INSEMINACION_ARTIFICIAL", "fechaPartoEstimada", LocalDate.now().plusDays(10).toString()));
        mvc.perform(patch("/api/reproduccion/{id}/resultado", servicio).session(peon).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"resultado\":\"PRENIADA\"}")).andExpect(status().isOk()).andExpect(jsonPath("$.resultadoReproductivo").value("PRENIADA"));
        mvc.perform(get("/api/reproduccion").param("madreId", Long.toString(madre)).session(peon))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/dashboard").session(admin)).andExpect(status().isOk())
                .andExpect(jsonPath("$.resumen.animalesActivos").value(1))
                .andExpect(jsonPath("$.resumen.dosisVencidas").value(1))
                .andExpect(jsonPath("$.resumen.partosProximos").value(1))
                .andExpect(jsonPath("$.ocupacion[0].animales").value(1));
        // Una nueva aplicación resuelve la alerta anterior.
        crear(peon, "/api/sanidad", Map.of("animalId", madre, "tipoSanitario", "VACUNA", "fecha", LocalDate.now().toString(), "empleadoId", vet, "insumoId", insumo));
        mvc.perform(get("/api/dashboard").session(admin)).andExpect(status().isOk()).andExpect(jsonPath("$.resumen.dosisVencidas").value(0));
        mvc.perform(delete("/api/sanidad/{id}", sanitario).session(peon).with(csrf())).andExpect(status().isForbidden());
    }
}
