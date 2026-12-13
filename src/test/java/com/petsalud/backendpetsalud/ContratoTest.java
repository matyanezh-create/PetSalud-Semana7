package com.petsalud.backendpetsalud;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.ActiveProfiles;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@org.springframework.test.context.TestExecutionListeners(org.springframework.test.context.support.DependencyInjectionTestExecutionListener.class)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class ContratoTest {
    @Autowired MockMvc mvc;

    @Test void editarPerfilConservaCredenciales() throws Exception {
        mvc.perform(put("/api/usuarios/1").with(httpBasic("ana@example.test","Demo-2026!")).with(csrf())
                .contentType("application/json").content("{\"nombre\":\"Ana\"}")).andExpect(status().isOk());
        mvc.perform(get("/api/usuarios/1").with(httpBasic("ana@example.test","Demo-2026!")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.rol").value("CLIENTE"));
    }


    @Test void controlesDeAcceso() throws Exception {
        mvc.perform(get("/api/citas")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/citas").with(user("ana"))).andExpect(status().isForbidden());
    }

    @Test void navegacion() throws Exception {
        for (String grupo : "citas ventas expedientes productos mascotas recompensas notificaciones usuarios".split(" ")) {
            String ruta = "/api/" + grupo;
            mvc.perform(get(ruta).with(httpBasic("ana@example.test","Demo-2026!")))
                .andExpect(status().isOk()).andExpect(jsonPath("$._embedded."+grupo+"[0]._links.self.href").value("http://localhost"+ruta+"/1"));
            mvc.perform(get(ruta+"/1").with(user("ana"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.password").doesNotExist()).andExpect(jsonPath("$._links.coleccion.href").value("http://localhost"+ruta));
            mvc.perform(get(ruta+"/9999").with(user("ana"))).andExpect(status().isNotFound());
        }
    }

    @Test void contrato() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
            .andExpect(jsonPath("$.paths['/api/citas'].post.responses['201']").exists())
            .andExpect(jsonPath("$.paths['/api/ventas'].get.responses['200'].content['application/hal+json'].example._links.self.href").exists());
    }

    @Test void fechaInvalida() throws Exception {
        mvc.perform(post("/api/citas").with(user("ana")).with(csrf())
             .param("mascotaId","1").param("veterinarioId","2").param("fechaHora","ayer").param("motivo","Control"))
             .andExpect(status().isBadRequest());
    }
}


