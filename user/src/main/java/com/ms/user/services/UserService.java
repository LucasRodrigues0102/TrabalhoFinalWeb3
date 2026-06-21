package com.ms.user.services;

import com.ms.user.dtos.LoginRequestDto;
import com.ms.user.dtos.LoginResponseDto;
import com.ms.user.dtos.UpdateProfileDto;
import com.ms.user.dtos.UserRecordDto;
import com.ms.user.models.Role;
import com.ms.user.models.RoleName;
import com.ms.user.models.UserModel;
import com.ms.user.repositories.RoleRepository;
import com.ms.user.repositories.UserRepository;
import com.ms.user.security.JwtTokenService;
import com.ms.user.security.UserDetailsImpl;
import jakarta.transaction.Transactional;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;

    public UserService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtTokenService jwtTokenService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenService = jwtTokenService;
    }

    @Transactional
    public UserModel save(UserRecordDto dto) {
        var userModel = new UserModel();
        userModel.setName(dto.name());
        userModel.setEmail(dto.email());
        userModel.setPassword(passwordEncoder.encode(dto.password()));

        Role role = roleRepository.findByRoleName(RoleName.ROLE_CUSTOMER)
                .orElseGet(() -> roleRepository.save(new Role(RoleName.ROLE_CUSTOMER)));

        userModel.getRoles().add(role);
        userModel = userRepository.save(userModel);

        return userModel;
    }

    public LoginResponseDto login(LoginRequestDto dto) {
        var authToken = new UsernamePasswordAuthenticationToken(dto.email(), dto.password());
        var authentication = authenticationManager.authenticate(authToken);
        var userDetails = (UserDetailsImpl) authentication.getPrincipal();
        String token = jwtTokenService.generateToken(userDetails);
        return new LoginResponseDto(token);
    }

    @Transactional
    public UserModel updateProfile(String email, UpdateProfileDto dto) {
        UserModel user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado: " + email));

        user.setName(dto.name());

        Role role = roleRepository.findByRoleName(dto.role())
                .orElseGet(() -> roleRepository.save(new Role(dto.role())));

        user.setRoles(new HashSet<>());
        user.getRoles().add(role);

        return userRepository.save(user);
    }

    public UserModel findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado: " + email));
    }
}
