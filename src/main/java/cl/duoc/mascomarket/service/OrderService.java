package cl.duoc.mascomarket.service;

import cl.duoc.mascomarket.dto.OrderDtos.ItemRequest;
import cl.duoc.mascomarket.dto.OrderDtos.OrdenRequest;
import cl.duoc.mascomarket.dto.OrderDtos.OrdenResponse;
import cl.duoc.mascomarket.entity.OrderItem;
import cl.duoc.mascomarket.entity.Product;
import cl.duoc.mascomarket.entity.PurchaseOrder;
import cl.duoc.mascomarket.entity.User;
import cl.duoc.mascomarket.exception.ApiException;
import cl.duoc.mascomarket.repository.OrderRepository;
import cl.duoc.mascomarket.repository.ProductRepository;
import cl.duoc.mascomarket.repository.UserRepository;
import cl.duoc.mascomarket.security.AuthUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {
    private static final int MAX_POR_PRODUCTO = 99;

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public OrdenResponse create(AuthUser me, OrdenRequest req) {
        User user = userRepository.findById(me.id())
                .orElseThrow(() -> ApiException.unauthorized("Usuario no existe"));

        Map<Long, Integer> cantidades = new TreeMap<>();
        for (ItemRequest item : req.items()) {
            cantidades.merge(item.productoId(), item.cantidad(), Integer::sum);
        }

        PurchaseOrder order = new PurchaseOrder();
        order.setUser(user);
        order.setAddress(req.direccion().trim());
        order.setCommune(req.comuna().trim());
        order.setPhone(req.telefono().trim());
        int total = 0;

        for (Map.Entry<Long, Integer> entry : cantidades.entrySet()) {
            int cantidad = entry.getValue();
            if (cantidad > MAX_POR_PRODUCTO) {
                throw ApiException.badRequest("Máximo " + MAX_POR_PRODUCTO + " unidades por producto");
            }
            Product product = productRepository.findByIdForUpdate(entry.getKey())
                    .orElseThrow(() -> ApiException.notFound("El producto " + entry.getKey() + " no existe"));
            if (product.getStock() < cantidad) {
                throw ApiException.conflict("Stock insuficiente para " + product.getName()
                        + " (quedan " + product.getStock() + ")");
            }
            product.setStock(product.getStock() - cantidad);

            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setProductName(product.getName());
            item.setUnitPrice(product.getPrice());
            item.setQuantity(cantidad);
            order.addItem(item);

            total = Math.addExact(total, Math.multiplyExact(product.getPrice(), cantidad));
        }

        order.setTotal(total);
        return OrdenResponse.from(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public List<OrdenResponse> mine(AuthUser me) {
        return orderRepository.findByUser_IdOrderByCreatedAtDesc(me.id()).stream().map(OrdenResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<OrdenResponse> findAll() {
        return orderRepository.findAllByOrderByCreatedAtDesc().stream().map(OrdenResponse::from).toList();
    }
}
