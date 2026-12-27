package com.example.authservice.user.admin.service;
import com.example.authservice.user.admin.dto.*;
import com.example.authservice.user.entity.*;
import com.example.authservice.user.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.*;
import java.nio.charset.StandardCharsets;
@Service
@Transactional
public class DriverService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder passwords;
    private final StringRedisTemplate redis;
    public DriverService(UserRepository users, RoleRepository roles, PasswordEncoder passwords, StringRedisTemplate redis) {
        this.users=users; this.roles=roles; this.passwords=passwords; this.redis=redis;
    }
    private boolean driver(User u) { return u.getUserRoles().stream().anyMatch(r -> r.getRole().isEnabled() && r.getRole().getCode().equals("DRIVER")); }
    private User find(Long id) { return users.findById(id).filter(this::driver).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Driver not found")); }
    private DriverResponse dto(User u) { return new DriverResponse(u.getId(),u.getFirstName(),u.getLastName(),u.getEmail(),u.getStatus(),u.getCreatedAt(),u.getUpdatedAt()); }
    public List<DriverResponse> list() { return users.findAll().stream().filter(this::driver).map(this::dto).toList(); }
    public DriverResponse get(Long id) { return dto(find(id)); }
    public DriverResponse create(CreateDriverRequest req) {
        String email=req.email().trim().toLowerCase(Locale.ROOT);
        if(users.existsByEmail(email)) throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already registered");
        if(req.password().getBytes(StandardCharsets.UTF_8).length>72) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Password exceeds 72 UTF-8 bytes");
        User u=new User(req.firstName(),req.lastName(),email,passwords.encode(req.password()),UserStatus.ACTIVE);
        u.assignRole(roles.findByCode("DRIVER").orElseThrow());
        return dto(users.saveAndFlush(u));
    }
    public DriverResponse update(Long id, UpdateDriverRequest req) {
        User u=find(id); String email=req.email().trim().toLowerCase(Locale.ROOT);
        if(users.findByEmail(email).filter(other -> !other.getId().equals(id)).isPresent()) throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already registered");
        u.setFirstName(req.firstName()); u.setLastName(req.lastName()); u.setEmail(email);
        return dto(users.saveAndFlush(u));
    }
    public DriverResponse status(Long id, UserStatus status) {
        User u=find(id); u.setStatus(status);
        String key="auth:blocked:"+id;
        redis.opsForValue().set(key,"1");
        String sessions="auth:tokens:"+id;
        var tokenIds=redis.opsForSet().members(sessions);
        if(tokenIds!=null) tokenIds.forEach(jti->redis.delete("auth:access:"+jti));
        redis.delete(sessions);
        DriverResponse result=dto(users.saveAndFlush(u));
        if(status==UserStatus.ACTIVE) redis.delete(key);
        return result;

    }
}
