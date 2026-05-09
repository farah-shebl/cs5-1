package com.example.SecureMe.service;

import com.example.SecureMe.DTO.AdminLoginDTO;
import com.example.SecureMe.DTO.LoginDTO;
import com.example.SecureMe.DTO.RegistrationDTO;
import com.example.SecureMe.model.User;
import com.example.SecureMe.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private UserRepository userRepo;
    private final PasswordEncoder passwordEncoder; //could remove final, its just to make sure the encoder dependency doesnt change thru out the service bean lifecycle

    public UserService(UserRepository userRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    public User createUser(RegistrationDTO regDto) {
        Optional<User> oUser = userRepo.findByEmail(regDto.getEmail());
        if(oUser.isEmpty()) {
            User user = new User(); // why dont we just use regDto 3latol? 3shan el db btt3amel m3 user and not regdto

            String hashedPass = passwordEncoder.encode(regDto.getPassword());
            user.setPassword(hashedPass);
            user.setEmail(regDto.getEmail());
            user.setName(regDto.getName());

            return userRepo.save(user);
        }
        else {
            return null;
        }
    }

    public User loginUser(LoginDTO loginDto) {
        Optional<User> oUser = userRepo.findByEmail(loginDto.getEmail());
        if(oUser.isPresent()) {
            User user = oUser.get();
            String hashedPassword = passwordEncoder.encode(loginDto.getPassword());
            boolean isMatched = passwordEncoder.matches(loginDto.getPassword(), hashedPassword);

            if(isMatched) {
                return user;
            }
            else {
                return null;
            }
        }
        else {
            return null;
        }

    }

// -------------------------------------------------------------------------------------------------------------------

    public User loginAdmin(AdminLoginDTO adminDto) {
        Optional<User> oUser = userRepo.findByEmail(adminDto.getEmail());
        if(oUser.isPresent()) {
            User admin = oUser.get();
            String hashedPassword = passwordEncoder.encode(adminDto.getPassword());
            boolean isMatched = passwordEncoder.matches(adminDto.getPassword(), hashedPassword);

            if(isMatched) {
                return admin;
            }
            else {
                return null;
            }
        }
        else {
            return null;
        }

    }

}
