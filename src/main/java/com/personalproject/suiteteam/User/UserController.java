package com.personalproject.suiteteam.User;

import com.personalproject.suiteteam.Jwt.JwtService;
import com.personalproject.suiteteam.Team.TeamMember;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;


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

    @PostMapping("/signin")
    public String authenticateAndGetToken(@RequestBody SignInRequest signInRequest){
        //System.out.println(signInRequest.getEmail());
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(signInRequest.getEmail(),signInRequest.getPassword()));
        if(authentication.isAuthenticated()){
            return jwtService.generateToken(signInRequest.getEmail());
        } else{
            System.out.println("NOT FOUND");
            throw new UsernameNotFoundException("Invalid User");
        }
    }

//    @PostMapping("/signin")
//    public ResponseEntity<?> signIn(@RequestBody SignInRequest signInRequest){
//        Authentication authentication = authenticationManager.authenticate(
//                new UsernamePasswordAuthenticationToken(signInRequest.getEmail(),signInRequest.getPassword()));
//
//        if(authentication.isAuthenticated()){
//            ResponseCookie cookie = ResponseCookie.from("authToken", jwtService.generateToken(signInRequest.getEmail()))
//                    .httpOnly(true)
//                    .secure(false) // Should be true in production (over HTTPS)
//                    .sameSite("None")
//                    .path("/")
//                    .maxAge(60 * 60 * 24) // 1 day
//                    .build();
//
//            return ResponseEntity.ok()
//                    .header(org.springframework.http.HttpHeaders.SET_COOKIE, cookie.toString())
//                    .body("Login successfully");
//        } else{
//            return ResponseEntity.status(401).body("Invalid Credentials");
//        }
//    }

    @PostMapping("/signup")
    public ResponseEntity<Users> signup (@RequestBody SignUpRequest user){
        System.out.println(user.getEmail());
        Users newUser = new Users();
        newUser.setName(user.getName());
        newUser.setEmail(user.getEmail());
        newUser.setPassword(passwordEncoder.encode(user.getPassword()));
        return ResponseEntity.ok(userService.createUser(newUser));
    }

    @GetMapping("/me")
    public ResponseEntity<UserDTO> getCurrentUser(@RequestHeader("Authorization") String authHeader) {

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        UserDTO userDTO = userService.getCurrentUser(authHeader);

        return ResponseEntity.ok(userDTO);
    }
}
