package com.tcs.common;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pincodes")
public class PincodeController {

    @GetMapping(value = "/mh", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Resource> getMhPincodes() {
        Resource resource = new ClassPathResource("mh_pincode.json");
        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(resource);
    }
}
