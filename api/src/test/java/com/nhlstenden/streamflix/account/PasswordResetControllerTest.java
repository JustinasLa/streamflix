package com.nhlstenden.streamflix.account;

import com.nhlstenden.streamflix.security.SecurityConfiguration;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.xpath;

@WebMvcTest(PasswordResetController.class)
@Import(SecurityConfiguration.class)
@TestPropertySource(properties = "streamflix.jwt.secret=test-jwt-secret-key-at-least-32-bytes-long")
class PasswordResetControllerTest
{
    private static final String RESET_REQUEST_URL = "/v1/auth/password-reset-request";
    private static final String RESET_PASSWORD_URL = "/v1/auth/password-reset";
    private static final String RESET_REQUESTED_MESSAGE =
        "If this email has an account, a reset link has been sent.";
    private static final String PASSWORD_CHANGED_MESSAGE =
        "Password changed. You can now log in.";
    private static final Map<String, String> PROBLEM_NAMESPACES = Map.of(
        "problem", "urn:ietf:rfc:7807"
    );

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PasswordResetService passwordResetService;

    @Test
    void requestPasswordReset_withValidJson_returnsAcceptedInJson() throws Exception
    {
        this.mockMvc.perform(post(RESET_REQUEST_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"user@example.com\"}"))
            .andExpect(status().isAccepted())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.message").value(RESET_REQUESTED_MESSAGE));

        verify(this.passwordResetService).requestReset("user@example.com");
    }

    @Test
    void requestPasswordReset_withValidXml_returnsAcceptedInXml() throws Exception
    {
        this.mockMvc.perform(post(RESET_REQUEST_URL)
                .contentType(MediaType.APPLICATION_XML)
                .accept(MediaType.APPLICATION_XML)
                .content("<passwordResetRequest><email>user@example.com</email></passwordResetRequest>"))
            .andExpect(status().isAccepted())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
            .andExpect(xpath("/message/message").string(RESET_REQUESTED_MESSAGE));

        verify(this.passwordResetService).requestReset("user@example.com");
    }

    @Test
    void requestPasswordReset_withDifferentValidEmails_returnsSameAcceptedBody() throws Exception
    {
        MvcResult firstResult = this.mockMvc.perform(post(RESET_REQUEST_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"existing@example.com\"}"))
            .andExpect(status().isAccepted())
            .andReturn();

        MvcResult secondResult = this.mockMvc.perform(post(RESET_REQUEST_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"unknown@example.com\"}"))
            .andExpect(status().isAccepted())
            .andReturn();

        assertEquals(
            firstResult.getResponse().getContentAsString(),
            secondResult.getResponse().getContentAsString());
        verify(this.passwordResetService).requestReset("existing@example.com");
        verify(this.passwordResetService).requestReset("unknown@example.com");
    }

    @Test
    void requestPasswordReset_withInvalidEmail_returnsBadRequestProblemInJson() throws Exception
    {
        this.mockMvc.perform(post(RESET_REQUEST_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"not-an-email\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.detail").isNotEmpty())
            .andExpect(jsonPath("$.instance").value(RESET_REQUEST_URL));

        verifyNoInteractions(this.passwordResetService);
    }

    @Test
    void requestPasswordReset_withInvalidEmail_returnsBadRequestProblemInXml() throws Exception
    {
        this.mockMvc.perform(post(RESET_REQUEST_URL)
                .contentType(MediaType.APPLICATION_XML)
                .accept(MediaType.APPLICATION_XML)
                .content("<passwordResetRequest><email>not-an-email</email></passwordResetRequest>"))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_XML))
            .andExpect(xpath("/problem:problem/problem:status", PROBLEM_NAMESPACES).string("400"))
            .andExpect(xpath("/problem:problem/problem:title", PROBLEM_NAMESPACES).string("Bad Request"))
            .andExpect(xpath("/problem:problem/problem:detail", PROBLEM_NAMESPACES)
                .string(not(emptyOrNullString())))
            .andExpect(xpath("/problem:problem/problem:instance", PROBLEM_NAMESPACES).string(RESET_REQUEST_URL));

        verifyNoInteractions(this.passwordResetService);
    }

    @Test
    void requestPasswordReset_withMissingBody_returnsBadRequestProblemInJson() throws Exception
    {
        this.mockMvc.perform(post(RESET_REQUEST_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.detail").isNotEmpty())
            .andExpect(jsonPath("$.instance").value(RESET_REQUEST_URL));

        verifyNoInteractions(this.passwordResetService);
    }

    @Test
    void resetPassword_withValidJson_returnsOkInJson() throws Exception
    {
        this.mockMvc.perform(post(RESET_PASSWORD_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content("{\"token\":\"reset-token\",\"newPassword\":\"newpass1\"}"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.message").value(PASSWORD_CHANGED_MESSAGE));

        verify(this.passwordResetService).resetPassword("reset-token", "newpass1");
    }

    @Test
    void resetPassword_withValidXml_returnsOkInXml() throws Exception
    {
        this.mockMvc.perform(post(RESET_PASSWORD_URL)
                .contentType(MediaType.APPLICATION_XML)
                .accept(MediaType.APPLICATION_XML)
                .content("<newPasswordRequest><token>reset-token</token>"
                    + "<newPassword>newpass1</newPassword></newPasswordRequest>"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
            .andExpect(xpath("/message/message").string(PASSWORD_CHANGED_MESSAGE));

        verify(this.passwordResetService).resetPassword("reset-token", "newpass1");
    }

    @Test
    void resetPassword_withSevenCharacterPassword_returnsBadRequestProblemInJson() throws Exception
    {
        this.mockMvc.perform(post(RESET_PASSWORD_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content("{\"token\":\"reset-token\",\"newPassword\":\"1234567\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.detail").isNotEmpty())
            .andExpect(jsonPath("$.instance").value(RESET_PASSWORD_URL));

        verifyNoInteractions(this.passwordResetService);
    }

    @Test
    void resetPassword_withSeventyThreeCharacterPassword_returnsBadRequestProblemInJson() throws Exception
    {
        String tooLongPassword = "a".repeat(73);

        this.mockMvc.perform(post(RESET_PASSWORD_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content("{\"token\":\"reset-token\",\"newPassword\":\"" + tooLongPassword + "\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.detail").isNotEmpty())
            .andExpect(jsonPath("$.instance").value(RESET_PASSWORD_URL));

        verifyNoInteractions(this.passwordResetService);
    }

    @Test
    void resetPassword_withBlankToken_returnsBadRequestProblemInJson() throws Exception
    {
        this.mockMvc.perform(post(RESET_PASSWORD_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content("{\"token\":\"   \",\"newPassword\":\"validpass\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.detail").isNotEmpty())
            .andExpect(jsonPath("$.instance").value(RESET_PASSWORD_URL));

        verifyNoInteractions(this.passwordResetService);
    }

    @Test
    void resetPassword_withMissingBody_returnsBadRequestProblemInJson() throws Exception
    {
        this.mockMvc.perform(post(RESET_PASSWORD_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.detail").isNotEmpty())
            .andExpect(jsonPath("$.instance").value(RESET_PASSWORD_URL));

        verifyNoInteractions(this.passwordResetService);
    }

    @Test
    void resetPassword_withInvalidToken_returnsBadRequestProblemInJson() throws Exception
    {
        doThrow(new AccountTokenException("INVALID_TOKEN"))
            .when(this.passwordResetService)
            .resetPassword("bad-token", "validpass");

        this.mockMvc.perform(post(RESET_PASSWORD_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content("{\"token\":\"bad-token\",\"newPassword\":\"validpass\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.detail").value("This link is not valid."))
            .andExpect(jsonPath("$.instance").value(RESET_PASSWORD_URL));
    }

    @Test
    void resetPassword_withInvalidToken_returnsBadRequestProblemInXml() throws Exception
    {
        doThrow(new AccountTokenException("INVALID_TOKEN"))
            .when(this.passwordResetService)
            .resetPassword("bad-token", "validpass");

        this.mockMvc.perform(post(RESET_PASSWORD_URL)
                .contentType(MediaType.APPLICATION_XML)
                .accept(MediaType.APPLICATION_XML)
                .content("<newPasswordRequest><token>bad-token</token>"
                    + "<newPassword>validpass</newPassword></newPasswordRequest>"))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_XML))
            .andExpect(xpath("/problem:problem/problem:status", PROBLEM_NAMESPACES).string("400"))
            .andExpect(xpath("/problem:problem/problem:title", PROBLEM_NAMESPACES).string("Bad Request"))
            .andExpect(xpath("/problem:problem/problem:detail", PROBLEM_NAMESPACES)
                .string("This link is not valid."))
            .andExpect(xpath("/problem:problem/problem:instance", PROBLEM_NAMESPACES).string(RESET_PASSWORD_URL));
    }

    @Test
    void resetPassword_withUsedToken_returnsBadRequestProblemInJson() throws Exception
    {
        doThrow(new AccountTokenException("TOKEN_USED"))
            .when(this.passwordResetService)
            .resetPassword("used-token", "validpass");

        this.mockMvc.perform(post(RESET_PASSWORD_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content("{\"token\":\"used-token\",\"newPassword\":\"validpass\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.detail").value("This link has already been used."))
            .andExpect(jsonPath("$.instance").value(RESET_PASSWORD_URL));
    }

    @Test
    void resetPassword_withUsedToken_returnsBadRequestProblemInXml() throws Exception
    {
        doThrow(new AccountTokenException("TOKEN_USED"))
            .when(this.passwordResetService)
            .resetPassword("used-token", "validpass");

        this.mockMvc.perform(post(RESET_PASSWORD_URL)
                .contentType(MediaType.APPLICATION_XML)
                .accept(MediaType.APPLICATION_XML)
                .content("<newPasswordRequest><token>used-token</token>"
                    + "<newPassword>validpass</newPassword></newPasswordRequest>"))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_XML))
            .andExpect(xpath("/problem:problem/problem:status", PROBLEM_NAMESPACES).string("400"))
            .andExpect(xpath("/problem:problem/problem:title", PROBLEM_NAMESPACES).string("Bad Request"))
            .andExpect(xpath("/problem:problem/problem:detail", PROBLEM_NAMESPACES)
                .string("This link has already been used."))
            .andExpect(xpath("/problem:problem/problem:instance", PROBLEM_NAMESPACES).string(RESET_PASSWORD_URL));
    }

    @Test
    void resetPassword_withExpiredToken_returnsBadRequestProblemInJson() throws Exception
    {
        doThrow(new AccountTokenException("TOKEN_EXPIRED"))
            .when(this.passwordResetService)
            .resetPassword("expired-token", "validpass");

        this.mockMvc.perform(post(RESET_PASSWORD_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content("{\"token\":\"expired-token\",\"newPassword\":\"validpass\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.detail").value("This link has expired."))
            .andExpect(jsonPath("$.instance").value(RESET_PASSWORD_URL));
    }

    @Test
    void resetPassword_withExpiredToken_returnsBadRequestProblemInXml() throws Exception
    {
        doThrow(new AccountTokenException("TOKEN_EXPIRED"))
            .when(this.passwordResetService)
            .resetPassword("expired-token", "validpass");

        this.mockMvc.perform(post(RESET_PASSWORD_URL)
                .contentType(MediaType.APPLICATION_XML)
                .accept(MediaType.APPLICATION_XML)
                .content("<newPasswordRequest><token>expired-token</token>"
                    + "<newPassword>validpass</newPassword></newPasswordRequest>"))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_XML))
            .andExpect(xpath("/problem:problem/problem:status", PROBLEM_NAMESPACES).string("400"))
            .andExpect(xpath("/problem:problem/problem:title", PROBLEM_NAMESPACES).string("Bad Request"))
            .andExpect(xpath("/problem:problem/problem:detail", PROBLEM_NAMESPACES)
                .string("This link has expired."))
            .andExpect(xpath("/problem:problem/problem:instance", PROBLEM_NAMESPACES).string(RESET_PASSWORD_URL));
    }
}
