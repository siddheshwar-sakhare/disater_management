package com.example.Disaster.Management.Controllers;

import com.example.Disaster.Management.Repositories.EmailRepository;
import com.example.Disaster.Management.Repositories.IncidentRepository;
import com.example.Disaster.Management.Services.EmailService;
import com.example.Disaster.Management.Tables.Emails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class Controllers {

    @Autowired
    EmailService emailService;

    @Autowired
    EmailRepository emailRepository;

    @Autowired
    IncidentRepository incidentRepository;

    @PostMapping("/alert")
    public ResponseEntity<Map<String, Object>> alert(@RequestParam("name") String name,
                                        @RequestParam("desc") String desc,
                                        @RequestParam("latitude") BigDecimal latitude,
                                        @RequestParam("longitude") BigDecimal longitude) {
        
        List<Emails> list1 = emailRepository.findAll().stream().toList();
        List<String> list = new ArrayList<>();
        for (Emails emails : list1) {
            list.add(emails.getMail());
        }

        emailService.sendAlertEmail(list, desc, name, latitude, longitude);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Alert sent successfully to all registered emails.");
        
        return ResponseEntity.ok(response);
    }
}
