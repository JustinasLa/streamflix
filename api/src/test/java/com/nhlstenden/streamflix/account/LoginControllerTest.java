package com.nhlstenden.streamflix.account;

import com.nhlstenden.streamflix.security.SecurityConfiguration;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.ErrorResponseException;

import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.xpath;

@WebMvcTest(LoginController.class)
@Import(SecurityConfiguration.class)
@TestPropertySource(properties = "streamflix.jwt.secret=test-jwt-secret-key-with-at-least-32-bytes")
class LoginControllerTest
{
    private static final String LOGIN_PATH = "/v1/auth/login";
    private static final String EMAIL = "viewer@example.com";
    private static final String PASSWORD = "CorrectPassword123!";
    private static final String VALID_JSON_BODY =
        "{\"email\":\"viewer@example.com\",\"password\":\"CorrectPassword123!\"}";
    private static final String VALID_XML_BODY =
        "<login><email>viewer@example.com</email><password>CorrectPassword123!</password></login>";
    private static final Map<String, String> PROBLEM_NAMESPACES = Map.of(
        "problem", "urn:ietf:rfc:7807"
    );

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LoginService loginService;

    @Test
    void login_withValidCredentials_returnsTokenInJson() throws Exception
    {
        when(this.loginService.login(EMAIL, PASSWORD))
            .thenReturn(new LoginResponse("signed.jwt.token", "Bearer", 3600));

        this.mockMvc.perform(post(LOGIN_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(VALID_JSON_BODY))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.token").value("signed.jwt.token"))
            .andExpect(jsonPath("$.tokenType").value("Bearer"))
            .andExpect(jsonPath("$.expiresIn").value(3600));
    }

    @Test
    void login_withValidCredentials_returnsTokenInXml() throws Exception
    {
        when(this.loginService.login(EMAIL, PASSWORD))
            .thenReturn(new LoginResponse("signed.jwt.token", "Bearer", 3600));

        this.mockMvc.perform(post(LOGIN_PATH)
                .contentType(MediaType.APPLICATION_XML)
                .accept(MediaType.APPLICATION_XML)
                .content(VALID_XML_BODY))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
            .andExpect(xpath("/login/token").string("signed.jwt.token"))
            .andExpect(xpath("/login/tokenType").string("Bearer"))
            .andExpect(xpath("/login/expiresIn").string("3600"));
    }

    @Test
    void login_withInvalidEmail_returnsBadRequestProblemInJson() throws Exception
    {
        String body = "{\"email\":\"not-an-email\",\"password\":\"CorrectPassword123!\"}";

        this.mockMvc.perform(post(LOGIN_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.detail").isNotEmpty())
            .andExpect(jsonPath("$.instance").value(LOGIN_PATH));

        verifyNoInteractions(this.loginService);
    }

    @Test
    void login_withBlankPassword_returnsBadRequestProblemInJson() throws Exception
    {
        String body = "{\"email\":\"viewer@example.com\",\"password\":\"   \"}";

        this.mockMvc.perform(post(LOGIN_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.detail").isNotEmpty())
            .andExpect(jsonPath("$.instance").value(LOGIN_PATH));

        verifyNoInteractions(this.loginService);
    }

    @Test
    void login_withMissingBody_returnsBadRequestProblemInJson() throws Exception
    {
        this.mockMvc.perform(post(LOGIN_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.detail").isNotEmpty())
            .andExpect(jsonPath("$.instance").value(LOGIN_PATH));

        verifyNoInteractions(this.loginService);
    }

    @Test
    void login_withBlankPassword_returnsBadRequestProblemInXml() throws Exception
    {
        String body = "<login><email>viewer@example.com</email><password></password></login>";

        this.mockMvc.perform(post(LOGIN_PATH)
                .contentType(MediaType.APPLICATION_XML)
                .accept(MediaType.APPLICATION_XML)
                .content(body))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_XML))
            .andExpect(xpath("/problem:problem/problem:status", PROBLEM_NAMESPACES).string("400"))
            .andExpect(xpath("/problem:problem/problem:title", PROBLEM_NAMESPACES).string("Bad Request"))
            .andExpect(xpath("/problem:problem/problem:detail", PROBLEM_NAMESPACES)
                .string(not(emptyOrNullString())))
            .andExpect(xpath("/problem:problem/problem:instance", PROBLEM_NAMESPACES).string(LOGIN_PATH));

        verifyNoInteractions(this.loginService);
    }

    @Test
    void login_whenCredentialsRejected_returnsUnauthorizedProblemInJson() throws Exception
    {
        when(this.loginService.login(EMAIL, PASSWORD))
            .thenThrow(this.createProblemException(HttpStatus.UNAUTHORIZED, "Email or password is incorrect."));

        this.mockMvc.perform(post(LOGIN_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(VALID_JSON_BODY))
            .andExpect(status().isUnauthorized())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(401))
            .andExpect(jsonPath("$.title").value("Unauthorized"))
            .andExpect(jsonPath("$.detail").value("Email or password is incorrect."))
            .andExpect(jsonPath("$.instance").value(LOGIN_PATH));
    }

    @Test
    void login_whenCredentialsRejected_returnsUnauthorizedProblemInXml() throws Exception
    {
        when(this.loginService.login(EMAIL, PASSWORD))
            .thenThrow(this.createProblemException(HttpStatus.UNAUTHORIZED, "Email or password is incorrect."));

        this.mockMvc.perform(post(LOGIN_PATH)
                .contentType(MediaType.APPLICATION_XML)
                .accept(MediaType.APPLICATION_XML)
                .content(VALID_XML_BODY))
            .andExpect(status().isUnauthorized())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_XML))
            .andExpect(xpath("/problem:problem/problem:status", PROBLEM_NAMESPACES).string("401"))
            .andExpect(xpath("/problem:problem/problem:title", PROBLEM_NAMESPACES).string("Unauthorized"))
            .andExpect(xpath("/problem:problem/problem:detail", PROBLEM_NAMESPACES)
                .string("Email or password is incorrect."))
            .andExpect(xpath("/problem:problem/problem:instance", PROBLEM_NAMESPACES).string(LOGIN_PATH));
    }

    @Test
    void login_whenAccountForbidden_returnsForbiddenProblemInJson() throws Exception
    {
        when(this.loginService.login(EMAIL, PASSWORD))
            .thenThrow(this.createProblemException(HttpStatus.FORBIDDEN, "Verify your email before logging in."));

        this.mockMvc.perform(post(LOGIN_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(VALID_JSON_BODY))
            .andExpect(status().isForbidden())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(403))
            .andExpect(jsonPath("$.title").value("Forbidden"))
            .andExpect(jsonPath("$.detail").value("Verify your email before logging in."))
            .andExpect(jsonPath("$.instance").value(LOGIN_PATH));
    }

    @Test
    void login_whenAccountForbidden_returnsForbiddenProblemInXml() throws Exception
    {
        when(this.loginService.login(EMAIL, PASSWORD))
            .thenThrow(this.createProblemException(HttpStatus.FORBIDDEN, "This account has been deactivated."));

        this.mockMvc.perform(post(LOGIN_PATH)
                .contentType(MediaType.APPLICATION_XML)
                .accept(MediaType.APPLICATION_XML)
                .content(VALID_XML_BODY))
            .andExpect(status().isForbidden())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_XML))
            .andExpect(xpath("/problem:problem/problem:status", PROBLEM_NAMESPACES).string("403"))
            .andExpect(xpath("/problem:problem/problem:title", PROBLEM_NAMESPACES).string("Forbidden"))
            .andExpect(xpath("/problem:problem/problem:detail", PROBLEM_NAMESPACES)
                .string("This account has been deactivated."))
            .andExpect(xpath("/problem:problem/problem:instance", PROBLEM_NAMESPACES).string(LOGIN_PATH));
    }

    @Test
    void login_whenAccountLocked_returnsLockedProblemInJson() throws Exception
    {
        when(this.loginService.login(EMAIL, PASSWORD))
            .thenThrow(this.createProblemException(HttpStatus.LOCKED, "Too many wrong passwords. Try again later."));

        this.mockMvc.perform(post(LOGIN_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(VALID_JSON_BODY))
            .andExpect(status().isLocked())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(423))
            .andExpect(jsonPath("$.title").value("Locked"))
            .andExpect(jsonPath("$.detail").value("Too many wrong passwords. Try again later."))
            .andExpect(jsonPath("$.instance").value(LOGIN_PATH));
    }

    @Test
    void login_whenAccountLocked_returnsLockedProblemInXml() throws Exception
    {
        when(this.loginService.login(EMAIL, PASSWORD))
            .thenThrow(this.createProblemException(
                HttpStatus.LOCKED,
                "Too many wrong passwords. The account is locked for 15 minutes."
            ));

        this.mockMvc.perform(post(LOGIN_PATH)
                .contentType(MediaType.APPLICATION_XML)
                .accept(MediaType.APPLICATION_XML)
                .content(VALID_XML_BODY))
            .andExpect(status().isLocked())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_XML))
            .andExpect(xpath("/problem:problem/problem:status", PROBLEM_NAMESPACES).string("423"))
            .andExpect(xpath("/problem:problem/problem:title", PROBLEM_NAMESPACES).string("Locked"))
            .andExpect(xpath("/problem:problem/problem:detail", PROBLEM_NAMESPACES)
                .string("Too many wrong passwords. The account is locked for 15 minutes."))
            .andExpect(xpath("/problem:problem/problem:instance", PROBLEM_NAMESPACES).string(LOGIN_PATH));
    }

    private ErrorResponseException createProblemException(HttpStatus status, String detail)
    {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, detail);

        return new ErrorResponseException(status, problemDetail, null);
    }
}
