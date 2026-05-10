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
            //String hashedPassword = passwordEncoder.encode(loginDto.getPassword());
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
        if(oUser.isPresent()) {
            return null;
        } else
            user.setEmail(updateDto.getEmail());

        return userRepo.save(user);
    }

    public User changePassword(PasswordDTO passDto, User user) { //what if the user entered the currpass as the new pass as well?
        String currPass = passDto.getCurrPassword();

        boolean isMatched = passwordEncoder.matches(currPass, user.getPassword());
        if(!isMatched) {
            return null; //el pass ely lesa da5la doesnt match el pass ely fel db
        } else {
            String newPass = passDto.getNewPassword();
            String confirmedPass = passDto.getConfirmedPassword();

            if(newPass.equals(confirmedPass)) {
                String hashedNewPass = passwordEncoder.encode(confirmedPass);
                user.setPassword(hashedNewPass);
            }
            else {
                return null; //new passwords do not match
            }
        }
        return userRepo.save(user);
    }

    public void deleteAccount(User user) {
        userRepo.delete(user);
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
