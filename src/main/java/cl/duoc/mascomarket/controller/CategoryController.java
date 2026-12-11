package cl.duoc.mascomarket.controller;

import cl.duoc.mascomarket.dto.CatalogDtos.CategoriaRequest;
import cl.duoc.mascomarket.dto.CatalogDtos.CategoriaResponse;
import cl.duoc.mascomarket.service.CategoryService;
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

@Tag(name = "Categorías")
@RestController
@RequestMapping("/api/categorias")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;

    @Operation(summary = "Listar categorías", description = "Ordenadas por id.")
    @SecurityRequirements
    @ApiResponse(responseCode = "200", description = "Listado")
    @GetMapping
    public List<CategoriaResponse> findAll() {
        return categoryService.findAll();
    }

    @Operation(summary = "Obtener una categoría")
    @SecurityRequirements
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Encontrado"),
            @ApiResponse(responseCode = "404", description = "No existe")
    })
    @GetMapping("/{id}")
    public CategoriaResponse findById(@Parameter(description = "ID de la categoría", example = "1") @PathVariable Long id) {
        return categoryService.findById(id);
    }

    @Operation(summary = "Crear categoría [EMPLEADO]", description = "El nombre se guarda en minúsculas.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "403", description = "Requiere rol EMPLEADO"),
            @ApiResponse(responseCode = "409", description = "Ya existe una categoría con ese nombre")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoriaResponse create(@Valid @RequestBody CategoriaRequest req) {
        return categoryService.create(req);
    }

    @Operation(summary = "Editar categoría [EMPLEADO]")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "403", description = "Requiere rol EMPLEADO"),
            @ApiResponse(responseCode = "404", description = "No existe"),
            @ApiResponse(responseCode = "409", description = "Ya existe una categoría con ese nombre")
    })
    @PutMapping("/{id}")
    public CategoriaResponse update(@Parameter(description = "ID de la categoría", example = "1") @PathVariable Long id,
                                   @Valid @RequestBody CategoriaRequest req) {
        return categoryService.update(id, req);
    }

    @Operation(summary = "Eliminar categoría [EMPLEADO]", description = "No se puede eliminar si algún producto la usa.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Eliminado"),
            @ApiResponse(responseCode = "403", description = "Requiere rol EMPLEADO"),
            @ApiResponse(responseCode = "404", description = "No existe"),
            @ApiResponse(responseCode = "409", description = "Hay productos en esta categoría")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@Parameter(description = "ID de la categoría", example = "1") @PathVariable Long id) {
        categoryService.delete(id);
    }
}
