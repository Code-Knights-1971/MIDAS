package com.hackathon.xyntra_midas_springboot.services;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import com.hackathon.xyntra_midas_springboot.repository.UserRepository;
import com.hackathon.xyntra_midas_springboot.model.User;


import org.springframework.security.crypto.password.PasswordEncoder;

@Component
public class UserServices implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServices(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.findByUsername("abdul") == null) {
            User user = new User();
            user.setUsername("abdul");
            user.setPassword(passwordEncoder.encode("secret123"));
            user.setEmail("abdul@example.com");
            user.setRole("ROLE_ADMIN");
            userRepository.save(user);
            System.out.println("Default admin user 'abdul' initialized.");
        }
    }
}
