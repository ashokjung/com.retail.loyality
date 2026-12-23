package com.retail.loyality.controller;

import com.retail.loyality.config.Endpoints;
import com.retail.loyality.security.JwtTokenService;
import com.retail.loyality.security.request.JwtRequest;
import com.retail.loyality.security.response.JwtResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Authentication")
public class AuthenticationController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenService tokenService;

    public AuthenticationController(AuthenticationManager authenticationManager, JwtTokenService tokenService) {
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
    }

    @Operation(summary = "Exchange a username and password for a bearer token")
    @PostMapping(Endpoints.AUTHENTICATE)
    public JwtResponse authenticate(@RequestBody JwtRequest request) {
        var authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.username(), request.password()));
        return new JwtResponse(tokenService.generateToken(authentication.getName()));
    }
}
