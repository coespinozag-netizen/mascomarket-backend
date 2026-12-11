package cl.duoc.mascomarket.service;

import cl.duoc.mascomarket.dto.AuthDtos.AuthResponse;
import cl.duoc.mascomarket.dto.AuthDtos.LoginRequest;
import cl.duoc.mascomarket.dto.AuthDtos.RegisterRequest;
import cl.duoc.mascomarket.dto.UserDtos.UsuarioResponse;
import cl.duoc.mascomarket.entity.Role;
import cl.duoc.mascomarket.entity.User;
import cl.duoc.mascomarket.exception.ApiException;
import cl.duoc.mascomarket.repository.RoleRepository;
import cl.duoc.mascomarket.repository.UserRepository;
import cl.duoc.mascomarket.security.AuthUser;
import cl.duoc.mascomarket.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    private final String dummyHash;

    public AuthService(UserRepository userRepository, RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.dummyHash = passwordEncoder.encode("dummy-password-no-usar");
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        Optional<User> user = userRepository.findByEmail(User.normalizeEmail(req.email()));
        boolean matches = passwordEncoder.matches(req.password(), user.map(User::getPassword).orElse(dummyHash));
        if (user.isEmpty() || !matches) {
            throw ApiException.unauthorized("Credenciales inválidas");
        }
        return new AuthResponse(jwtService.generate(user.get()), UsuarioResponse.from(user.get()));
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String email = User.normalizeEmail(req.email());
        if (userRepository.existsByEmail(email)) {
            throw ApiException.conflict("El email ya está registrado");
        }
        Role role = roleRepository.findByName(Role.CLIENTE)
                .orElseThrow(() -> new IllegalStateException("Falta el rol CLIENTE"));
        User user = new User();
        user.setName(req.nombre().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setRole(role);
        userRepository.save(user);
        return new AuthResponse(jwtService.generate(user), UsuarioResponse.from(user));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse me(AuthUser me) {
        return userRepository.findById(me.id())
                .map(UsuarioResponse::from)
                .orElseThrow(() -> ApiException.unauthorized("Usuario no existe"));
    }
}
