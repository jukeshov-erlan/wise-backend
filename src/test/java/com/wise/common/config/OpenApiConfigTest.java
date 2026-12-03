package com.wise.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class OpenApiConfigTest {

    private final OpenApiConfig config = new OpenApiConfig();

    @Test
    void openApi_hasWiseInfo() {
        OpenAPI openApi = config.openAPI();

        assertThat(openApi.getInfo().getTitle()).isEqualTo("WISE API");
        assertThat(openApi.getInfo().getVersion()).isEqualTo("0.1.0");
        assertThat(openApi.getInfo().getDescription()).isNotBlank();
    }

    @Test
    void customizer_addsProblemDetailSchemaWithAllFields() {
        OpenAPI openApi = new OpenAPI();

        config.problemDetailCustomizer().customise(openApi);

        var schema = openApi.getComponents().getSchemas().get(OpenApiConfig.PROBLEM_DETAIL);
        assertThat(schema).isNotNull();
        assertThat(schema.getProperties())
                .containsOnlyKeys("type", "title", "status", "detail", "instance", "code", "errors");
    }

    @Test
    void customizer_attachesAllErrorResponsesToEveryOperation() {
        OpenAPI openApi = openApiWithOneEndpoint(new ApiResponses()
                .addApiResponse("200", new ApiResponse().description("OK")));

        config.problemDetailCustomizer().customise(openApi);

        ApiResponses responses = getResponses(openApi);
        assertThat(responses).containsKeys("200", "400", "404", "409", "422", "500");

        MediaType notFound = responses.get("404").getContent().get(OpenApiConfig.PROBLEM_JSON);
        assertThat(notFound.getSchema().get$ref()).isEqualTo("#/components/schemas/ProblemDetail");
        assertThat(exampleOf(notFound)).containsEntry("code", "NOT_FOUND").containsEntry("status", 404);

        MediaType validation = responses.get("422").getContent().get(OpenApiConfig.PROBLEM_JSON);
        assertThat(exampleOf(validation)).containsEntry("code", "VALIDATION_FAILED").containsKey("errors");
    }

    @Test
    void customizer_doesNotOverwriteResponseDescribedByEndpoint() {
        ApiResponse ownNotFound = new ApiResponse().description("Студент с таким id не найден");
        OpenAPI openApi = openApiWithOneEndpoint(new ApiResponses().addApiResponse("404", ownNotFound));

        config.problemDetailCustomizer().customise(openApi);

        assertThat(getResponses(openApi).get("404")).isSameAs(ownNotFound);
    }

    @Test
    void customizer_worksWhenThereAreNoEndpoints() {
        OpenAPI openApi = new OpenAPI();

        config.problemDetailCustomizer().customise(openApi);

        assertThat(openApi.getPaths()).isNull();
        assertThat(openApi.getComponents().getSchemas()).containsKey(OpenApiConfig.PROBLEM_DETAIL);
    }

    private OpenAPI openApiWithOneEndpoint(ApiResponses responses) {
        Operation operation = new Operation().responses(responses);
        return new OpenAPI().paths(new Paths().addPathItem("/test", new PathItem().get(operation)));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> exampleOf(MediaType mediaType) {
        return (Map<String, Object>) mediaType.getExample();
    }

    private ApiResponses getResponses(OpenAPI openApi) {
        return openApi.getPaths().get("/test").getGet().getResponses();
    }
}
