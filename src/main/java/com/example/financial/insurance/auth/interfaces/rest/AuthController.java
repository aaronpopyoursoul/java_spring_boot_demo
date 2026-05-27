package com.example.financial.insurance.auth.interfaces.rest;

import com.example.financial.insurance.auth.application.AuthService;
import com.example.financial.insurance.auth.domain.entity.AppUserPrincipal;
import com.example.financial.insurance.auth.interfaces.dto.AuthCurrentUserRespDto;
import com.example.financial.insurance.auth.interfaces.dto.AuthLoginReqDto;
import com.example.financial.insurance.auth.interfaces.dto.AuthLoginRespDto;
import com.example.financial.insurance.common.EntityUtil;
import com.example.financial.insurance.common.ReturnMsg;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "JWT login and current-user session APIs")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(
            summary = "Login and receive JWT access token",
            description = "Public endpoint. Submit USERNAME and PASSWORD, then use the returned ACCESS_TOKEN as Bearer token for protected APIs.",
            security = {}
    )
    public ResponseEntity<ReturnMsg<AuthLoginRespDto>> login(@Valid @RequestBody AuthLoginReqDto reqDto, BindingResult bindingResult) {
        EntityUtil.validDto(bindingResult);
        return ResponseEntity.ok(ReturnMsg.success(authService.login(reqDto)));
    }

    @GetMapping("/me")
    @Operation(
            summary = "Get current authenticated user",
            description = "Protected endpoint. Returns username, display name, and roles restored from the current Bearer token.",
            security = {@SecurityRequirement(name = "bearerAuth")}
    )
    public ResponseEntity<ReturnMsg<AuthCurrentUserRespDto>> me(Authentication authentication) {
        AppUserPrincipal principal = (AppUserPrincipal) authentication.getPrincipal();
        return ResponseEntity.ok(ReturnMsg.success(authService.currentUser(principal)));
    }
}