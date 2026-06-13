package com.taller.Ecoomerse.service;

import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.taller.Ecoomerse.dto.LoginRequestDTO;
import com.taller.Ecoomerse.dto.LoginResponseDTO;
import com.taller.Ecoomerse.dto.MessageResponseDTO;
import com.taller.Ecoomerse.dto.RefreshTokenResponseDTO;
import com.taller.Ecoomerse.dto.RegisterRequestDTO;
import com.taller.Ecoomerse.entity.User;
import com.taller.Ecoomerse.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository usersRepository;
    private final JwtService jwtService;

    public MessageResponseDTO register(RegisterRequestDTO request) {
        MessageResponseDTO response = new MessageResponseDTO();
        response.setMessage("Registro exitoso");

        if (usersRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException("Este nombre de usuario ya está en uso");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRolId(request.getRol());

        usersRepository.save(user);

        return response;
    }

    public LoginResponseDTO login(LoginRequestDTO request) {
        LoginResponseDTO response = new LoginResponseDTO();
        Optional<User> user = usersRepository.findByUsername(request.getUsername());

        if (user.isEmpty() && request.getUsername() != null) {
            response.setMessage("Este usuario no se encuentra registrado");
            return response;
        }

        User userFound = user.get();

        if (!passwordEncoder.matches(request.getPassword(), userFound.getPassword())) {
            throw new RuntimeException("Contraseña incorrecta");
        }

        // CORRECCIÓN AQUÍ: Quitamos el username duplicado y le pasamos el del request de Postman
        String jwt = jwtService.generateToken(userFound.getId(), userFound.getUsername(), request.getRol());

        response.setMessage("Inicio de sesión exitoso");
        response.setJwt(jwt);
        return response;
    }

    /**
     * Este método es para el refresco del token
     * @param token jwt viejo
     * @return nuevo token
     * @throws Exception 
     */
    public RefreshTokenResponseDTO refreshToken(String token) throws Exception {
        String jwt = jwtService.refreshToken(token);
        RefreshTokenResponseDTO response = new RefreshTokenResponseDTO();
        response.setMessage("ok");
        response.setJwt(jwt);
        return response;
    }
}
