package com.example.backend.service.impl;

import com.example.backend.exception.ConflictStateException;
import com.example.backend.exception.InvalidCredentialsException;
import com.example.backend.mapper.ClientMapper;
import com.example.backend.model.dto.request.ClientRequestDto;
import com.example.backend.model.dto.request.LoginRequestDto;
import com.example.backend.model.dto.response.basic.ClientResponseBasicDto;
import com.example.backend.model.dto.response.detail.ClientResponseDetailDto;
import com.example.backend.model.entity.Client;
import com.example.backend.model.entity.RolesEntity;
import com.example.backend.model.enums.Role;
import com.example.backend.repository.ClientRepository;
import com.example.backend.repository.RolesRepository;
import com.example.backend.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private static final Pattern BCRYPT_HASH =
            Pattern.compile("^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$");

    private final ClientRepository clientRepository;
    private final RolesRepository rolesRepository;
    private final ClientMapper clientMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Transactional
    @Override
    public ClientResponseDetailDto registerClient(ClientRequestDto clientRequestDto) {
     if(clientRepository.findByEmail(clientRequestDto.getEmail()).isPresent()){
        throw new ConflictStateException("Email already exists");
    }
     if(clientRepository.findByPhoneNumber(clientRequestDto.getPhoneNumber()).isPresent()) {
         throw new ConflictStateException("Phone number already exists");
     }
     String password = clientRequestDto.getPassword();
     if (password == null
             || password.isBlank()
             || password.length() < 8
             || !password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*@).{8,}$")) {
         throw new InvalidCredentialsException(
                 "Password must be at least 8 characters and contain an uppercase letter, a lowercase letter, a number, and @");
     }
     if(!password.equals(clientRequestDto.getConfirmPassword())){
         throw new InvalidCredentialsException("Password and confirm password do not match");
     }
     Client client = clientMapper.toEntity(clientRequestDto);
     client.setPassword(passwordEncoder.encode(password));
     RolesEntity clientRole = rolesRepository.findByName(Role.CLIENT)
             .orElseThrow(() -> new IllegalStateException("CLIENT role was not initialized"));
     client.setRole(clientRole);
     return clientMapper.toClientDetail(clientRepository.save(client));
}
    @Transactional
    @Override
    public ClientResponseBasicDto loginClient(LoginRequestDto request) {
        Client client = clientRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email"));
        String storedPassword = client.getPassword();
        boolean storedAsBcrypt = BCRYPT_HASH.matcher(storedPassword).matches();
        boolean passwordMatches = storedAsBcrypt
                ? passwordEncoder.matches(request.getPassword(), storedPassword)
                : storedPassword.equals(request.getPassword());

        if (!passwordMatches) {
            throw new InvalidCredentialsException("Invalid  password");
        }
        if (!storedAsBcrypt) {
            client.setPassword(passwordEncoder.encode(request.getPassword()));
            clientRepository.save(client);
        }
        return clientMapper.toClientBasic(client);
    }
     @Override
    @Transactional
    public ClientResponseDetailDto profileClient(String email) {
        Client client = clientRepository.findByEmail(email)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email"));
        return clientMapper.toClientDetail(client);
    }
}
