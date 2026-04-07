package com.example.Disaster.Management.Controllers;

import com.example.Disaster.Management.Repositories.EmailRepository;
import com.example.Disaster.Management.Services.UserService;
import com.example.Disaster.Management.Tables.Emails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private EmailRepository emailRepository;

    // Save email when user logs in
    @GetMapping("/save-email")
    public ResponseEntity<String> saveEmail(@AuthenticationPrincipal OAuth2User principal) {
        String email = principal.getAttribute("email");
        Emails emails = new Emails();
        emails.setMail(email);
        emailRepository.save(emails);
        return ResponseEntity.ok("Email saved: " + email);
    }

    // Get current user info (from Google OAuth)
    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> currentUser(@AuthenticationPrincipal OAuth2User principal,
                                                           @RegisteredOAuth2AuthorizedClient("google") OAuth2AuthorizedClient client) {
        Map<String, Object> userDetails = principal.getAttributes();
        userDetails.put("access_token", client.getAccessToken().getTokenValue()); // if needed for Google API calls
        return ResponseEntity.ok(userDetails);
    }

    // Precaution pages -> return data, React will render UI
    @GetMapping("/precaution/earthquake")
    public ResponseEntity<String> earthquakePrecaution() {
        return ResponseEntity.ok("Earthquake precaution guidelines...");
    }

    @GetMapping("/precaution/flood")
    public ResponseEntity<String> floodPrecaution() {
        return ResponseEntity.ok("Flood precaution guidelines...");
    }

    @GetMapping("/precaution/tornado")
    public ResponseEntity<String> tornadoPrecaution() {
        return ResponseEntity.ok("Tornado precaution guidelines...");
    }

    @GetMapping("/precaution/wildfire")
    public ResponseEntity<String> wildfirePrecaution() {
        return ResponseEntity.ok("Wildfire precaution guidelines...");
    }

}
