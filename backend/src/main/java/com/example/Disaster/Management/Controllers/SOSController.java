package com.example.Disaster.Management.Controllers;

import com.example.Disaster.Management.Repositories.SOSRepository;
import com.example.Disaster.Management.Tables.SOS;
import com.example.Disaster.Management.dto.SOSRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController // <-- Add this to make it a REST controller
@RequestMapping("/api") // Optional: base path for endpoints
public class SOSController {

    @Autowired
    private SOSRepository sosRepository;

    @PostMapping("/sos")
    public ResponseEntity<String> receiveSOS(@RequestBody SOSRequest sosRequest) {
        SOS sos = new SOS();
        sos.setLatitude(sosRequest.getLatitude());
        sos.setLongitude(sosRequest.getLongitude());
        sos.setMessage(sosRequest.getMessage());
        sos.setTimestamp(LocalDateTime.now());

        sosRepository.save(sos);
        return ResponseEntity.ok("SOS received");
    }
}
