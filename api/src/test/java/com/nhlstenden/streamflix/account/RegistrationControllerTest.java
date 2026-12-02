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
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.xpath;

@WebMvcTest(RegistrationController.class)
@Import(SecurityConfiguration.class)
@TestPropertySource(properties = {
    "streamflix.jwt.secret=test-jwt-secret-key-with-at-least-thirty-two-bytes-for-testing-01"
})
class RegistrationControllerTest
{
    private static final Map<String, String> PROBLEM_NAMESPACES = Map.of(
        "problem", "urn:ietf:rfc:7807"
    );
    private static final String REGISTER_URL = "/v1/auth/register";
    private static final String VERIFY_EMAIL_URL = "/v1/auth/verify-email";
    private static final String VERIFICATION_LINK_URL = "/v1/auth/verification-link";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RegistrationService registrationService;

    @Test
    void register_withValidJson_returnsCreatedInJson() throws Exception
    {
        String requestBody = """
            {
                "email": "alice@example.com",
                "password": "Password123!"
            }
            """;

        this.mockMvc.perform(post(REGISTER_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isCreated())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.message").value("Account created. Check your email to verify your account."));

        verify(this.registrationService).register("alice@example.com", "Password123!");
    }

    @Test
    void register_withValidXml_returnsCreatedInXml() throws Exception
    {
        String requestBody = """
            <registerRequest>
                <email>alice@example.com</email>
                <password>Password123!</password>
            </registerRequest>
            """;

        this.mockMvc.perform(post(REGISTER_URL)
                .contentType(MediaType.APPLICATION_XML)
                .accept(MediaType.APPLICATION_XML)
                .content(requestBody))
            .andExpect(status().isCreated())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
            .andExpect(xpath("/message/message")
                .string("Account created. Check your email to verify your account."));

        verify(this.registrationService).register("alice@example.com", "Password123!");
    }

    @Test
    void register_withInvalidEmail_returnsBadRequestProblemInJson() throws Exception
    {
        String requestBody = """
            {
                "email": "not-an-email",
                "password": "Password123!"
            }
            """;

        this.mockMvc.perform(post(REGISTER_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.detail").isNotEmpty())
            .andExpect(jsonPath("$.instance").value(REGISTER_URL));

        verifyNoInteractions(this.registrationService);
    }

    @Test
    void register_withInvalidEmailAndXmlAccept_returnsBadRequestProblemInXml() throws Exception
    {
        String requestBody = """
            <registerRequest>
                <email>not-an-email</email>
                <password>Password123!</password>
            </registerRequest>
            """;

        this.mockMvc.perform(post(REGISTER_URL)
                .contentType(MediaType.APPLICATION_XML)
                .accept(MediaType.APPLICATION_XML)
                .content(requestBody))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_XML))
            .andExpect(xpath("/problem:problem/problem:status", PROBLEM_NAMESPACES).string("400"))
            .andExpect(xpath("/problem:problem/problem:title", PROBLEM_NAMESPACES).string("Bad Request"))
            .andExpect(xpath("/problem:problem/problem:detail", PROBLEM_NAMESPACES)
                .string(not(emptyOrNullString())))
            .andExpect(xpath("/problem:problem/problem:instance", PROBLEM_NAMESPACES).string(REGISTER_URL));

        verifyNoInteractions(this.registrationService);
    }

    @Test
    void register_withShortPassword_returnsBadRequestProblemInJson() throws Exception
    {
        String requestBody = """
            {
                "email": "alice@example.com",
                "password": "1234567"
            }
            """;

        this.mockMvc.perform(post(REGISTER_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.detail").isNotEmpty())
            .andExpect(jsonPath("$.instance").value(REGISTER_URL));

        verifyNoInteractions(this.registrationService);
    }

    @Test
    void register_withTooLongPassword_returnsBadRequestProblemInJson() throws Exception
    {
        String tooLongPassword = "a".repeat(73);
        String requestBody = """
            {
                "email": "alice@example.com",
                "password": "%s"
            }
            """.formatted(tooLongPassword);

        this.mockMvc.perform(post(REGISTER_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.detail").isNotEmpty())
            .andExpect(jsonPath("$.instance").value(REGISTER_URL));

        verifyNoInteractions(this.registrationService);
    }

    @Test
    void register_withMissingBody_returnsBadRequestProblemInJson() throws Exception
    {
        this.mockMvc.perform(post(REGISTER_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.detail").isNotEmpty())
            .andExpect(jsonPath("$.instance").value(REGISTER_URL));

        verifyNoInteractions(this.registrationService);
    }

    @Test
    void register_whenEmailTaken_returnsConflictProblemInJson() throws Exception
    {
        doThrow(this.createEmailTakenException())
            .when(this.registrationService)
            .register("alice@example.com", "Password123!");

        String requestBody = """
            {
                "email": "alice@example.com",
                "password": "Password123!"
            }
            """;

        this.mockMvc.perform(post(REGISTER_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isConflict())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(409))
            .andExpect(jsonPath("$.title").value("Conflict"))
            .andExpect(jsonPath("$.detail").value("An account with this email already exists."))
            .andExpect(jsonPath("$.instance").value(REGISTER_URL));
    }

    @Test
    void register_whenEmailTaken_returnsConflictProblemInXml() throws Exception
    {
        doThrow(this.createEmailTakenException())
            .when(this.registrationService)
            .register("alice@example.com", "Password123!");

        String requestBody = """
            <registerRequest>
                <email>alice@example.com</email>
                <password>Password123!</password>
            </registerRequest>
            """;

        this.mockMvc.perform(post(REGISTER_URL)
                .contentType(MediaType.APPLICATION_XML)
                .accept(MediaType.APPLICATION_XML)
                .content(requestBody))
            .andExpect(status().isConflict())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_XML))
            .andExpect(xpath("/problem:problem/problem:status", PROBLEM_NAMESPACES).string("409"))
            .andExpect(xpath("/problem:problem/problem:title", PROBLEM_NAMESPACES).string("Conflict"))
            .andExpect(xpath("/problem:problem/problem:detail", PROBLEM_NAMESPACES)
                .string("An account with this email already exists."))
            .andExpect(xpath("/problem:problem/problem:instance", PROBLEM_NAMESPACES).string(REGISTER_URL));
    }

    @Test
    void verifyEmail_withValidJson_returnsOkInJson() throws Exception
    {
        String requestBody = """
            {
                "token": "valid-verification-token"
            }
            """;

        this.mockMvc.perform(post(VERIFY_EMAIL_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.message").value("Email verified. You can now log in."));

        verify(this.registrationService).verifyEmail("valid-verification-token");
    }

    @Test
    void verifyEmail_withValidXml_returnsOkInXml() throws Exception
    {
        String requestBody = """
            <verifyEmailRequest>
                <token>valid-verification-token</token>
            </verifyEmailRequest>
            """;

        this.mockMvc.perform(post(VERIFY_EMAIL_URL)
                .contentType(MediaType.APPLICATION_XML)
                .accept(MediaType.APPLICATION_XML)
                .content(requestBody))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
            .andExpect(xpath("/message/message").string("Email verified. You can now log in."));

        verify(this.registrationService).verifyEmail("valid-verification-token");
    }

    @Test
    void verifyEmail_withBlankToken_returnsBadRequestProblemInJson() throws Exception
    {
        String requestBody = """
            {
                "token": "   "
            }
            """;

        this.mockMvc.perform(post(VERIFY_EMAIL_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.detail").isNotEmpty())
            .andExpect(jsonPath("$.instance").value(VERIFY_EMAIL_URL));

        verifyNoInteractions(this.registrationService);
    }

    @Test
    void verifyEmail_withTooLongToken_returnsBadRequestProblemInJson() throws Exception
    {
        String tooLongToken = "t".repeat(101);
        String requestBody = """
            {
                "token": "%s"
            }
            """.formatted(tooLongToken);

        this.mockMvc.perform(post(VERIFY_EMAIL_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.detail").isNotEmpty())
            .andExpect(jsonPath("$.instance").value(VERIFY_EMAIL_URL));

        verifyNoInteractions(this.registrationService);
    }

    @Test
    void verifyEmail_withMissingBody_returnsBadRequestProblemInJson() throws Exception
    {
        this.mockMvc.perform(post(VERIFY_EMAIL_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.detail").isNotEmpty())
            .andExpect(jsonPath("$.instance").value(VERIFY_EMAIL_URL));

        verifyNoInteractions(this.registrationService);
    }

    @Test
    void verifyEmail_whenTokenInvalid_returnsBadRequestProblemInJson() throws Exception
    {
        doThrow(new AccountTokenException("INVALID_TOKEN"))
            .when(this.registrationService)
            .verifyEmail("invalid-token");

        String requestBody = """
            {
                "token": "invalid-token"
            }
            """;

        this.mockMvc.perform(post(VERIFY_EMAIL_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.detail").value("This link is not valid."))
            .andExpect(jsonPath("$.instance").value(VERIFY_EMAIL_URL));
    }

    @Test
    void verifyEmail_whenTokenUsed_returnsBadRequestProblemInJson() throws Exception
    {
        doThrow(new AccountTokenException("TOKEN_USED"))
            .when(this.registrationService)
            .verifyEmail("used-token");

        String requestBody = """
            {
                "token": "used-token"
            }
            """;

        this.mockMvc.perform(post(VERIFY_EMAIL_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.detail").value("This link has already been used."))
            .andExpect(jsonPath("$.instance").value(VERIFY_EMAIL_URL));
    }

    @Test
    void verifyEmail_whenTokenExpired_returnsBadRequestProblemInJson() throws Exception
    {
        doThrow(new AccountTokenException("TOKEN_EXPIRED"))
            .when(this.registrationService)
            .verifyEmail("expired-token");

        String requestBody = """
            {
                "token": "expired-token"
            }
            """;

        this.mockMvc.perform(post(VERIFY_EMAIL_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.detail").value("This link has expired."))
            .andExpect(jsonPath("$.instance").value(VERIFY_EMAIL_URL));
    }

    @Test
    void verifyEmail_whenTokenExpired_returnsBadRequestProblemInXml() throws Exception
    {
        doThrow(new AccountTokenException("TOKEN_EXPIRED"))
            .when(this.registrationService)
            .verifyEmail("expired-token");

        String requestBody = """
            <verifyEmailRequest>
                <token>expired-token</token>
            </verifyEmailRequest>
            """;

        this.mockMvc.perform(post(VERIFY_EMAIL_URL)
                .contentType(MediaType.APPLICATION_XML)
                .accept(MediaType.APPLICATION_XML)
                .content(requestBody))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_XML))
            .andExpect(xpath("/problem:problem/problem:status", PROBLEM_NAMESPACES).string("400"))
            .andExpect(xpath("/problem:problem/problem:title", PROBLEM_NAMESPACES).string("Bad Request"))
            .andExpect(xpath("/problem:problem/problem:detail", PROBLEM_NAMESPACES)
                .string("This link has expired."))
            .andExpect(xpath("/problem:problem/problem:instance", PROBLEM_NAMESPACES).string(VERIFY_EMAIL_URL));
    }

    @Test
    void requestVerificationLink_withValidJson_returnsAcceptedInJson() throws Exception
    {
        String requestBody = """
            {
                "email": "alice@example.com"
            }
            """;

        this.mockMvc.perform(post(VERIFICATION_LINK_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isAccepted())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.message")
                .value("If this email has an unverified account, a new link has been sent."));

        verify(this.registrationService).sendNewVerificationLink("alice@example.com");
    }

    @Test
    void requestVerificationLink_withValidXml_returnsAcceptedInXml() throws Exception
    {
        String requestBody = """
            <verificationLinkRequest>
                <email>alice@example.com</email>
            </verificationLinkRequest>
            """;

        this.mockMvc.perform(post(VERIFICATION_LINK_URL)
                .contentType(MediaType.APPLICATION_XML)
                .accept(MediaType.APPLICATION_XML)
                .content(requestBody))
            .andExpect(status().isAccepted())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
            .andExpect(xpath("/message/message")
                .string("If this email has an unverified account, a new link has been sent."));

        verify(this.registrationService).sendNewVerificationLink("alice@example.com");
    }

    @Test
    void requestVerificationLink_withInvalidEmail_returnsBadRequestProblemInJson() throws Exception
    {
        String requestBody = """
            {
                "email": "not-an-email"
            }
            """;

        this.mockMvc.perform(post(VERIFICATION_LINK_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.detail").isNotEmpty())
            .andExpect(jsonPath("$.instance").value(VERIFICATION_LINK_URL));

        verifyNoInteractions(this.registrationService);
    }

    @Test
    void requestVerificationLink_withMissingBody_returnsBadRequestProblemInJson() throws Exception
    {
        this.mockMvc.perform(post(VERIFICATION_LINK_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.detail").isNotEmpty())
            .andExpect(jsonPath("$.instance").value(VERIFICATION_LINK_URL));

        verifyNoInteractions(this.registrationService);
    }

    private ErrorResponseException createEmailTakenException()
    {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
            HttpStatus.CONFLICT,
            "An account with this email already exists.");

        return new ErrorResponseException(HttpStatus.CONFLICT, problemDetail, null);
    }
}
