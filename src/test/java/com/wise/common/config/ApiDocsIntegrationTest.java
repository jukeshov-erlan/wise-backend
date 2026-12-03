package com.wise.common.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(ApiDocsIntegrationTest.PingController.class)
class ApiDocsIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void apiDocs_returnsWiseInfo() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("WISE API"))
                .andExpect(jsonPath("$.info.version").value("0.1.0"));
    }

    @Test
    void apiDocs_everyEndpointHasProblemDetailErrors() throws Exception {
        String responses = "$.paths['/test/ping'].get.responses";

        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath(responses + "['400']").exists())
                .andExpect(jsonPath(responses + "['404']").exists())
                .andExpect(jsonPath(responses + "['409']").exists())
                .andExpect(jsonPath(responses + "['422']").exists())
                .andExpect(jsonPath(responses + "['500']").exists())
                .andExpect(jsonPath(responses + "['404'].content['application/problem+json'].schema['$ref']")
                        .value("#/components/schemas/ProblemDetail"))
                .andExpect(jsonPath("$.components.schemas.ProblemDetail.properties.code").exists());
    }

    @Test
    void swaggerUi_isAvailable() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }

    @RestController
    static class PingController {

        @GetMapping("/test/ping")
        String ping() {
            return "pong";
        }
    }
}
