package com.nhlstenden.streamflix.error;

import com.nhlstenden.streamflix.catalogue.TitleNotFoundException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.InvalidMediaTypeException;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler
{
    private static final Logger LOGGER = LoggerFactory.getLogger(ApiExceptionHandler.class);
    private static final String AUTHENTICATION_REQUIRED_DETAIL = "Authentication is required.";
    private static final String ACCESS_DENIED_DETAIL = "You do not have permission to do this.";
    private static final String UNEXPECTED_ERROR_DETAIL = "An unexpected error occurred.";

    @ExceptionHandler(TitleNotFoundException.class)
    public ResponseEntity<Object> handleTitleNotFoundException(TitleNotFoundException exception, WebRequest request)
    {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
            HttpStatus.NOT_FOUND,
            exception.getMessage());

        return this.handleExceptionInternal(
            exception,
            problemDetail,
            new HttpHeaders(),
            HttpStatus.NOT_FOUND,
            request);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Object> handleAuthenticationException(
        AuthenticationException exception,
        WebRequest request)
    {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
            HttpStatus.UNAUTHORIZED,
            AUTHENTICATION_REQUIRED_DETAIL);

        return this.handleExceptionInternal(
            exception,
            problemDetail,
            new HttpHeaders(),
            HttpStatus.UNAUTHORIZED,
            request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Object> handleAccessDeniedException(
        AccessDeniedException exception,
        WebRequest request)
    {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
            HttpStatus.FORBIDDEN,
            ACCESS_DENIED_DETAIL);

        return this.handleExceptionInternal(
            exception,
            problemDetail,
            new HttpHeaders(),
            HttpStatus.FORBIDDEN,
            request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUnexpectedException(Exception exception, WebRequest request)
    {
        LOGGER.error("Unhandled exception while processing request", exception);

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
            HttpStatus.INTERNAL_SERVER_ERROR,
            UNEXPECTED_ERROR_DETAIL);

        return this.handleExceptionInternal(
            exception,
            problemDetail,
            new HttpHeaders(),
            HttpStatus.INTERNAL_SERVER_ERROR,
            request);
    }

    @Override
    protected ResponseEntity<Object> createResponseEntity(
        Object body,
        HttpHeaders headers,
        HttpStatusCode statusCode,
        WebRequest request)
    {
        if (body instanceof ProblemDetail && (headers == null || headers.getContentType() == null))
        {
            HttpHeaders responseHeaders = new HttpHeaders();

            if (headers != null)
            {
                responseHeaders.putAll(headers);
            }

            responseHeaders.setContentType(this.resolveProblemContentType(request));

            return super.createResponseEntity(body, responseHeaders, statusCode, request);
        }

        return super.createResponseEntity(body, headers, statusCode, request);
    }

    private MediaType resolveProblemContentType(WebRequest request)
    {
        String[] acceptHeaderValues = request.getHeaderValues(HttpHeaders.ACCEPT);

        if (acceptHeaderValues == null)
        {
            return MediaType.APPLICATION_PROBLEM_JSON;
        }

        List<MediaType> acceptedMediaTypes;

        try
        {
            acceptedMediaTypes = MediaType.parseMediaTypes(Arrays.asList(acceptHeaderValues));
        }
        catch (InvalidMediaTypeException exception)
        {
            return MediaType.APPLICATION_PROBLEM_JSON;
        }

        MimeTypeUtils.sortBySpecificity(acceptedMediaTypes);
        acceptedMediaTypes.sort(Comparator.comparingDouble(MediaType::getQualityValue).reversed());

        for (MediaType mediaType : acceptedMediaTypes)
        {
            if (mediaType.getQualityValue() == 0.0)
            {
                continue;
            }

            if (mediaType.isWildcardType()
                || MediaType.APPLICATION_JSON.isCompatibleWith(mediaType)
                || MediaType.APPLICATION_PROBLEM_JSON.isCompatibleWith(mediaType))
            {
                return MediaType.APPLICATION_PROBLEM_JSON;
            }

            if (MediaType.APPLICATION_XML.isCompatibleWith(mediaType)
                || MediaType.TEXT_XML.isCompatibleWith(mediaType)
                || MediaType.APPLICATION_PROBLEM_XML.isCompatibleWith(mediaType))
            {
                return MediaType.APPLICATION_PROBLEM_XML;
            }
        }

        return MediaType.APPLICATION_PROBLEM_JSON;
    }
}
