package com.nhlstenden.streamflix.catalogue;

import com.nhlstenden.streamflix.security.SecurityConfiguration;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.xpath;

@WebMvcTest(TitleController.class)
@Import(SecurityConfiguration.class)
@TestPropertySource(properties = "streamflix.jwt.secret=test-secret-key-at-least-32-bytes-long")
class TitleControllerTest
{
    private static final Map<String, String> PROBLEM_NAMESPACES = Map.of(
        "problem", "urn:ietf:rfc:7807"
    );

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TitleService titleService;

    @Test
    void getTitles_whenTitlesExist_returnsTitlesInJson() throws Exception
    {
        when(this.titleService.getAllTitles()).thenReturn(List.of(
            new Title(1, "The Matrix", "film", 16, 5, 136, 101),
            new Title(2, "Dark", "series", 12, 2, null, 17861)
        ));

        this.mockMvc.perform(get("/v1/titles").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.titles.length()").value(2))
            .andExpect(jsonPath("$.titles[0].id").value(1))
            .andExpect(jsonPath("$.titles[0].name").value("The Matrix"))
            .andExpect(jsonPath("$.titles[0].type").value("film"))
            .andExpect(jsonPath("$.titles[0].minimumAge").value(16))
            .andExpect(jsonPath("$.titles[0].ageClassificationId").value(5))
            .andExpect(jsonPath("$.titles[0].durationMinutes").value(136))
            .andExpect(jsonPath("$.titles[0].tvmazeId").value(101))
            .andExpect(jsonPath("$.titles[1].id").value(2))
            .andExpect(jsonPath("$.titles[1].name").value("Dark"))
            .andExpect(jsonPath("$.titles[1].type").value("series"))
            .andExpect(jsonPath("$.titles[1].minimumAge").value(12))
            .andExpect(jsonPath("$.titles[1].ageClassificationId").value(2))
            .andExpect(jsonPath("$.titles[1].durationMinutes").doesNotExist())
            .andExpect(jsonPath("$.titles[1].tvmazeId").value(17861));
    }

    @Test
    void getTitles_whenTitlesExist_returnsTitlesInXml() throws Exception
    {
        when(this.titleService.getAllTitles()).thenReturn(List.of(
            new Title(1, "The Matrix", "film", 16, 5, 136, 101),
            new Title(2, "Dark", "series", 12, 2, null, 17861)
        ));

        this.mockMvc.perform(get("/v1/titles").accept(MediaType.APPLICATION_XML))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
            .andExpect(xpath("count(/titles/title)").number(2.0))
            .andExpect(xpath("/titles/title[1]/id").string("1"))
            .andExpect(xpath("/titles/title[1]/name").string("The Matrix"))
            .andExpect(xpath("/titles/title[1]/type").string("film"))
            .andExpect(xpath("/titles/title[1]/minimumAge").string("16"))
            .andExpect(xpath("/titles/title[1]/ageClassificationId").string("5"))
            .andExpect(xpath("/titles/title[1]/durationMinutes").string("136"))
            .andExpect(xpath("/titles/title[1]/tvmazeId").string("101"))
            .andExpect(xpath("/titles/title[2]/id").string("2"))
            .andExpect(xpath("/titles/title[2]/name").string("Dark"))
            .andExpect(xpath("/titles/title[2]/type").string("series"))
            .andExpect(xpath("/titles/title[2]/minimumAge").string("12"))
            .andExpect(xpath("/titles/title[2]/ageClassificationId").string("2"))
            .andExpect(xpath("/titles/title[2]/tvmazeId").string("17861"));
    }

    @Test
    void getTitle_withExistingId_returnsTitleInJson() throws Exception
    {
        when(this.titleService.getTitle(1)).thenReturn(new Title(1, "The Matrix", "film", 16, 5, 136, 101));

        this.mockMvc.perform(get("/v1/titles/1").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.name").value("The Matrix"))
            .andExpect(jsonPath("$.type").value("film"))
            .andExpect(jsonPath("$.minimumAge").value(16))
            .andExpect(jsonPath("$.ageClassificationId").value(5))
            .andExpect(jsonPath("$.durationMinutes").value(136))
            .andExpect(jsonPath("$.tvmazeId").value(101));
    }

    @Test
    void getTitle_withExistingId_returnsTitleInXml() throws Exception
    {
        when(this.titleService.getTitle(1)).thenReturn(new Title(1, "The Matrix", "film", 16, 5, 136, 101));

        this.mockMvc.perform(get("/v1/titles/1").accept(MediaType.APPLICATION_XML))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
            .andExpect(xpath("/title/id").string("1"))
            .andExpect(xpath("/title/name").string("The Matrix"))
            .andExpect(xpath("/title/type").string("film"))
            .andExpect(xpath("/title/minimumAge").string("16"))
            .andExpect(xpath("/title/ageClassificationId").string("5"))
            .andExpect(xpath("/title/durationMinutes").string("136"))
            .andExpect(xpath("/title/tvmazeId").string("101"));
    }

    @Test
    void getTitle_withUnknownId_returnsNotFoundProblemInJson() throws Exception
    {
        when(this.titleService.getTitle(99)).thenThrow(new TitleNotFoundException(99));

        this.mockMvc.perform(get("/v1/titles/99").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.title").value("Not Found"))
            .andExpect(jsonPath("$.detail").value("Title 99 was not found."))
            .andExpect(jsonPath("$.instance").value("/v1/titles/99"));
    }

    @Test
    void getTitle_withUnknownId_returnsNotFoundProblemInXml() throws Exception
    {
        when(this.titleService.getTitle(99)).thenThrow(new TitleNotFoundException(99));

        this.mockMvc.perform(get("/v1/titles/99").accept(MediaType.APPLICATION_XML))
            .andExpect(status().isNotFound())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_XML))
            .andExpect(xpath("/problem:problem/problem:status", PROBLEM_NAMESPACES).string("404"))
            .andExpect(xpath("/problem:problem/problem:title", PROBLEM_NAMESPACES).string("Not Found"))
            .andExpect(xpath("/problem:problem/problem:detail", PROBLEM_NAMESPACES).string("Title 99 was not found."))
            .andExpect(xpath("/problem:problem/problem:instance", PROBLEM_NAMESPACES).string("/v1/titles/99"));
    }

    @Test
    void getTitle_withZeroId_returnsBadRequestProblemInJson() throws Exception
    {
        this.mockMvc.perform(get("/v1/titles/0").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.detail").isNotEmpty())
            .andExpect(jsonPath("$.instance").value("/v1/titles/0"));

        verifyNoInteractions(this.titleService);
    }

    @Test
    void getTitle_withZeroId_returnsBadRequestProblemInXml() throws Exception
    {
        this.mockMvc.perform(get("/v1/titles/0").accept(MediaType.APPLICATION_XML))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_XML))
            .andExpect(xpath("/problem:problem/problem:status", PROBLEM_NAMESPACES).string("400"))
            .andExpect(xpath("/problem:problem/problem:title", PROBLEM_NAMESPACES).string("Bad Request"))
            .andExpect(xpath("/problem:problem/problem:detail", PROBLEM_NAMESPACES)
                .string(not(emptyOrNullString())))
            .andExpect(xpath("/problem:problem/problem:instance", PROBLEM_NAMESPACES).string("/v1/titles/0"));

        verifyNoInteractions(this.titleService);
    }

    @Test
    void getTitle_withNegativeId_returnsBadRequestProblemInJson() throws Exception
    {
        this.mockMvc.perform(get("/v1/titles/-1").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.detail").isNotEmpty())
            .andExpect(jsonPath("$.instance").value("/v1/titles/-1"));

        verifyNoInteractions(this.titleService);
    }

    @Test
    void getTitle_withNegativeId_returnsBadRequestProblemInXml() throws Exception
    {
        this.mockMvc.perform(get("/v1/titles/-1").accept(MediaType.APPLICATION_XML))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_XML))
            .andExpect(xpath("/problem:problem/problem:status", PROBLEM_NAMESPACES).string("400"))
            .andExpect(xpath("/problem:problem/problem:title", PROBLEM_NAMESPACES).string("Bad Request"))
            .andExpect(xpath("/problem:problem/problem:detail", PROBLEM_NAMESPACES)
                .string(not(emptyOrNullString())))
            .andExpect(xpath("/problem:problem/problem:instance", PROBLEM_NAMESPACES).string("/v1/titles/-1"));

        verifyNoInteractions(this.titleService);
    }

    @Test
    void getTitle_withNonNumericId_returnsBadRequestProblemInJson() throws Exception
    {
        this.mockMvc.perform(get("/v1/titles/abc").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.detail").isNotEmpty())
            .andExpect(jsonPath("$.instance").value("/v1/titles/abc"));

        verifyNoInteractions(this.titleService);
    }

    @Test
    void getTitle_withNonNumericId_returnsBadRequestProblemInXml() throws Exception
    {
        this.mockMvc.perform(get("/v1/titles/abc").accept(MediaType.APPLICATION_XML))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_XML))
            .andExpect(xpath("/problem:problem/problem:status", PROBLEM_NAMESPACES).string("400"))
            .andExpect(xpath("/problem:problem/problem:title", PROBLEM_NAMESPACES).string("Bad Request"))
            .andExpect(xpath("/problem:problem/problem:detail", PROBLEM_NAMESPACES)
                .string(not(emptyOrNullString())))
            .andExpect(xpath("/problem:problem/problem:instance", PROBLEM_NAMESPACES).string("/v1/titles/abc"));

        verifyNoInteractions(this.titleService);
    }

    @Test
    void getTitle_whenServiceThrowsUnexpectedException_returnsInternalServerErrorProblemInJson() throws Exception
    {
        String internalMessage = "Database connection failed for internal host";
        when(this.titleService.getTitle(1)).thenThrow(new RuntimeException(internalMessage));

        this.mockMvc.perform(get("/v1/titles/1").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isInternalServerError())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(500))
            .andExpect(jsonPath("$.title").value("Internal Server Error"))
            .andExpect(jsonPath("$.detail").value("An unexpected error occurred."))
            .andExpect(jsonPath("$.instance").value("/v1/titles/1"))
            .andExpect(content().string(not(containsString(internalMessage))));
    }

    @Test
    void getTitle_whenServiceThrowsUnexpectedException_returnsInternalServerErrorProblemInXml() throws Exception
    {
        String internalMessage = "Database connection failed for internal host";
        when(this.titleService.getTitle(1)).thenThrow(new RuntimeException(internalMessage));

        this.mockMvc.perform(get("/v1/titles/1").accept(MediaType.APPLICATION_XML))
            .andExpect(status().isInternalServerError())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_XML))
            .andExpect(xpath("/problem:problem/problem:status", PROBLEM_NAMESPACES).string("500"))
            .andExpect(xpath("/problem:problem/problem:title", PROBLEM_NAMESPACES).string("Internal Server Error"))
            .andExpect(xpath("/problem:problem/problem:detail", PROBLEM_NAMESPACES)
                .string("An unexpected error occurred."))
            .andExpect(xpath("/problem:problem/problem:instance", PROBLEM_NAMESPACES).string("/v1/titles/1"))
            .andExpect(content().string(not(containsString(internalMessage))));
    }

    @Test
    void getTitles_withUnsupportedAcceptHeader_returnsNotAcceptable() throws Exception
    {
        this.mockMvc.perform(get("/v1/titles").accept(MediaType.TEXT_PLAIN))
            .andExpect(status().isNotAcceptable())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(406))
            .andExpect(jsonPath("$.title").value("Not Acceptable"))
            .andExpect(jsonPath("$.detail").isNotEmpty())
            .andExpect(jsonPath("$.instance").value("/v1/titles"));

        verifyNoInteractions(this.titleService);
    }
}
