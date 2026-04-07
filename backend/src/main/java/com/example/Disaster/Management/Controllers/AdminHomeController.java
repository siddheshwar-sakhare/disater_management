package com.example.Disaster.Management.Controllers;

import com.example.Disaster.Management.Tables.Login;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminHomeController {

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Login login) {
        Map<String, Object> response = new HashMap<>();
        if ("Shubham".equalsIgnoreCase(login.getUsername()) && "Errors".equals(login.getPassword())) {
            response.put("success", true);
            response.put("message", "Login successful");
            response.put("token", "admin-mock-token-123");
            return ResponseEntity.ok(response);
        }
        
        response.put("success", false);
        response.put("message", "Invalid credentials");
        return ResponseEntity.status(401).body(response);
    }
}
