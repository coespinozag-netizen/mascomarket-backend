package cl.duoc.mascomarket.config;

import cl.duoc.mascomarket.exception.ErrorResponse;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.tags.Tag;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {
    public static final String BEARER = "bearerAuth";

    @Bean
    public OpenAPI mascomarketOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("MascoMarket API")
                        .version("1.0.0")
                        .description("""
                                API REST de la MascoMarket: autenticación JWT, usuarios, roles, \
                                productos para mascotas, categorías y órdenes de compra.

                                **Cómo probar endpoints protegidos**
                                1. Ejecuta `POST /api/auth/login` (el ejemplo ya trae el admin de prueba).
                                2. Copia el `token` de la respuesta.
                                3. Presiona **Authorize** 🔒 y pega solo el token (sin la palabra `Bearer`).

                                Usuarios de prueba (solo desarrollo): `empleado@mascomarket.cl / Empleado123` (EMPLEADO) \
                                y `cliente@mascomarket.cl / Cliente123` (CLIENTE).
                                """))
                .tags(List.of(
                        new Tag().name("Auth").description("Login, registro y usuario actual"),
                        new Tag().name("Productos").description("Productos para mascotas. Lectura pública, escritura EMPLEADO"),
                        new Tag().name("Categorías").description("Perros, gatos, accesorios... Lectura pública, escritura EMPLEADO"),
                        new Tag().name("Órdenes").description("Compras de los usuarios"),
                        new Tag().name("Usuarios").description("Mantenedor de usuarios y roles (solo EMPLEADO)")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER))
                .components(new Components().addSecuritySchemes(BEARER, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .description("Pega el token obtenido en /api/auth/login (sin 'Bearer ')")));
    }

    @Bean
    @SuppressWarnings({"rawtypes", "unchecked"})
    public OpenApiCustomizer errorResponsesCustomizer() {
        return openApi -> {
            ModelConverters.getInstance().read(ErrorResponse.class)
                    .forEach((name, schema) -> openApi.getComponents().addSchemas(name, schema));

            Content errorContent = new Content().addMediaType("application/json",
                    new MediaType().schema(new Schema().$ref("#/components/schemas/ErrorResponse")));

            if (openApi.getPaths() == null) return;
            openApi.getPaths().values().forEach(path -> path.readOperations().forEach(op -> {
                if (op.getSecurity() == null && !op.getResponses().containsKey("401")) {
                    op.getResponses().addApiResponse("401",
                            new ApiResponse().description("No autenticado: falta el token, es inválido o expiró"));
                }
                op.getResponses().forEach((code, response) -> {
                    if ((code.startsWith("4") || code.startsWith("5")) && response.getContent() == null) {
                        response.setContent(errorContent);
                    }
                });
            }));
        };
    }
}
