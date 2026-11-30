package tn.esprit.autoloc.autolocapi.web.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.autoloc.autolocapi.domain.Employe;
import tn.esprit.autoloc.autolocapi.exception.ResourceNotFoundException;
import tn.esprit.autoloc.autolocapi.service.IEmployeService;
import tn.esprit.autoloc.autolocapi.web.GlobalExceptionHandler;
import tn.esprit.autoloc.autolocapi.web.dto.EmployeDTO;
import tn.esprit.autoloc.autolocapi.web.dto.EmployeMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class EmployeControllerTest {

    private static final String BODY = "{\"nom\":\"Sami\",\"prenom\":\"Ben\"}";

    @Mock
    private IEmployeService service;

    @Mock
    private EmployeMapper mapper;

    private MockMvc mvc;

    private final EmployeDTO dto = EmployeDTO.builder().id(1L).nom("Sami").build();

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new EmployeController(service, mapper))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    @Test
    void findAll_retourne200() throws Exception {
        when(service.findAll()).thenReturn(List.of(new Employe()));
        when(mapper.toDTOList(anyList())).thenReturn(List.of(dto));

        mvc.perform(get("/employes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").value("Sami"));
    }

    @Test
    void findById_retourne200() throws Exception {
        when(service.findById(1L)).thenReturn(new Employe());
        when(mapper.toDTO(any(Employe.class))).thenReturn(dto);

        mvc.perform(get("/employes/1")).andExpect(status().isOk());
    }

    @Test
    void findById_inexistant_retourne404() throws Exception {
        when(service.findById(99L)).thenThrow(new ResourceNotFoundException("Employe", "99"));

        mvc.perform(get("/employes/99")).andExpect(status().isNotFound());
    }

    @Test
    void create_retourne201() throws Exception {
        when(mapper.fromDTO(any(EmployeDTO.class))).thenReturn(new Employe());
        when(service.create(any(Employe.class))).thenReturn(new Employe());
        when(mapper.toDTO(any(Employe.class))).thenReturn(dto);

        mvc.perform(post("/employes").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated());
    }

    @Test
    void create_invalide_retourne400() throws Exception {
        mvc.perform(post("/employes").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void update_retourne200() throws Exception {
        when(mapper.fromDTO(any(EmployeDTO.class))).thenReturn(new Employe());
        when(service.update(eq(1L), any(Employe.class))).thenReturn(new Employe());
        when(mapper.toDTO(any(Employe.class))).thenReturn(dto);

        mvc.perform(put("/employes/1").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk());
    }

    @Test
    void delete_retourne204() throws Exception {
        mvc.perform(delete("/employes/1")).andExpect(status().isNoContent());

        verify(service).deleteById(1L);
    }
}