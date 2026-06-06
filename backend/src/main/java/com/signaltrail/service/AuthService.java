package com.signaltrail.service;
import com.signaltrail.dto.*;import com.signaltrail.entity.*;import com.signaltrail.repository.UserRepository;import com.signaltrail.security.JwtService;
import lombok.RequiredArgsConstructor;import org.springframework.security.crypto.password.PasswordEncoder;import org.springframework.stereotype.Service;
@Service @RequiredArgsConstructor
public class AuthService {
  private final UserRepository userRepository; private final PasswordEncoder passwordEncoder; private final JwtService jwtService;
  public AuthResponse register(RegisterRequest req){
    if (userRepository.existsByEmail(req.email())) throw new RuntimeException("Email already exists");
    var user = User.builder().email(req.email()).fullName(req.fullName()).password(passwordEncoder.encode(req.password())).role(Role.USER).build();
    userRepository.save(user);
    String token = jwtService.generate(user.getEmail(), user.getRole().name());
    return new AuthResponse(token, user.getEmail(), user.getRole().name());
  }
  public AuthResponse login(LoginRequest req){
    var user = userRepository.findByEmail(req.email()).orElseThrow(() -> new RuntimeException("Invalid credentials"));
    if (!passwordEncoder.matches(req.password(), user.getPassword())) throw new RuntimeException("Invalid credentials");
    return new AuthResponse(jwtService.generate(user.getEmail(), user.getRole().name()), user.getEmail(), user.getRole().name());
  }
}
