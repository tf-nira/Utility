package io.mosip.packet_utility.controller;

import io.mosip.packet_utility.service.PacketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
public class PacketController {

    @Autowired
    private PacketService packetService;
    

    @Value("${reissue.nin.file:nins.csv}")
    private String ninFileName;

    @GetMapping("/getnin")
    public ResponseEntity<String>  getNIN() throws Exception {
        CompletableFuture.runAsync(() -> {
            try {
                packetService.getPacketNIN();

            } catch (Exception e) {
                System.err.println("Error in async batch NIN processing: " +e.getMessage());
                e.printStackTrace();
            }
        });
        return ResponseEntity.ok("NIN extraction started with batch processing.");
    }

    @GetMapping("/ninstatus")
    public ResponseEntity<String> checkNINStatus() throws Exception {
        CompletableFuture.runAsync(() -> {
            try {
                packetService.getNINStatus();
            } catch (Exception e) {
                System.out.println("Error in async processing:: "+ e);
            }
        });
        return ResponseEntity.ok("Processing started. Check server logs for progress.");

    }

    @GetMapping("/updateDetails")
    public ResponseEntity<String> updateDetails() throws Exception {
        CompletableFuture.runAsync(() -> {
            try {
                packetService.updateIdentity();
            } catch (Exception e) {
                System.out.println("Error in async processing:: "+ e);
            }
        });
        return ResponseEntity.ok("Processing started. Check server logs for progress.");
    }

    @GetMapping("/residenceStatus")
    public ResponseEntity<String> checkResidenceStatus() throws Exception {
        CompletableFuture.runAsync(() -> {
            try {
                packetService.getResidenceStatus();
            } catch (Exception e) {
                System.out.println("Error in async processing:: "+ e);
            }
        });
        return ResponseEntity.ok("Processing started. Check server logs for progress.");

    }

    @GetMapping("/getAge")
    public ResponseEntity<String> getAge() throws Exception {
        CompletableFuture.runAsync(() -> {
            try {
                packetService.getAge();
            } catch (Exception e) {
                System.out.println("Error in async processing:: "+ e);
            }
        });
        return ResponseEntity.ok("Processing started. Check server logs for progress.");
    }
    @GetMapping("/getPrn")
    public ResponseEntity<String> getPrn() throws Exception {
        CompletableFuture.runAsync(() -> {
            try {
                packetService.getPrn();
            } catch (Exception e) {
                System.out.println("Error in async processing:: "+ e);
            }
        });
        return ResponseEntity.ok("Processing started. Check server logs for progress.");
    }
    
    @GetMapping("/ida/ninstatus")
    public ResponseEntity<String> idaCheckNINStatus() throws Exception {
        CompletableFuture.runAsync(() -> {
            try {
                packetService.getIdaNINStatus();
            } catch (Exception e) {
                System.out.println("Error in async processing:: "+ e);
            }
        });
        return ResponseEntity.ok("Processing started. Check server logs for progress.");

    }

    @GetMapping("/ida/ninExceptionBio")
    public ResponseEntity<String> idaNinExceptionBio() throws Exception {
        CompletableFuture.runAsync(() -> {
            try {
                packetService.getIdaNINExceptionBio();
            } catch (Exception e) {
                System.out.println("Error in async processing:: "+ e);
            }
        });
        return ResponseEntity.ok("Processing started. Check server logs for progress.");

    }
    
    
    @PostMapping("/reissueCredentials")
    public ResponseEntity<String> reissueCredentials() throws Exception {
        ClassPathResource resource = new ClassPathResource(ninFileName);
        if (!resource.exists()) {
            return ResponseEntity.badRequest().body(ninFileName + " not found in resources folder.");
        }

        List<String> nins = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String nin = line.split(",")[0].replace("\uFEFF", "").replace("\"", "").trim();
                if (!nin.isEmpty() && !nin.equalsIgnoreCase("nin")) {
                    nins.add(nin);
                }
            }
        }

        if (nins.isEmpty()) {
            return ResponseEntity.badRequest().body("No NINs found in " + ninFileName);
        }

        CompletableFuture.runAsync(() -> {
            try {
                packetService.reissueCredentials(nins);
            } catch (Exception e) {
                System.err.println("Error in async credential reissue: " + e.getMessage());
                e.printStackTrace();
            }
        });

        return ResponseEntity.ok("Credential reissue started for " + nins.size() + " NINs. Check server logs for progress.");
    }
    
}
