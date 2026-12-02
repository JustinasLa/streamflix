package com.nhlstenden.streamflix.account;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

public class AccountTokenException extends ErrorResponseException
{
    private static final String INVALID_TOKEN_RESULT = "INVALID_TOKEN";
    private static final String TOKEN_USED_RESULT = "TOKEN_USED";
    private static final String TOKEN_EXPIRED_RESULT = "TOKEN_EXPIRED";

    private static final String INVALID_TOKEN_DETAIL = "This link is not valid.";
    private static final String TOKEN_USED_DETAIL = "This link has already been used.";
    private static final String TOKEN_EXPIRED_DETAIL = "This link has expired.";

    public AccountTokenException(String procedureResult)
    {
        super(
            HttpStatus.BAD_REQUEST,
            ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, resolveDetail(procedureResult)),
            null);
    }

    private static String resolveDetail(String procedureResult)
    {
        if (INVALID_TOKEN_RESULT.equals(procedureResult))
        {
            return INVALID_TOKEN_DETAIL;
        }

        if (TOKEN_USED_RESULT.equals(procedureResult))
        {
            return TOKEN_USED_DETAIL;
        }

        if (TOKEN_EXPIRED_RESULT.equals(procedureResult))
        {
            return TOKEN_EXPIRED_DETAIL;
        }

        throw new IllegalArgumentException("Unexpected account token result: " + procedureResult);
    }
}
