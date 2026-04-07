package com.example.Disaster.Management.config;


import com.example.Disaster.Management.Tables.User;
import com.example.Disaster.Management.Enums.Role;
import com.example.Disaster.Management.Repositories.UserRepository;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;
    public CustomOAuth2UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        // Extract data from Google
        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");
        String picture = oAuth2User.getAttribute("picture"); // Google profile pic
        String phone = ""; // Google usually doesn't send phone, you may collect later

        // Check if user exists in DB
        Optional<User> existingUser = userRepository.findByEmail(email);

        if (existingUser.isEmpty()) {
            // Create new user in DB
            User newUser = new User();
            newUser.setEmail(email);
            newUser.setName(name);
            newUser.setPhone(phone);
            newUser.setPassword("OAUTH_USER"); // dummy password
            newUser.setRole(Role.CITIZEN);     // default role

            userRepository.save(newUser);
        }

        return oAuth2User; // let Spring Security handle authentication
    }
}
