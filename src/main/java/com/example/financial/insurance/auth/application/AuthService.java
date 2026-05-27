package com.example.financial.insurance.auth.application;

import com.example.financial.insurance.auth.domain.entity.AppUserEntity;
import com.example.financial.insurance.auth.domain.entity.AppUserPrincipal;
import com.example.financial.insurance.auth.infrastructure.repository.AppUserRepository;
import com.example.financial.insurance.auth.interfaces.dto.AuthCurrentUserRespDto;
import com.example.financial.insurance.auth.interfaces.dto.AuthLoginReqDto;
import com.example.financial.insurance.auth.interfaces.dto.AuthLoginRespDto;
import com.example.financial.insurance.auth.security.JwtTokenProvider;
import com.example.financial.insurance.common.code.ApiCode;
import com.example.financial.insurance.common.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder, JwtTokenProvider jwtTokenProvider) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public AuthLoginRespDto login(AuthLoginReqDto reqDto) {
        AppUserEntity user = appUserRepository.findByUsername(reqDto.getUsername())
                .orElseThrow(() -> new ApiException(ApiCode.INVALID_CREDENTIALS.getCode(), ApiCode.INVALID_CREDENTIALS.getMessage(), HttpStatus.UNAUTHORIZED));

        if (!user.isEnabled()) {
            throw new ApiException(ApiCode.USER_DISABLED.getCode(), ApiCode.USER_DISABLED.getMessage(), HttpStatus.FORBIDDEN);
        }
        if (!passwordEncoder.matches(reqDto.getPassword(), user.getPasswordHash())) {
            throw new ApiException(ApiCode.INVALID_CREDENTIALS.getCode(), ApiCode.INVALID_CREDENTIALS.getMessage(), HttpStatus.UNAUTHORIZED);
        }

        return AuthLoginRespDto.builder()
                .accessToken(jwtTokenProvider.generateToken(user.getUsername(), user.getDisplayName(), user.getRoles()))
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getExpirationSeconds())
                .username(user.getUsername())
                .displayName(user.getDisplayName())
                .roles(user.getRoles())
                .build();
    }

    public AuthCurrentUserRespDto currentUser(AppUserPrincipal principal) {
        return AuthCurrentUserRespDto.builder()
                .username(principal.getUsername())
                .displayName(principal.getDisplayName())
                .roles(principal.getRoles())
                .build();
    }
}