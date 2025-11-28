package com.personalproject.suiteteam.User;

import com.personalproject.suiteteam.Jwt.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class UserService implements UserDetailsService {
    private final UserRepository userRepository;
    private final JwtService jwtService;


    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Fetch user from the database by email (username)
        Optional<Users> user = userRepository.findByEmail(username);

        if (user.isEmpty()) {
            throw new UsernameNotFoundException("User not found with email: " + username);
        }

        // Convert UserInfo to UserDetails (UserInfoDetails)
        Users users = user.get();
        // Convert "ROLE_USER,ROLE_ADMIN" → List<GrantedAuthority>
        List<GrantedAuthority> authorities = Arrays.stream(users.getRoles().split(","))
                .map(String::trim)
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());

        return new User(users.getEmail(), users.getPassword(), authorities);
    }

    public Users createUser(Users user){
        if(userRepository.existsByEmail(user.getEmail())){
            throw new IllegalArgumentException("Email already in use: " + user.getEmail());
        }
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public List<Users> getAllUser(){
        return userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Users getUserById(Integer id){
        return userRepository.findById(id)
                .orElse(null);
    }

    public Users updateUser(Integer id, Users usersData){
        Users users = getUserById(id);
        users.setPassword(usersData.getPassword());
        users.setEmail(usersData.getEmail());
        return userRepository.save(users);
    }

    public void deleteUser(Integer id){
        Users users = getUserById(id);
        userRepository.delete(users);
    }

    public UserDTO getCurrentUser(String authHeader){

        String token = authHeader.substring(7);
        String email = jwtService.extractUsername(token);

        Users user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserDTO userDTO = new UserDTO();
        userDTO.setEmail(user.getEmail());
        return userDTO;
    }
}
