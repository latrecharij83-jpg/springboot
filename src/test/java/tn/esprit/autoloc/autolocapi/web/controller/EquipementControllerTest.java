package tn.esprit.autoloc.autolocapi.web.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.autoloc.autolocapi.domain.Equipement;
import tn.esprit.autoloc.autolocapi.exception.ResourceNotFoundException;
import tn.esprit.autoloc.autolocapi.service.IEquipementService;
import tn.esprit.autoloc.autolocapi.web.GlobalExceptionHandler;
import tn.esprit.autoloc.autolocapi.web.dto.EquipementDTO;
import tn.esprit.autoloc.autolocapi.web.dto.EquipementMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class EquipementControllerTest {

    private static final String BODY = "{\"libelle\":\"GPS\"}";

    @Mock
    private IEquipementService service;

    @Mock
    private EquipementMapper mapper;

    private MockMvc mvc;

    private final EquipementDTO dto = EquipementDTO.builder().id(1L).libelle("GPS").build();

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new EquipementController(service, mapper))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    @Test
    void findAll_retourne200() throws Exception {
        when(service.findAll()).thenReturn(List.of(new Equipement()));
        when(mapper.toDTOList(anyList())).thenReturn(List.of(dto));

        mvc.perform(get("/equipements"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].libelle").value("GPS"));
    }

    @Test
    void findById_retourne200() throws Exception {
        when(service.findById(1L)).thenReturn(new Equipement());
        when(mapper.toDTO(any(Equipement.class))).thenReturn(dto);

        mvc.perform(get("/equipements/1")).andExpect(status().isOk());
    }

    @Test
    void findById_inexistant_retourne404() throws Exception {
        when(service.findById(99L)).thenThrow(new ResourceNotFoundException("Equipement", "99"));

        mvc.perform(get("/equipements/99")).andExpect(status().isNotFound());
    }

    @Test
    void create_retourne201() throws Exception {
        when(mapper.fromDTO(any(EquipementDTO.class))).thenReturn(new Equipement());
        when(service.create(any(Equipement.class))).thenReturn(new Equipement());
        when(mapper.toDTO(any(Equipement.class))).thenReturn(dto);

        mvc.perform(post("/equipements").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated());
    }

    @Test
    void create_invalide_retourne400() throws Exception {
        mvc.perform(post("/equipements").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void update_retourne200() throws Exception {
        when(mapper.fromDTO(any(EquipementDTO.class))).thenReturn(new Equipement());
        when(service.update(eq(1L), any(Equipement.class))).thenReturn(new Equipement());
        when(mapper.toDTO(any(Equipement.class))).thenReturn(dto);

        mvc.perform(put("/equipements/1").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk());
    }

    @Test
    void delete_retourne204() throws Exception {
        mvc.perform(delete("/equipements/1")).andExpect(status().isNoContent());

        verify(service).deleteById(1L);
    }
}