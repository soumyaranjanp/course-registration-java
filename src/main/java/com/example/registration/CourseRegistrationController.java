package com.example.registration;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;

@RestController
@RequestMapping("/api/course-offerings/CS101")
public class CourseRegistrationController {
    private final CourseRegistrationService service;

    public CourseRegistrationController(CourseRegistrationService service) {
        this.service = service;
    }

    @PostMapping("/learners/{learnerId}/completed")
    public ResponseEntity<Void> setCompletedCourses(@PathVariable String learnerId,
                                                     @RequestBody CompletedCoursesRequest request) {
        try {
            service.setCompletedCourses(learnerId, request.completedCourseIds());
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/learners/{learnerId}/enroll")
    public ResponseEntity<RegistrationResult> enroll(@PathVariable String learnerId) {
        RegistrationResult result = service.enroll(learnerId);
        HttpStatus status = switch (result.status()) {
            case ENROLLED -> HttpStatus.OK;
            case WAITLISTED -> HttpStatus.ACCEPTED;
            case ALREADY_ENROLLED, ALREADY_WAITLISTED -> HttpStatus.CONFLICT;
            case PREREQUISITES_NOT_MET -> HttpStatus.UNPROCESSABLE_ENTITY;
            case INVALID_REQUEST -> HttpStatus.BAD_REQUEST;
            default -> HttpStatus.BAD_REQUEST;
        };
        return ResponseEntity.status(status).body(result);
    }

    @DeleteMapping("/learners/{learnerId}/enroll")
    public ResponseEntity<RegistrationResult> drop(@PathVariable String learnerId) {
        RegistrationResult result = service.drop(learnerId);
        HttpStatus status = switch (result.status()) {
            case DROPPED -> HttpStatus.OK;
            case NOT_DROPPED -> HttpStatus.NOT_FOUND;
            case INVALID_REQUEST -> HttpStatus.BAD_REQUEST;
            default -> HttpStatus.BAD_REQUEST;
        };
        return ResponseEntity.status(status).body(result);
    }

    @GetMapping("/state")
    public OfferingState getState() {
        return new OfferingState(service.enrolledLearners(), service.waitlistedLearners());
    }

    public record CompletedCoursesRequest(Set<String> completedCourseIds) {}

    public record OfferingState(Set<String> enrolledLearnerIds, java.util.List<String> waitlistedLearnerIds) {}
}
