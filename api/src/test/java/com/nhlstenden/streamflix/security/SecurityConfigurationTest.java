package com.nhlstenden.streamflix.security;

import com.nhlstenden.streamflix.catalogue.Title;
import com.nhlstenden.streamflix.catalogue.TitleController;
import com.nhlstenden.streamflix.catalogue.TitleService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.xpath;

@WebMvcTest(TitleController.class)
@Import({ SecurityConfiguration.class, JwtService.class })
@TestPropertySource(properties = "streamflix.jwt.secret=test-secret-key-at-least-32-bytes-long")
class SecurityConfigurationTest
{
    private static final Map<String, String> PROBLEM_NAMESPACES = Map.of(
        "problem", "urn:ietf:rfc:7807"
    );

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private TitleService titleService;

    @Test
    void getTitles_withoutToken_remainsPublic() throws Exception
    {
        when(this.titleService.getAllTitles()).thenReturn(List.of(
            new Title(1, "The Matrix", "film", 16, 5, 136, null)
        ));

        this.mockMvc.perform(get("/v1/titles").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.titles.length()").value(1));
    }

    @Test
    void getTitle_withoutToken_remainsPublic() throws Exception
    {
        when(this.titleService.getTitle(1)).thenReturn(new Title(1, "The Matrix", "film", 16, 5, 136, null));

        this.mockMvc.perform(get("/v1/titles/1").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void postTitles_withoutToken_returnsUnauthorizedProblemInJson() throws Exception
    {
        this.mockMvc.perform(post("/v1/titles").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isUnauthorized())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(401))
            .andExpect(jsonPath("$.title").value("Unauthorized"))
            .andExpect(jsonPath("$.detail").value("Authentication is required."))
            .andExpect(jsonPath("$.instance").value("/v1/titles"));

        verifyNoInteractions(this.titleService);
    }

    @Test
    void postTitles_withoutTokenAndAcceptXml_returnsUnauthorizedProblemInXml() throws Exception
    {
        this.mockMvc.perform(post("/v1/titles").accept(MediaType.APPLICATION_XML))
            .andExpect(status().isUnauthorized())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_XML))
            .andExpect(xpath("/problem:problem/problem:status", PROBLEM_NAMESPACES).string("401"))
            .andExpect(xpath("/problem:problem/problem:title", PROBLEM_NAMESPACES).string("Unauthorized"))
            .andExpect(xpath("/problem:problem/problem:detail", PROBLEM_NAMESPACES)
                .string("Authentication is required."))
            .andExpect(xpath("/problem:problem/problem:instance", PROBLEM_NAMESPACES).string("/v1/titles"));

        verifyNoInteractions(this.titleService);
    }

    @Test
    void postTitles_withInvalidBearerToken_returnsUnauthorizedProblemInJson() throws Exception
    {
        MockHttpServletRequestBuilder request = post("/v1/titles")
            .header(HttpHeaders.AUTHORIZATION, "Bearer invalid.jwt.token")
            .accept(MediaType.APPLICATION_JSON);

        this.mockMvc.perform(request)
            .andExpect(status().isUnauthorized())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(401))
            .andExpect(jsonPath("$.title").value("Unauthorized"))
            .andExpect(jsonPath("$.detail").value("Authentication is required."))
            .andExpect(jsonPath("$.instance").value("/v1/titles"));

        verifyNoInteractions(this.titleService);
    }

    @Test
    void postTitles_withUserToken_returnsForbiddenProblemInJson() throws Exception
    {
        String token = this.jwtService.createToken(1, "USER");
        MockHttpServletRequestBuilder request = post("/v1/titles")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
            .accept(MediaType.APPLICATION_JSON);

        this.mockMvc.perform(request)
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.status").value(403))
            .andExpect(jsonPath("$.detail").value("You do not have permission to do this."));

        verifyNoInteractions(this.titleService);
    }

    @Test
    void deleteEpisode_withContentManagerToken_passesAuthorisation() throws Exception
    {
        String token = this.jwtService.createToken(2, "CONTENT_MANAGER");
        MockHttpServletRequestBuilder request = delete("/v1/episodes/1")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
            .accept(MediaType.APPLICATION_JSON);

        this.mockMvc.perform(request)
            .andExpect(status().isNotFound());
    }

    @Test
    void constructor_withShortSecret_throwsIllegalStateException()
    {
        assertThrows(IllegalStateException.class, () -> new SecurityConfiguration("too-short-secret"));
    }

    @Test
    void constructor_withBlankSecret_throwsIllegalStateException()
    {
        assertThrows(IllegalStateException.class, () -> new SecurityConfiguration("   "));
    }
}
