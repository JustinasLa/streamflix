package com.nhlstenden.streamflix.openapi;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
    "streamflix.jwt.secret=test-secret-key-at-least-32-bytes-long",
    "spring.datasource.url=jdbc:mysql://localhost:1/not_used"
})
@AutoConfigureMockMvc
class OpenApiDocumentationTest
{
    @Autowired
    private MockMvc mockMvc;

    @Test
    void swaggerUi_withoutToken_isPublic() throws Exception
    {
        this.mockMvc.perform(get("/swagger-ui/index.html"))
            .andExpect(status().isOk());
    }

    @Test
    void apiDocs_withoutToken_isPublic() throws Exception
    {
        this.mockMvc.perform(get("/v3/api-docs"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.info.title").value("StreamFlix API"))
            .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"));
    }

    @Test
    void apiDocs_contentManagerEndpoint_needsBearerToken() throws Exception
    {
        this.mockMvc.perform(get("/v3/api-docs"))
            .andExpect(jsonPath("$.paths['/v1/titles'].post.security[0].bearerAuth").exists())
            .andExpect(jsonPath("$.paths['/v1/titles'].get.security").doesNotExist());
    }

    @Test
    void apiDocs_errorResponse_usesProblemDetail() throws Exception
    {
        this.mockMvc.perform(get("/v3/api-docs"))
            .andExpect(jsonPath("$.paths['/v1/titles'].post.responses['409'].content['application/problem+json'].schema['$ref']")
                .value("#/components/schemas/ProblemDetail"))
            .andExpect(jsonPath("$.components.schemas.ProblemDetail.properties.detail").exists());
    }

    @Test
    void apiDocs_everyEndpoint_hasSummaryAndErrorResponses() throws Exception
    {
        String body = this.mockMvc.perform(get("/v3/api-docs"))
            .andReturn()
            .getResponse()
            .getContentAsString();
        JsonNode paths = new ObjectMapper().readTree(body).get("paths");
        int endpointCount = 0;

        for (JsonNode path : paths)
        {
            for (JsonNode endpoint : path)
            {
                endpointCount = endpointCount + 1;

                assertTrue(endpoint.has("summary"), "Missing summary: " + endpoint.get("operationId"));
                assertTrue(endpoint.get("responses").size() > 0, "Missing responses: " + endpoint.get("operationId"));
            }
        }

        assertTrue(endpointCount > 0);
    }
}
