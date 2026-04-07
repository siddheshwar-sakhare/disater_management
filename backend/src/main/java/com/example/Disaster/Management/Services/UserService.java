package com.example.Disaster.Management.Services;

import com.example.Disaster.Management.Tables.User;
import com.example.Disaster.Management.Repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public User saveUser(User user){
        return userRepository.save(user);
    }

    public Optional<User> getUserByEmail(String email){
        return userRepository.findByEmail(email);
    }

    public Iterable<User> getAllUsers(){
        return userRepository.findAll();
    }

    public User processOAuthPostLogin(OAuth2User oauthUser){
        String email = oauthUser.getAttribute("email");
        String name = oauthUser.getAttribute("name");
        String picture = oauthUser.getAttribute("picture");

        Optional<User> existing = userRepository.findByEmail(email);
        if(existing.isPresent()){
            User u = existing.get();
            u.setName(name);
            if(picture != null) u.setProfilePicture(picture);
            return userRepository.save(u);
        } else {
            User newUser = new User();
            newUser.setEmail(email);
            newUser.setName(name);
            newUser.setProfilePicture(picture);
            newUser.setRole(com.example.Disaster.Management.Enums.Role.CITIZEN); // default
            newUser.setPassword(null);
            return userRepository.save(newUser);
        }
    }

    public String getCurrentUserEmail(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication instanceof OAuth2AuthenticationToken oauthToken){
            OAuth2User oauthUser = oauthToken.getPrincipal();
            return oauthUser.getAttribute("email");
        }
        if(authentication != null && authentication.isAuthenticated()){
            return authentication.getName();
        }
        return "Guest";
    }
}
