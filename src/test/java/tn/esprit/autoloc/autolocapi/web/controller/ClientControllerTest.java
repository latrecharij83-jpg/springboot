package tn.esprit.autoloc.autolocapi.web.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.autoloc.autolocapi.domain.Client;
import tn.esprit.autoloc.autolocapi.exception.ResourceNotFoundException;
import tn.esprit.autoloc.autolocapi.service.IClientService;
import tn.esprit.autoloc.autolocapi.web.GlobalExceptionHandler;
import tn.esprit.autoloc.autolocapi.web.dto.ClientDTO;
import tn.esprit.autoloc.autolocapi.web.dto.ClientMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ClientControllerTest {

    private static final String BODY = "{\"nom\":\"Ali\",\"email\":\"ali@mail.tn\"}";

    @Mock
    private IClientService service;

    @Mock
    private ClientMapper mapper;

    private MockMvc mvc;

    private final ClientDTO dto = ClientDTO.builder().id(1L).nom("Ali").build();

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new ClientController(service, mapper))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    @Test
    void findAll_retourne200() throws Exception {
        when(service.findAll()).thenReturn(List.of(new Client()));
        when(mapper.toDTOList(anyList())).thenReturn(List.of(dto));

        mvc.perform(get("/clients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").value("Ali"));
    }

    @Test
    void findById_retourne200() throws Exception {
        when(service.findById(1L)).thenReturn(new Client());
        when(mapper.toDTO(any(Client.class))).thenReturn(dto);

        mvc.perform(get("/clients/1")).andExpect(status().isOk());
    }

    @Test
    void findById_inexistant_retourne404() throws Exception {
        when(service.findById(99L)).thenThrow(new ResourceNotFoundException("Client", "99"));

        mvc.perform(get("/clients/99")).andExpect(status().isNotFound());
    }

    @Test
    void create_retourne201() throws Exception {
        when(mapper.fromDTO(any(ClientDTO.class))).thenReturn(new Client());
        when(service.create(any(Client.class))).thenReturn(new Client());
        when(mapper.toDTO(any(Client.class))).thenReturn(dto);

        mvc.perform(post("/clients").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated());
    }

    @Test
    void create_invalide_retourne400() throws Exception {
        mvc.perform(post("/clients").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void update_retourne200() throws Exception {
        when(mapper.fromDTO(any(ClientDTO.class))).thenReturn(new Client());
        when(service.update(eq(1L), any(Client.class))).thenReturn(new Client());
        when(mapper.toDTO(any(Client.class))).thenReturn(dto);

        mvc.perform(put("/clients/1").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk());
    }

    @Test
    void delete_retourne204() throws Exception {
        mvc.perform(delete("/clients/1")).andExpect(status().isNoContent());

        verify(service).deleteById(1L);
    }
}