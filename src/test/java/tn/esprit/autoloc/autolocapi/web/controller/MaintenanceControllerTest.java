package tn.esprit.autoloc.autolocapi.web.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.autoloc.autolocapi.domain.Maintenance;
import tn.esprit.autoloc.autolocapi.exception.ResourceNotFoundException;
import tn.esprit.autoloc.autolocapi.service.IMaintenanceService;
import tn.esprit.autoloc.autolocapi.web.GlobalExceptionHandler;
import tn.esprit.autoloc.autolocapi.web.dto.MaintenanceDTO;
import tn.esprit.autoloc.autolocapi.web.dto.MaintenanceMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class MaintenanceControllerTest {

    private static final String BODY =
            "{\"dateMaintenance\":\"2025-01-01\",\"description\":\"Vidange\",\"cout\":50.0}";

    @Mock
    private IMaintenanceService service;

    @Mock
    private MaintenanceMapper mapper;

    private MockMvc mvc;

    private final MaintenanceDTO dto = MaintenanceDTO.builder().id(1L).description("Vidange").build();

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new MaintenanceController(service, mapper))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    @Test
    void findAll_retourne200() throws Exception {
        when(service.findAll()).thenReturn(List.of(new Maintenance()));
        when(mapper.toDTOList(anyList())).thenReturn(List.of(dto));

        mvc.perform(get("/maintenances"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].description").value("Vidange"));
    }

    @Test
    void findById_retourne200() throws Exception {
        when(service.findById(1L)).thenReturn(new Maintenance());
        when(mapper.toDTO(any(Maintenance.class))).thenReturn(dto);

        mvc.perform(get("/maintenances/1")).andExpect(status().isOk());
    }

    @Test
    void findById_inexistant_retourne404() throws Exception {
        when(service.findById(99L)).thenThrow(new ResourceNotFoundException("Maintenance", "99"));

        mvc.perform(get("/maintenances/99")).andExpect(status().isNotFound());
    }

    @Test
    void create_retourne201() throws Exception {
        when(mapper.fromDTO(any(MaintenanceDTO.class))).thenReturn(new Maintenance());
        when(service.create(any(Maintenance.class))).thenReturn(new Maintenance());
        when(mapper.toDTO(any(Maintenance.class))).thenReturn(dto);

        mvc.perform(post("/maintenances").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated());
    }

    @Test
    void create_invalide_retourne400() throws Exception {
        mvc.perform(post("/maintenances").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void update_retourne200() throws Exception {
        when(mapper.fromDTO(any(MaintenanceDTO.class))).thenReturn(new Maintenance());
        when(service.update(eq(1L), any(Maintenance.class))).thenReturn(new Maintenance());
        when(mapper.toDTO(any(Maintenance.class))).thenReturn(dto);

        mvc.perform(put("/maintenances/1").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk());
    }

    @Test
    void delete_retourne204() throws Exception {
        mvc.perform(delete("/maintenances/1")).andExpect(status().isNoContent());

        verify(service).deleteById(1L);
    }
}