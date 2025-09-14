package com.personalproject.suiteteam.Controller;

import com.personalproject.suiteteam.Model.SignInRequest;
import com.personalproject.suiteteam.Model.Users;
import com.personalproject.suiteteam.Service.JwtService;
import com.personalproject.suiteteam.Service.UserService;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;


@RestController
@AllArgsConstructor
public class UserController {


    private JwtService jwtService;
    private UserService userService;
    private AuthenticationManager authenticationManager;
    private PasswordEncoder passwordEncoder;

    @PostMapping
    public ResponseEntity<Users> createUser(@RequestBody Users users){
        Users savedUsers = userService.createUser(users);
        return ResponseEntity.ok(savedUsers);
    }

    @GetMapping("/welcome")
    public String welcome(){
        return "Hello";
    }
    @GetMapping("/notwelcome")
    public String notWelcome(){
        return "Not Welcome";
    }
    @GetMapping("/{id}")
    public ResponseEntity<Users> getUserById(@PathVariable Integer id) {
        Users users = userService.getUserById(id);
        return users == null ? ResponseEntity.status(404).build() : ResponseEntity.ok(userService.getUserById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Users> updateUser(@PathVariable Integer id, @RequestBody Users usersDetails) {
        return ResponseEntity.ok(userService.updateUser(id, usersDetails));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Integer id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/generateToken")
    public String authenticateAndGetToken(@RequestBody SignInRequest signInRequest){
        System.out.println(signInRequest.getEmail());
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(signInRequest.getEmail(),signInRequest.getPassword()));
        System.out.println("adfasdfsadfs");
        if(authentication.isAuthenticated()){
            System.out.println("Hadfadfadfjoas");
            return jwtService.generateToken(signInRequest.getEmail());
        } else{
            System.out.println("NOT FOUND");
            throw new UsernameNotFoundException("Invalid User");
        }
    }

    @PostMapping("/signup")
    public ResponseEntity<Users> signup (@RequestBody Users user){
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return ResponseEntity.ok(userService.createUser(user));
    }
}
