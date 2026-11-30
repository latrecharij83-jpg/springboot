package tn.esprit.autoloc.autolocapi.web.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.autoloc.autolocapi.domain.Vehicule;
import tn.esprit.autoloc.autolocapi.exception.ResourceNotFoundException;
import tn.esprit.autoloc.autolocapi.service.IVehiculeService;
import tn.esprit.autoloc.autolocapi.web.GlobalExceptionHandler;
import tn.esprit.autoloc.autolocapi.web.dto.VehiculeDTO;
import tn.esprit.autoloc.autolocapi.web.dto.VehiculeMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class VehiculeControllerTest {

    private static final String BODY =
            "{\"immatriculation\":\"123TU4567\",\"marque\":\"Kia\",\"prixParJour\":100}";

    @Mock
    private IVehiculeService service;

    @Mock
    private VehiculeMapper mapper;

    private MockMvc mvc;

    private final VehiculeDTO dto = VehiculeDTO.builder().id(1L).marque("Kia").build();

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new VehiculeController(service, mapper))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    @Test
    void findAll_retourne200() throws Exception {
        when(service.findAll()).thenReturn(List.of(new Vehicule()));
        when(mapper.toDTOList(anyList())).thenReturn(List.of(dto));

        mvc.perform(get("/vehicules"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].marque").value("Kia"));
    }

    @Test
    void findById_retourne200() throws Exception {
        when(service.findById(1L)).thenReturn(new Vehicule());
        when(mapper.toDTO(any(Vehicule.class))).thenReturn(dto);

        mvc.perform(get("/vehicules/1")).andExpect(status().isOk());
    }

    @Test
    void findById_inexistant_retourne404() throws Exception {
        when(service.findById(99L)).thenThrow(new ResourceNotFoundException("Vehicule", "99"));

        mvc.perform(get("/vehicules/99")).andExpect(status().isNotFound());
    }

    @Test
    void create_retourne201() throws Exception {
        when(mapper.fromDTO(any(VehiculeDTO.class))).thenReturn(new Vehicule());
        when(service.create(any(Vehicule.class))).thenReturn(new Vehicule());
        when(mapper.toDTO(any(Vehicule.class))).thenReturn(dto);

        mvc.perform(post("/vehicules").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated());
    }

    @Test
    void create_invalide_retourne400() throws Exception {
        mvc.perform(post("/vehicules").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void update_retourne200() throws Exception {
        when(mapper.fromDTO(any(VehiculeDTO.class))).thenReturn(new Vehicule());
        when(service.update(eq(1L), any(Vehicule.class))).thenReturn(new Vehicule());
        when(mapper.toDTO(any(Vehicule.class))).thenReturn(dto);

        mvc.perform(put("/vehicules/1").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk());
    }

    @Test
    void delete_retourne204() throws Exception {
        mvc.perform(delete("/vehicules/1")).andExpect(status().isNoContent());

        verify(service).deleteById(1L);
    }

    @Test
    void desaffecter_retourne200() throws Exception {
        when(service.desaffecter(1L)).thenReturn(new Vehicule());
        when(mapper.toDTO(any(Vehicule.class))).thenReturn(dto);

        mvc.perform(put("/vehicules/desaffecter/1")).andExpect(status().isOk());
    }

    @Test
    void affecterAgence_retourne200() throws Exception {
        when(service.affecterAgence(1L, 2L)).thenReturn(new Vehicule());
        when(mapper.toDTO(any(Vehicule.class))).thenReturn(dto);

        mvc.perform(put("/vehicules/1/agence/2")).andExpect(status().isOk());
    }

    @Test
    void affecterEquipement_retourne200() throws Exception {
        when(service.affecterEquipement(1L, 3L)).thenReturn(new Vehicule());
        when(mapper.toDTO(any(Vehicule.class))).thenReturn(dto);

        mvc.perform(put("/vehicules/1/equipement/3")).andExpect(status().isOk());
    }
}