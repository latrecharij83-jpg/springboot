package tn.esprit.autoloc.autolocapi.web;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import tn.esprit.autoloc.autolocapi.exception.ResourceNotFoundException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class GlobalExceptionHandlerTest {

    @Mock
    private HttpServletRequest request;

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        when(request.getRequestURI()).thenReturn("/test");
    }

    @Test
    void handleResourceNotFound_retourne404() {
        ResponseEntity<ErrorResponse> r =
                handler.handleResourceNotFound(new ResourceNotFoundException("Agence", "9"), request);

        assertEquals(HttpStatus.NOT_FOUND, r.getStatusCode());
        assertEquals(404, r.getBody().status());
        assertEquals("Not Found", r.getBody().error());
        assertEquals("/test", r.getBody().path());
        assertNotNull(r.getBody().timestamp());
    }

    @Test
    void handleIllegalArgument_retourne400() {
        ResponseEntity<ErrorResponse> r =
                handler.handleIllegalArgument(new IllegalArgumentException("invalide"), request);

        assertEquals(HttpStatus.BAD_REQUEST, r.getStatusCode());
        assertEquals("invalide", r.getBody().message());
    }

    @Test
    void handleGeneralException_retourne500() {
        ResponseEntity<ErrorResponse> r =
                handler.handleGeneralException(new Exception("boom"), request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, r.getStatusCode());
        assertEquals("Une erreur interne est survenue.", r.getBody().message());
    }

    @Test
    void handleValidationExceptions_retourne400AvecLesChamps() {
        BeanPropertyBindingResult binding = new BeanPropertyBindingResult(new Object(), "obj");
        binding.addError(new FieldError("obj", "nom", "Le nom est obligatoire"));
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(binding);

        ResponseEntity<Map<String, String>> r = handler.handleValidationExceptions(ex);

        assertEquals(HttpStatus.BAD_REQUEST, r.getStatusCode());
        assertEquals("Le nom est obligatoire", r.getBody().get("nom"));
    }
}