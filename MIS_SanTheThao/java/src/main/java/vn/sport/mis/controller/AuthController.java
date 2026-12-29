package vn.sport.mis.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import vn.sport.mis.dto.AuthDtos.*;
import vn.sport.mis.service.AuthService;

import java.util.List;
import java.util.Map;

@RestController
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/api/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "service", "sport-court-api");
    }

    @PostMapping("/api/auth/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    @GetMapping("/api/auth/me")
    public UserDto me() {
        return authService.me();
    }

    @GetMapping("/api/users")
    public List<UserDto> listUsers() {
        return authService.listUsers();
    }

    @GetMapping("/api/users/managers")
    public List<UserDto> listManagers() {
        return authService.listActiveManagers();
    }

    @PostMapping("/api/users")
    @ResponseStatus(HttpStatus.CREATED)
    public UserDto createUser(@Valid @RequestBody CreateUserRequest req) {
        return authService.createUser(req);
    }

    @PatchMapping("/api/users/{id}/status")
    public UserDto toggleStatus(@PathVariable Integer id, @RequestParam boolean trangThai) {
        return authService.toggleStatus(id, trangThai);
    }

    @PostMapping("/api/auth/change-password")
    public Map<String, String> changePassword(@Valid @RequestBody ChangePasswordRequest req) {
        authService.changePassword(req);
        return Map.of("message", "Đổi mật khẩu thành công.");
    }

    @GetMapping("/api/roles")
    public List<VaiTroDto> listRoles() {
        return authService.listRoles();
    }
}
