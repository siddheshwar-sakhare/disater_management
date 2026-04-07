//package com.example.Disaster.Management.Security;
//
//import com.example.Disaster.Management.Services.UserService;
//import org.springframework.security.core.authority.SimpleGrantedAuthority;
//import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
//import org.springframework.security.oauth2.core.user.*;
//import org.springframework.security.oauth2.client.userinfo.*;
//import org.springframework.stereotype.Service;
//
//import java.util.Collections;
//import java.util.Map;
//
//@Service
//public class CustomOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {
//
//    private final DefaultOAuth2UserService delegate = new DefaultOAuth2UserService();
//    private final UserService userService;
//
//    public CustomOAuth2UserService(UserService userService){
//        this.userService = userService;
//    }
//
//    @Override
//    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
//        OAuth2User oauth2User = delegate.loadUser(userRequest);
//        Map<String, Object> attributes = oauth2User.getAttributes();
//
//        // Optionally process/save user here (or in success handler). We'll save in success handler
//        return new DefaultOAuth2User(
//                Collections.singletonList(new SimpleGrantedAuthority("ROLE_CITIZEN")),
//                attributes,
//                "sub" // key for subject/id - provider might be "sub" for Google
//        );
//    }
//}