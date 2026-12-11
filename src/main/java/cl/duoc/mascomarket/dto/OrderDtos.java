package cl.duoc.mascomarket.dto;

import cl.duoc.mascomarket.entity.OrderItem;
import cl.duoc.mascomarket.entity.PurchaseOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.Instant;
import java.util.List;

public final class OrderDtos {
    private OrderDtos() {
    }

    @Schema(description = "Compra: productos, cantidades y despacho. Precio y total los calcula el servidor")
    public record OrdenRequest(
            @NotEmpty @Size(max = 50) List<@Valid ItemRequest> items,
            @Schema(example = "Av. Pajaritos 1234") @NotBlank @Size(min = 5, max = 150) String direccion,
            @Schema(example = "Maipú") @NotBlank @Size(max = 60) String comuna,
            @Schema(example = "+56 9 1234 5678")
            @NotBlank @Pattern(regexp = "^\\+?56\\s?9\\s?\\d{4}\\s?\\d{4}$", message = "formato +56 9 1234 5678")
            String telefono) {
    }

    @Schema(description = "Línea de compra")
    public record ItemRequest(
            @Schema(example = "1") @NotNull Long productoId,
            @Schema(example = "2", minimum = "1", maximum = "99") @NotNull @Min(1) @Max(99) Integer cantidad) {
    }

    @Schema(description = "Línea de una orden (precio congelado al momento de comprar)")
    public record ItemResponse(
            @Schema(example = "1") Long productoId,
            @Schema(example = "Snacks Dentales para Perro") String nombre,
            @Schema(example = "5990") Integer precioUnitario,
            @Schema(example = "2") Integer cantidad,
            @Schema(example = "11980") Integer subtotal) {
        public static ItemResponse from(OrderItem i) {
            return new ItemResponse(i.getProduct().getId(), i.getProductName(), i.getUnitPrice(),
                    i.getQuantity(), i.getUnitPrice() * i.getQuantity());
        }
    }

    @Schema(description = "Orden de compra")
    public record OrdenResponse(
            @Schema(example = "1") Long id,
            @Schema(example = "Cliente Demo") String cliente,
            @Schema(example = "cliente@mascomarket.cl") String email,
            @Schema(description = "Total en CLP calculado por el servidor", example = "11980") Integer total,
            @Schema(example = "2026-12-11T14:20:00Z") Instant fecha,
            @Schema(example = "Av. Pajaritos 1234") String direccion,
            @Schema(example = "Maipú") String comuna,
            @Schema(example = "+56 9 1234 5678") String telefono,
            List<ItemResponse> items) {
        public static OrdenResponse from(PurchaseOrder o) {
            return new OrdenResponse(o.getId(), o.getUser().getName(), o.getUser().getEmail(), o.getTotal(),
                    o.getCreatedAt(), o.getAddress(), o.getCommune(), o.getPhone(),
                    o.getItems().stream().map(ItemResponse::from).toList());
        }
    }
}
