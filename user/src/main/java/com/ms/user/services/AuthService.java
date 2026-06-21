package com.ms.user.services;

import com.ms.user.dtos.EmailDto;
import com.ms.user.dtos.LoginResponseDto;
import com.ms.user.models.Role;
import com.ms.user.models.RoleName;
import com.ms.user.models.UserModel;
import com.ms.user.producers.UserProducer;
import com.ms.user.repositories.RoleRepository;
import com.ms.user.repositories.UserRepository;
import com.ms.user.security.JwtTokenService;
import com.ms.user.security.UserDetailsImpl;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Random;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final CodigoCacheService codigoCacheService;
    private final UserProducer userProducer;
    private final JwtTokenService jwtTokenService;

    public AuthService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder,
                       CodigoCacheService codigoCacheService,
                       UserProducer userProducer,
                       JwtTokenService jwtTokenService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.codigoCacheService = codigoCacheService;
        this.userProducer = userProducer;
        this.jwtTokenService = jwtTokenService;
    }

    @Transactional
    public void requestCode(String email) {
        userRepository.findByEmail(email).orElseGet(() -> criarUsuarioTemporario(email));

        String codigo = String.format("%06d", new Random().nextInt(1000000));
        codigoCacheService.armazenar(email, codigo);

        var user = userRepository.findByEmail(email).get();
        var emailDto = new EmailDto();
        emailDto.setUserId(user.getUserId());
        emailDto.setEmailTo(email);
        emailDto.setSubject("Seu codigo de acesso");
        emailDto.setText("Seu codigo de acesso e: " + codigo + "\nEle expira em 5 minutos.");

        userProducer.publishMessageEmail(emailDto);
    }

    public LoginResponseDto verifyCode(String email, String codigo) {
        if (!codigoCacheService.validar(email, codigo)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Codigo invalido ou expirado");
        }
        codigoCacheService.remover(email);

        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario nao encontrado"));

        var userDetails = new UserDetailsImpl(user);
        String token = jwtTokenService.generateToken(userDetails);
        return new LoginResponseDto(token);
    }

    private UserModel criarUsuarioTemporario(String email) {
        Role role = roleRepository.findByRoleName(RoleName.ROLE_CUSTOMER)
                .orElseGet(() -> roleRepository.save(new Role(RoleName.ROLE_CUSTOMER)));

        var user = new UserModel();
        user.setEmail(email);
        user.setName("");
        user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
        user.getRoles().add(role);
        return userRepository.save(user);
    }
}
