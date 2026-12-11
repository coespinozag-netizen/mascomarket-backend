package cl.duoc.mascomarket.service;

import cl.duoc.mascomarket.dto.UserDtos.RolResponse;
import cl.duoc.mascomarket.dto.UserDtos.UsuarioRequest;
import cl.duoc.mascomarket.dto.UserDtos.UsuarioResponse;
import cl.duoc.mascomarket.entity.Role;
import cl.duoc.mascomarket.entity.User;
import cl.duoc.mascomarket.exception.ApiException;
import cl.duoc.mascomarket.repository.OrderRepository;
import cl.duoc.mascomarket.repository.RoleRepository;
import cl.duoc.mascomarket.repository.UserRepository;
import cl.duoc.mascomarket.security.AuthUser;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final OrderRepository orderRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<UsuarioResponse> findAll() {
        return userRepository.findAll(Sort.by("name")).stream().map(UsuarioResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse findById(Long id) {
        return UsuarioResponse.from(get(id));
    }

    @Transactional(readOnly = true)
    public List<RolResponse> roles() {
        return roleRepository.findAll(Sort.by("name")).stream().map(RolResponse::from).toList();
    }

    public UsuarioResponse create(UsuarioRequest req) {
        if (req.password() == null || req.password().isBlank()) {
            throw ApiException.badRequest("La contraseña es obligatoria");
        }
        String email = User.normalizeEmail(req.email());
        if (userRepository.existsByEmail(email)) {
            throw ApiException.conflict("El email ya está registrado");
        }
        User user = new User();
        user.setName(req.nombre().trim());
        user.setEmail(email);
        user.setRole(findRole(req.rol()));
        user.setPassword(passwordEncoder.encode(req.password()));
        return UsuarioResponse.from(userRepository.save(user));
    }

    public UsuarioResponse update(Long id, UsuarioRequest req, AuthUser me) {
        User user = get(id);
        String email = User.normalizeEmail(req.email());
        if (userRepository.existsByEmailAndIdNot(email, id)) {
            throw ApiException.conflict("El email ya está registrado");
        }
        Role newRole = findRole(req.rol());
        if (user.isEmpleado() && !Role.EMPLEADO.equals(newRole.getName())) {
            if (user.getId().equals(me.id())) {
                throw ApiException.badRequest("No puedes quitarte el rol de empleado a ti mismo");
            }
            ensureNotLastAdmin();
        }
        user.setName(req.nombre().trim());
        user.setEmail(email);
        user.setRole(newRole);
        if (req.password() != null && !req.password().isBlank()) {
            user.setPassword(passwordEncoder.encode(req.password()));
        }
        return UsuarioResponse.from(user);
    }

    public void delete(Long id, AuthUser me) {
        if (id.equals(me.id())) {
            throw ApiException.badRequest("No puedes eliminar tu propia cuenta");
        }
        User user = get(id);
        if (user.isEmpleado()) {
            ensureNotLastAdmin();
        }
        if (orderRepository.existsByUser_Id(id)) {
            throw ApiException.conflict("El usuario tiene compras registradas; no se puede eliminar");
        }
        userRepository.delete(user);
    }

    private void ensureNotLastAdmin() {
        if (userRepository.countByRole_Name(Role.EMPLEADO) <= 1) {
            throw ApiException.badRequest("Debe existir al menos un empleado");
        }
    }

    private Role findRole(String name) {
        return roleRepository.findByName(name.trim().toUpperCase())
                .orElseThrow(() -> ApiException.badRequest("Rol inválido: " + name));
    }

    private User get(Long id) {
        return userRepository.findById(id).orElseThrow(() -> ApiException.notFound("Usuario no encontrado"));
    }
}
