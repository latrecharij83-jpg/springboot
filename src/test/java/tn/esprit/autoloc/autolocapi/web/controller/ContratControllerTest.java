package tn.esprit.autoloc.autolocapi.web.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.autoloc.autolocapi.domain.Contrat;
import tn.esprit.autoloc.autolocapi.exception.ResourceNotFoundException;
import tn.esprit.autoloc.autolocapi.service.IContratService;
import tn.esprit.autoloc.autolocapi.web.GlobalExceptionHandler;
import tn.esprit.autoloc.autolocapi.web.dto.ContratDTO;
import tn.esprit.autoloc.autolocapi.web.dto.ContratMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ContratControllerTest {

    private static final String BODY =
            "{\"dateSignature\":\"2025-01-01\",\"montantTotal\":100.5,\"valide\":true}";

    @Mock
    private IContratService service;

    @Mock
    private ContratMapper mapper;

    private MockMvc mvc;

    private final ContratDTO dto = ContratDTO.builder().id(1L).valide(true).build();

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new ContratController(service, mapper))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    @Test
    void findAll_retourne200() throws Exception {
        when(service.findAll()).thenReturn(List.of(new Contrat()));
        when(mapper.toDTOList(anyList())).thenReturn(List.of(dto));

        mvc.perform(get("/contrats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void findById_retourne200() throws Exception {
        when(service.findById(1L)).thenReturn(new Contrat());
        when(mapper.toDTO(any(Contrat.class))).thenReturn(dto);

        mvc.perform(get("/contrats/1")).andExpect(status().isOk());
    }

    @Test
    void findById_inexistant_retourne404() throws Exception {
        when(service.findById(99L)).thenThrow(new ResourceNotFoundException("Contrat", "99"));

        mvc.perform(get("/contrats/99")).andExpect(status().isNotFound());
    }

    @Test
    void create_retourne201() throws Exception {
        when(mapper.fromDTO(any(ContratDTO.class))).thenReturn(new Contrat());
        when(service.create(any(Contrat.class))).thenReturn(new Contrat());
        when(mapper.toDTO(any(Contrat.class))).thenReturn(dto);

        mvc.perform(post("/contrats").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated());
    }

    @Test
    void create_invalide_retourne400() throws Exception {
        mvc.perform(post("/contrats").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void update_retourne200() throws Exception {
        when(mapper.fromDTO(any(ContratDTO.class))).thenReturn(new Contrat());
        when(service.update(eq(1L), any(Contrat.class))).thenReturn(new Contrat());
        when(mapper.toDTO(any(Contrat.class))).thenReturn(dto);

        mvc.perform(put("/contrats/1").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk());
    }

    @Test
    void delete_retourne204() throws Exception {
        mvc.perform(delete("/contrats/1")).andExpect(status().isNoContent());

        verify(service).deleteById(1L);
    }
}