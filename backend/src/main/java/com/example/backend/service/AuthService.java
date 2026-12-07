package com.example.backend.service;

import com.example.backend.model.dto.request.ClientRequestDto;
import com.example.backend.model.dto.request.LoginRequestDto;
import com.example.backend.model.dto.response.basic.ClientResponseBasicDto;
import com.example.backend.model.dto.response.detail.ClientResponseDetailDto;

public interface AuthService {
    ClientResponseDetailDto registerClient(ClientRequestDto clientRequestDto);
    ClientResponseBasicDto loginClient(LoginRequestDto loginRequestDto);
    ClientResponseDetailDto profileClient(String email);
}
