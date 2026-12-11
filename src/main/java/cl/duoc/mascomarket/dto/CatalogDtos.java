package cl.duoc.mascomarket.dto;

import cl.duoc.mascomarket.entity.Category;
import cl.duoc.mascomarket.entity.Product;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public final class CatalogDtos {
    private CatalogDtos() {
    }

    @Schema(description = "Datos de una categoría")
    public record CategoriaRequest(
            @Schema(description = "En minúsculas y sin espacios", example = "aves")
            @NotBlank @Size(max = 30) @Pattern(regexp = "^[a-z0-9-]+$", message = "solo minúsculas, números y guiones")
            String nombre,
            @Schema(example = "🐦") @NotBlank @Size(max = 8) String icono) {
    }

    @Schema(description = "Categoría de productos")
    public record CategoriaResponse(
            @Schema(example = "1") Long id,
            @Schema(example = "perros") String nombre,
            @Schema(example = "🐶") String icono) {
        public static CategoriaResponse from(Category c) {
            return new CategoriaResponse(c.getId(), c.getName(), c.getIcon());
        }
    }

    @Schema(description = "Datos de un producto (crear o editar)")
    public record ProductoRequest(
            @Schema(example = "Cama para Gato") @NotBlank @Size(min = 3, max = 100) String nombre,
            @Schema(description = "Nombre de una categoría existente", example = "gatos") @NotBlank String categoria,
            @Schema(description = "Precio en CLP", example = "19990") @NotNull @Min(1) @Max(10_000_000) Integer precio,
            @Schema(example = "8") @NotNull @Min(0) @Max(100_000) Integer stock,

            @Schema(description = "URL https o ruta /img/...", example = "/img/productos/cama-perro.svg")
            @NotBlank @Size(max = 500)
            @Pattern(regexp = "^(https://\\S+|/img/\\S+)$", message = "debe ser una URL https o una ruta /img/...")
            String imagen,
            @Schema(example = "Cama acolchada y lavable para gatos.") @NotBlank @Size(min = 10, max = 500)
            String descripcion) {
    }

    @Schema(description = "Producto a la venta")
    public record ProductoResponse(
            @Schema(example = "1") Long id,
            @Schema(example = "Alimento Premium Perro Adulto 15 kg") String nombre,
            @Schema(example = "perros") String categoria,
            @Schema(example = "42990") Integer precio,
            @Schema(example = "12") Integer stock,
            @Schema(example = "/img/productos/alimento-perro.svg") String imagen,
            @Schema(example = "Alimento seco balanceado para perros adultos.") String descripcion) {
        public static ProductoResponse from(Product p) {
            return new ProductoResponse(p.getId(), p.getName(), p.getCategory().getName(), p.getPrice(),
                    p.getStock(), p.getImageUrl(), p.getDescription());
        }
    }
}
