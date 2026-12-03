package br.pucminas.prisma.controller;

import br.pucminas.prisma.dto.LoginRequest;
import br.pucminas.prisma.dto.LoginResponse;
import br.pucminas.prisma.dto.UsuarioDTO;
import br.pucminas.prisma.security.UsuarioAutenticado;
import br.pucminas.prisma.service.AuthService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/** Login e dados do usuário logado. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public UsuarioDTO me(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return authService.me(usuario);
    }
}
