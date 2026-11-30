package tn.esprit.autoloc.autolocapi.web;

import io.swagger.v3.oas.models.OpenAPI;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OpenApiConfigTest {

    @Test
    void autolocOpenApi_contientLeTitre() {
        OpenAPI api = new OpenApiConfig().autolocOpenApi();

        assertEquals("AutoLoc API", api.getInfo().getTitle());
        assertEquals("1.0.0", api.getInfo().getVersion());
    }
}