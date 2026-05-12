package com.example.SecureMe.service;

import com.example.SecureMe.DTO.*;
import com.example.SecureMe.model.User;
import com.example.SecureMe.repository.UserRepository;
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
        if (userRepo.findByEmail(regDto.getEmail()).isPresent()) {
            return null;
        }

        if (!regDto.getPassword().equals(regDto.getConfirmPassword())) {
            return null;
        }

        User user = new User();
        user.setEmail(regDto.getEmail());
        user.setName(regDto.getName());
        user.setRole("USER");
        user.setPassword(passwordEncoder.encode(regDto.getPassword()));

        return userRepo.save(user);
    }

    public User loginUser(LoginDTO loginDto) {
        Optional<User> oUser = userRepo.findByEmail(loginDto.getEmail());
        if(oUser.isPresent()) {
            User user = oUser.get();
            boolean isMatched = passwordEncoder.matches(loginDto.getPassword(), user.getPassword());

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

    public User updateProfile(UpdateProfileDTO updateDto, User user) {
        user.setName(updateDto.getName());

        Optional<User> oUser = userRepo.findByEmail(updateDto.getEmail());
        if (oUser.isPresent() && !oUser.get().getId().equals(user.getId())) {
            return null;
        } else
            user.setEmail(updateDto.getEmail());

        return userRepo.save(user);
    }

    public void deleteAccount(User user) {
        userRepo.delete(user);
    }

}
