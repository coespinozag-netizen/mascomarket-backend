package cl.duoc.mascomarket.dto;

import cl.duoc.mascomarket.entity.Role;
import cl.duoc.mascomarket.entity.User;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class UserDtos {
    private UserDtos() {
    }

    @Schema(description = "Usuario (nunca incluye la contraseña)")
    public record UsuarioResponse(
            @Schema(example = "2") Long id,
            @Schema(example = "Cliente Demo") String nombre,
            @Schema(example = "cliente@mascomarket.cl") String email,
            @Schema(example = "CLIENTE", allowableValues = {"EMPLEADO", "CLIENTE"}) String rol) {
        public static UsuarioResponse from(User u) {
            return new UsuarioResponse(u.getId(), u.getName(), u.getEmail(), u.getRole().getName());
        }
    }

    @Schema(description = "Datos de usuario para el mantenedor (EMPLEADO)")
    public record UsuarioRequest(
            @Schema(example = "Pedro Soto") @NotBlank @Size(min = 3, max = 80) String nombre,
            @Schema(example = "pedro@mascomarket.cl") @NotBlank @Email @Size(max = 120) String email,
            @Schema(description = "Obligatoria al crear. Al editar, omitir o null para no cambiarla",
                    example = "Pedro12345", minLength = 8, maxLength = 72, nullable = true)
            @Size(min = 8, max = 72, message = "debe tener entre 8 y 72 caracteres") String password,
            @Schema(example = "EMPLEADO", allowableValues = {"EMPLEADO", "CLIENTE"}) @NotBlank String rol) {
    }

    @Schema(description = "Rol del sistema")
    public record RolResponse(
            @Schema(example = "1") Long id,
            @Schema(example = "EMPLEADO") String nombre) {
        public static RolResponse from(Role r) {
            return new RolResponse(r.getId(), r.getName());
        }
    }
}
