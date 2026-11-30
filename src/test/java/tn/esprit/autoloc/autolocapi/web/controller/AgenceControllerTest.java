package tn.esprit.autoloc.autolocapi.web.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.autoloc.autolocapi.calcul.VehiculeOffre;
import tn.esprit.autoloc.autolocapi.domain.Agence;
import tn.esprit.autoloc.autolocapi.exception.ResourceNotFoundException;
import tn.esprit.autoloc.autolocapi.service.IAgenceService;
import tn.esprit.autoloc.autolocapi.web.GlobalExceptionHandler;
import tn.esprit.autoloc.autolocapi.web.dto.AgenceDTO;
import tn.esprit.autoloc.autolocapi.web.dto.AgenceMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AgenceControllerTest {

    private static final String BODY =
            "{\"nom\":\"Agence\",\"ville\":\"Tunis\",\"adresse\":\"Rue 1\",\"telephone\":\"12345678\"}";

    @Mock
    private IAgenceService service;

    @Mock
    private AgenceMapper mapper;

    private MockMvc mvc;

    private final AgenceDTO dto = AgenceDTO.builder().id(1L).nom("Agence").build();

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new AgenceController(service, mapper))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    @Test
    void findAll_retourne200() throws Exception {
        when(service.findAll()).thenReturn(List.of(new Agence()));
        when(mapper.toDTOList(anyList())).thenReturn(List.of(dto));

        mvc.perform(get("/agences"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").value("Agence"));
    }

    @Test
    void findById_retourne200() throws Exception {
        when(service.findById(1L)).thenReturn(new Agence());
        when(mapper.toDTO(any(Agence.class))).thenReturn(dto);

        mvc.perform(get("/agences/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void findById_inexistant_retourne404() throws Exception {
        when(service.findById(99L)).thenThrow(new ResourceNotFoundException("Agence", "99"));

        mvc.perform(get("/agences/99")).andExpect(status().isNotFound());
    }

    @Test
    void create_retourne201() throws Exception {
        when(mapper.fromDTO(any(AgenceDTO.class))).thenReturn(new Agence());
        when(service.create(any(Agence.class))).thenReturn(new Agence());
        when(mapper.toDTO(any(Agence.class))).thenReturn(dto);

        mvc.perform(post("/agences").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated());
    }

    @Test
    void create_donneesInvalides_retourne400() throws Exception {
        mvc.perform(post("/agences").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void update_retourne200() throws Exception {
        when(mapper.fromDTO(any(AgenceDTO.class))).thenReturn(new Agence());
        when(service.update(eq(1L), any(Agence.class))).thenReturn(new Agence());
        when(mapper.toDTO(any(Agence.class))).thenReturn(dto);

        mvc.perform(put("/agences/1").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk());
    }

    @Test
    void delete_retourne204() throws Exception {
        mvc.perform(delete("/agences/1")).andExpect(status().isNoContent());

        verify(service).deleteById(1L);
    }

    @Test
    void simuler_retourneLeRapport() throws Exception {
        when(service.simuler(1L, 5, VehiculeOffre.WEEKEND)).thenReturn("RAPPORT");

        mvc.perform(get("/agences/1/simuler").param("nombreJours", "5").param("offre", "WEEKEND"))
                .andExpect(status().isOk())
                .andExpect(content().string("RAPPORT"));
    }

    @Test
    void ajouterEmployes_retourne200() throws Exception {
        when(service.ajouterEmployes(eq(1L), anyList())).thenReturn(new Agence());
        when(mapper.toDTO(any(Agence.class))).thenReturn(dto);

        mvc.perform(post("/agences/1/employes").contentType(MediaType.APPLICATION_JSON)
                        .content("[{\"nom\":\"Sami\",\"prenom\":\"Ben\"}]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }
}