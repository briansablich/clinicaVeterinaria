package com.clinicaveterinaria.clinicaveterinaria;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.clinicaveterinaria.clinicaveterinaria.repository.IDuenioRepository;
import com.clinicaveterinaria.clinicaveterinaria.repository.IMascotaRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    IDuenioRepository duenioRepo;

    @Autowired
    IMascotaRepository mascotaRepo;

    @BeforeEach
    void limpiar() {
        mascotaRepo.deleteAll();
        duenioRepo.deleteAll();
    }

    private long crearDuenio(String dni, String nombre) throws Exception {
        String json = """
                {"dni":"%s","nombre":"%s","apellido":"Prueba","celular":"11 5555-0000"}
                """.formatted(dni, nombre);
        String body = mvc.perform(post("/api/duenios").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private long crearMascota(long idDuenio, String nombre, String raza) throws Exception {
        String json = """
                {"nombre":"%s","especie":"Perro","raza":"%s","color":"Negro","idDuenio":%d}
                """.formatted(nombre, raza, idDuenio);
        String body = mvc.perform(post("/api/mascotas").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    @Test
    void creaDuenioYMascotaYLosDevuelveRelacionados() throws Exception {
        long idDuenio = crearDuenio("30111222", "Ana");
        long idMascota = crearMascota(idDuenio, "Luna", "Golden Retriever");

        mvc.perform(get("/api/mascotas/{id}", idMascota))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Luna"))
                .andExpect(jsonPath("$.duenio.nombre").value("Ana"));

        mvc.perform(get("/api/duenios/{id}", idDuenio))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mascotas", hasSize(1)));
    }

    @Test
    void rechazaDatosInvalidosConDetallePorCampo() throws Exception {
        String json = """
                {"dni":"12.345","nombre":"","apellido":"Prueba","celular":"11 5555-0000"}
                """;
        mvc.perform(post("/api/duenios").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.dni").exists())
                .andExpect(jsonPath("$.errores.nombre").exists());
    }

    @Test
    void devuelve404SiNoExiste() throws Exception {
        mvc.perform(get("/api/mascotas/{id}", 999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No existe una mascota con id 999"));
    }

    @Test
    void noPermiteDniDuplicado() throws Exception {
        crearDuenio("30111222", "Ana");
        String json = """
                {"dni":"30111222","nombre":"Otra","apellido":"Persona","celular":"11 5555-0001"}
                """;
        mvc.perform(post("/api/duenios").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isConflict());
    }

    @Test
    void noEliminaDuenioConMascotas() throws Exception {
        long idDuenio = crearDuenio("30111222", "Ana");
        long idMascota = crearMascota(idDuenio, "Luna", "Golden Retriever");

        mvc.perform(delete("/api/duenios/{id}", idDuenio)).andExpect(status().isConflict());

        mvc.perform(delete("/api/mascotas/{id}", idMascota)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/duenios/{id}", idDuenio)).andExpect(status().isNoContent());
    }

    @Test
    void filtraPorRazaSinDistinguirMayusculas() throws Exception {
        long idDuenio = crearDuenio("30111222", "Ana");
        crearMascota(idDuenio, "Luna", "Golden Retriever");
        crearMascota(idDuenio, "Toby", "Beagle");

        mvc.perform(get("/api/mascotas").param("raza", "GOLDEN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nombre").value("Luna"));
    }

    @Test
    void actualizaMascotaYPermiteCambiarDeDuenio() throws Exception {
        long ana = crearDuenio("30111222", "Ana");
        long beto = crearDuenio("30111333", "Beto");
        long idMascota = crearMascota(ana, "Luna", "Golden Retriever");

        String json = """
                {"nombre":"Luna","especie":"Perro","raza":"Golden Retriever","color":"Dorado","idDuenio":%d}
                """.formatted(beto);
        mvc.perform(put("/api/mascotas/{id}", idMascota).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.color").value("Dorado"))
                .andExpect(jsonPath("$.duenio.nombre").value("Beto"));
    }

    @Test
    void respetaElLimiteDeRegistrosDeLaDemo() throws Exception {
        crearDuenio("30000001", "Uno");
        crearDuenio("30000002", "Dos");
        crearDuenio("30000003", "Tres");
        String json = """
                {"dni":"30000004","nombre":"Cuatro","apellido":"Prueba","celular":"11 5555-0004"}
                """;
        mvc.perform(post("/api/duenios").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Límite de la demo"));
    }

    @Test
    void ordenaLosDueniosAlfabeticamenteEnEspanol() throws Exception {
        String json = """
                {"dni":"%s","nombre":"X","apellido":"%s","celular":"11 5555-0000"}
                """;
        mvc.perform(post("/api/duenios").contentType(MediaType.APPLICATION_JSON).content(json.formatted("30000001", "Zapata")));
        mvc.perform(post("/api/duenios").contentType(MediaType.APPLICATION_JSON).content(json.formatted("30000002", "Álvarez")));
        mvc.perform(post("/api/duenios").contentType(MediaType.APPLICATION_JSON).content(json.formatted("30000003", "Benítez")));

        mvc.perform(get("/api/duenios"))
                .andExpect(jsonPath("$[0].apellido").value("Álvarez"))
                .andExpect(jsonPath("$[1].apellido").value("Benítez"))
                .andExpect(jsonPath("$[2].apellido").value("Zapata"));
    }
}
