package cl.duoc.mascomarket.controller;

import cl.duoc.mascomarket.dto.CatalogDtos.ProductoRequest;
import cl.duoc.mascomarket.dto.CatalogDtos.ProductoResponse;
import cl.duoc.mascomarket.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Productos")
@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    @Operation(summary = "Listar productos", description = "Ordenados por id.")
    @SecurityRequirements
    @ApiResponse(responseCode = "200", description = "Listado")
    @GetMapping
    public List<ProductoResponse> findAll() {
        return productService.findAll();
    }

    @Operation(summary = "Obtener un producto")
    @SecurityRequirements
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Encontrado"),
            @ApiResponse(responseCode = "404", description = "No existe")
    })
    @GetMapping("/{id}")
    public ProductoResponse findById(@Parameter(description = "ID del producto", example = "1") @PathVariable Long id) {
        return productService.findById(id);
    }

    @Operation(summary = "Crear producto [EMPLEADO]")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o categoría inexistente"),
            @ApiResponse(responseCode = "403", description = "Requiere rol EMPLEADO"),
            @ApiResponse(responseCode = "409", description = "Ya existe un producto con ese nombre")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoResponse create(@Valid @RequestBody ProductoRequest req) {
        return productService.create(req);
    }

    @Operation(summary = "Editar producto [EMPLEADO]")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o categoría inexistente"),
            @ApiResponse(responseCode = "403", description = "Requiere rol EMPLEADO"),
            @ApiResponse(responseCode = "404", description = "No existe"),
            @ApiResponse(responseCode = "409", description = "Ya existe un producto con ese nombre")
    })
    @PutMapping("/{id}")
    public ProductoResponse update(@Parameter(description = "ID del producto", example = "1") @PathVariable Long id,
                                  @Valid @RequestBody ProductoRequest req) {
        return productService.update(id, req);
    }

    @Operation(summary = "Eliminar producto [EMPLEADO]",
            description = "No se puede eliminar si tiene ventas: en ese caso dejar su stock en 0.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Eliminado"),
            @ApiResponse(responseCode = "403", description = "Requiere rol EMPLEADO"),
            @ApiResponse(responseCode = "404", description = "No existe"),
            @ApiResponse(responseCode = "409", description = "Tiene ventas registradas")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@Parameter(description = "ID del producto", example = "1") @PathVariable Long id) {
        productService.delete(id);
    }
}
