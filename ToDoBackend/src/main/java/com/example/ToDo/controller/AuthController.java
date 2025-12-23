package com.example.ToDo.controller;

import com.example.ToDo.models.User;
import com.example.ToDo.Utils.JwtUtil;
import com.example.ToDo.repository.UserRepository;
import com.example.ToDo.service.UserService;
import lombok.*;
import org.springframework.http.*;
//import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;


import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @PostMapping("/register")
    public  ResponseEntity<String> registerUser(@RequestBody Map<String, String> body){
          String email = body.get("email");
          String password =  passwordEncoder.encode(body.get("password"));

          if(userRepository.findByEmail(email).isPresent()){
              return new ResponseEntity<>("Email already Exists", HttpStatus.CONFLICT);
          }
          userService.createUser(User.builder().email(email).password(password).build());
          return new ResponseEntity<>("Successfully Registered", HttpStatus.CREATED);

    }
    @PostMapping("/login")
    public  ResponseEntity<?> loginUser(@RequestBody Map<String, String> body){
        String email = body.get("email");
        String password = body.get("password");
        var userOptional = userRepository.findByEmail(email);
        if(userOptional.isEmpty()){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid email");
        }
        var user = userOptional.get();
        if(!passwordEncoder.matches(password,user.getPassword())){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid email or password");
        }
        String token = jwtUtil.generateToken(email);
        return ResponseEntity.ok(Map.of("token", token));


    }

}
