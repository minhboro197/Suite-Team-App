package com.personalproject.suiteteam.Service;

import com.personalproject.suiteteam.Model.Users;
import com.personalproject.suiteteam.Repository.UserRepository;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserService implements UserDetailsService {
    /*
    private List<User> userList;

    public UserService(){
        userList = new ArrayList<>();
        userList.add(new User(1, 25, "john@example.com", "John Doe"));
        userList.add(new User(2, 30, "jane@example.com", "Jane Smith"));
        userList.add(new User(3, 22, "alice@example.com", "Alice Johnson"));
        userList.add(new User(4, 28, "bob@example.com", "Bob Brown"));
        userList.add(new User(5, 35, "charlie@example.com", "Charlie White"));
    }
    */
    private final UserRepository userRepository;

    // Constructor injection
    public UserService(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Fetch user from the database by email (username)
        Optional<Users> user = userRepository.findByEmail(username);

        if (user.isEmpty()) {
            throw new UsernameNotFoundException("User not found with email: " + username);
        }

        // Convert UserInfo to UserDetails (UserInfoDetails)
        Users users = user.get();
        System.out.println("anfansdosdn");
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
}
