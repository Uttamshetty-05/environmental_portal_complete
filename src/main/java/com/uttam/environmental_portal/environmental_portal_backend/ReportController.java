package com.uttam.environmental_portal.environmental_portal_backend;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/report")
@CrossOrigin(origins = "*")
public class ReportController {

    @Autowired
    private ReportRepository reportRepository;
    @Autowired
private EmailService emailService;


    @Autowired
    private UserRepository userRepository;
    @Autowired
private CloudinaryService cloudinaryService;

    // =========================
    // USER - Submit Report
    // =========================
@PostMapping("/submit")
public ResponseEntity<?> submitReport(

        @RequestParam("location") String location,
        @RequestParam("pollutionType") String pollutionType,
        @RequestParam("description") String description,
        @RequestParam(value = "photo", required = false) MultipartFile photo,
        Authentication auth

) throws IOException {

    String email = auth.getName();

    User user = userRepository.findByEmail(email).orElse(null);

    if (user == null) {
        return ResponseEntity.status(401).body("User not found");
    }

    Report report = new Report();

    report.setLocation(location);
    report.setPollutionType(pollutionType);
    report.setDescription(description);

    if (photo != null && !photo.isEmpty()) {

        String imageUrl = cloudinaryService.uploadImage(photo);

        report.setImageUrl(imageUrl);

    }

    report.setUser(user);
    report.setSubmittedAt(LocalDateTime.now());
    report.setStatus("Pending");

    reportRepository.save(report);

    return ResponseEntity.ok("Report Submitted Successfully");
}
    // =========================
// USER - View My Reports
// =========================
@GetMapping("/my")
public ResponseEntity<?> getMyReports(Authentication auth) {

    String email = auth.getName();

    User user = userRepository.findByEmail(email).orElse(null);

    if (user == null) {
        return ResponseEntity.status(401).body("User not found");
    }

    List<Report> reports = reportRepository.findByUser(user);

    return ResponseEntity.ok(reports);
}

    // =========================
    // ADMIN - View All Reports
    // =========================
    @GetMapping("/all")
    public ResponseEntity<?> getAllReports(Authentication auth) {

        String email = auth.getName();

        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null) {
            return ResponseEntity.status(401).body("User not found");
        }

        if (user.getRole() != Role.ROLE_ADMIN) {
            return ResponseEntity.status(403).body("Access Denied");
        }

        List<Report> reports = reportRepository.findAll();

        return ResponseEntity.ok(reports);
    }

    // =========================
    // ADMIN - Approve Report
    @PutMapping("/approve/{id}")
public ResponseEntity<?> approveReport(@PathVariable Long id,
                                       Authentication auth) {

    User admin = userRepository.findByEmail(auth.getName()).orElse(null);

    if (admin == null || admin.getRole() != Role.ROLE_ADMIN) {
        return ResponseEntity.status(403).body("Access Denied");
    }

    Report report = reportRepository.findById(id).orElse(null);

    if (report == null) {
        return ResponseEntity.notFound().build();
    }

    report.setStatus("Approved");

    reportRepository.save(report);

    emailService.sendStatusEmail(
            report.getUser().getEmail(),
            "Approved",
            report.getLocation()
    );

    return ResponseEntity.ok("Report Approved");
}
    // =========================
    // ADMIN - Reject Report
    // =========================
  @PutMapping("/reject/{id}")
public ResponseEntity<?> rejectReport(@PathVariable Long id,
                                      Authentication auth) {

    User admin = userRepository.findByEmail(auth.getName()).orElse(null);

    if (admin == null || admin.getRole() != Role.ROLE_ADMIN) {
        return ResponseEntity.status(403).body("Access Denied");
    }

    Report report = reportRepository.findById(id).orElse(null);

    if (report == null) {
        return ResponseEntity.notFound().build();
    }

    report.setStatus("Rejected");

    reportRepository.save(report);

    emailService.sendStatusEmail(
            report.getUser().getEmail(),
            "Rejected",
            report.getLocation()
    );

    return ResponseEntity.ok("Report Rejected");
}
@PutMapping("/resolve/{id}")
public ResponseEntity<?> resolveReport(@PathVariable Long id,
                                       Authentication auth) {

    User admin = userRepository.findByEmail(auth.getName()).orElse(null);

    if (admin == null || admin.getRole() != Role.ROLE_ADMIN) {
        return ResponseEntity.status(403).body("Access Denied");
    }

    Report report = reportRepository.findById(id).orElse(null);

    if (report == null) {
        return ResponseEntity.notFound().build();
    }

    report.setStatus("Resolved");

    reportRepository.save(report);

    emailService.sendStatusEmail(
            report.getUser().getEmail(),
            "Resolved",
            report.getLocation()
    );

    return ResponseEntity.ok("Report Resolved");
}
}