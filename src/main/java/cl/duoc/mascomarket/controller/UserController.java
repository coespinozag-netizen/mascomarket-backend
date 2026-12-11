package cl.duoc.mascomarket.controller;

import cl.duoc.mascomarket.dto.UserDtos.RolResponse;
import cl.duoc.mascomarket.dto.UserDtos.UsuarioRequest;
import cl.duoc.mascomarket.dto.UserDtos.UsuarioResponse;
import cl.duoc.mascomarket.security.AuthUser;
import cl.duoc.mascomarket.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Usuarios")
@ApiResponse(responseCode = "403", description = "Requiere rol EMPLEADO")
@RestController
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @Operation(summary = "Listar usuarios [EMPLEADO]")
    @ApiResponse(responseCode = "200", description = "Listado")
    @GetMapping("/api/usuarios")
    public List<UsuarioResponse> findAll() {
        return userService.findAll();
    }

    @Operation(summary = "Obtener un usuario [EMPLEADO]")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Encontrado"),
            @ApiResponse(responseCode = "404", description = "No existe")
    })
    @GetMapping("/api/usuarios/{id}")
    public UsuarioResponse findById(@Parameter(description = "ID del usuario", example = "2") @PathVariable Long id) {
        return userService.findById(id);
    }

    @Operation(summary = "Crear usuario [EMPLEADO]", description = "La contraseña es obligatoria al crear.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos, falta contraseña o rol inexistente"),
            @ApiResponse(responseCode = "409", description = "El email ya está registrado")
    })
    @PostMapping("/api/usuarios")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse create(@Valid @RequestBody UsuarioRequest req) {
        return userService.create(req);
    }

    @Operation(summary = "Editar usuario [EMPLEADO]",
            description = """
                    Si `password` viene null u omitido, se mantiene la actual. \
                    No puedes quitarte el rol EMPLEADO a ti mismo ni degradar al último administrador.""")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o regla de administradores"),
            @ApiResponse(responseCode = "404", description = "No existe"),
            @ApiResponse(responseCode = "409", description = "El email ya está registrado")
    })
    @PutMapping("/api/usuarios/{id}")
    public UsuarioResponse update(@Parameter(description = "ID del usuario", example = "2") @PathVariable Long id,
                               @Valid @RequestBody UsuarioRequest req,
                               @Parameter(hidden = true) @AuthenticationPrincipal AuthUser me) {
        return userService.update(id, req, me);
    }

    @Operation(summary = "Eliminar usuario [EMPLEADO]",
            description = "No puedes eliminarte a ti mismo, ni al último admin, ni a usuarios con compras.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Eliminado"),
            @ApiResponse(responseCode = "400", description = "Regla de administradores"),
            @ApiResponse(responseCode = "404", description = "No existe"),
            @ApiResponse(responseCode = "409", description = "Tiene compras registradas")
    })
    @DeleteMapping("/api/usuarios/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@Parameter(description = "ID del usuario", example = "2") @PathVariable Long id,
                       @Parameter(hidden = true) @AuthenticationPrincipal AuthUser me) {
        userService.delete(id, me);
    }

    @Operation(summary = "Listar roles [EMPLEADO]")
    @ApiResponse(responseCode = "200", description = "Listado")
    @GetMapping("/api/roles")
    public List<RolResponse> roles() {
        return userService.roles();
    }
}
