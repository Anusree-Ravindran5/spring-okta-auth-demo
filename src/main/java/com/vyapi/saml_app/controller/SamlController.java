package com.vyapi.saml_app.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SamlController {

    @GetMapping("/")
    public String home(Authentication authentication) {
        return "SAML Login Success: " + authentication.getName();
    }
}