package com.nhlstenden.streamflix.openapi;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.security.SecurityScheme;
import java.util.Map;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration
{
    public static final String BEARER_SCHEME_NAME = "bearerAuth";
    private static final String PROBLEM_SCHEMA_NAME = "ProblemDetail";

    @Bean
    public OpenAPI streamflixOpenApi()
    {
        Info info = new Info()
            .title("StreamFlix API")
            .version("v1")
            .description("REST API for the StreamFlix streaming service. "
                + "Every endpoint accepts and returns JSON or XML. "
                + "Errors are returned as RFC 9457 problem details.");

        SecurityScheme bearerScheme = new SecurityScheme()
            .type(SecurityScheme.Type.HTTP)
            .scheme("bearer")
            .bearerFormat("JWT")
            .description("Log in with POST /v1/auth/login and paste the token from the response here.");

        Components components = new Components()
            .addSecuritySchemes(BEARER_SCHEME_NAME, bearerScheme)
            .addSchemas(PROBLEM_SCHEMA_NAME, this.createProblemSchema());

        return new OpenAPI()
            .info(info)
            .components(components);
    }

    @Bean
    public OperationCustomizer problemDetailErrorCustomizer()
    {
        return (operation, handlerMethod) ->
        {
            for (Map.Entry<String, ApiResponse> response : operation.getResponses().entrySet())
            {
                if (response.getKey().startsWith("4"))
                {
                    response.getValue().setContent(this.createProblemContent());
                }
            }

            return operation;
        };
    }

    private Schema<Object> createProblemSchema()
    {
        Schema<Object> problemSchema = new ObjectSchema();
        problemSchema.addProperty("type", new StringSchema().example("about:blank"));
        problemSchema.addProperty("title", new StringSchema().example("Not Found"));
        problemSchema.addProperty("status", new IntegerSchema().example(404));
        problemSchema.addProperty("detail", new StringSchema().example("This title was not found."));
        problemSchema.addProperty("instance", new StringSchema().example("/v1/titles/99"));

        return problemSchema;
    }

    private Content createProblemContent()
    {
        Schema<Object> problemReference = new Schema<>();
        problemReference.set$ref("#/components/schemas/" + PROBLEM_SCHEMA_NAME);

        MediaType problemMediaType = new MediaType().schema(problemReference);

        return new Content()
            .addMediaType("application/problem+json", problemMediaType)
            .addMediaType("application/problem+xml", problemMediaType);
    }
}
