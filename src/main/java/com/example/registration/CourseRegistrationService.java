package com.example.registration;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class CourseRegistrationService {
    private final CourseOffering offering;
    private final Map<String, Set<String>> completedCoursesByLearner = new LinkedHashMap<>();
    private final Deque<String> waitlist = new ArrayDeque<>();

    public CourseRegistrationService(CourseOffering offering) {
        this.offering = offering;
    }

    public synchronized void setCompletedCourses(String learnerId, Set<String> completedCourses) {
        validateLearnerId(learnerId);
        completedCoursesByLearner.put(learnerId, Set.copyOf(completedCourses));
    }

    public synchronized RegistrationResult enroll(String learnerId) {
        if (!validLearnerId(learnerId)) {
            return RegistrationResult.of(RegistrationStatus.INVALID_REQUEST, learnerId, "Learner ID is required");
        }

        LinkedHashSet<String> enrolled = offering.enrolledLearnersMutable();
        if (enrolled.contains(learnerId)) {
            return RegistrationResult.of(RegistrationStatus.ALREADY_ENROLLED, learnerId, "Learner is already enrolled");
        }
        if (waitlist.contains(learnerId)) {
            return RegistrationResult.of(RegistrationStatus.ALREADY_WAITLISTED, learnerId, "Learner is already waitlisted");
        }

        if (!prerequisitesMet(learnerId)) {
            return RegistrationResult.of(RegistrationStatus.PREREQUISITES_NOT_MET, learnerId, "Learner does not satisfy prerequisites");
        }

        if (enrolled.size() < offering.getCapacity()) {
            enrolled.add(learnerId);
            return RegistrationResult.of(RegistrationStatus.ENROLLED, learnerId, "Learner enrolled");
        }

        waitlist.addLast(learnerId);
        return RegistrationResult.of(RegistrationStatus.WAITLISTED, learnerId, "Course is full; learner waitlisted");
    }

    public synchronized RegistrationResult drop(String learnerId) {
        if (!validLearnerId(learnerId)) {
            return RegistrationResult.of(RegistrationStatus.INVALID_REQUEST, learnerId, "Learner ID is required");
        }

        LinkedHashSet<String> enrolled = offering.enrolledLearnersMutable();
        if (!enrolled.remove(learnerId)) {
            return RegistrationResult.of(RegistrationStatus.NOT_DROPPED, learnerId, "Learner is not enrolled");
        }

        promoteEarliestEligibleWaitlistedLearner();
        return RegistrationResult.of(RegistrationStatus.DROPPED, learnerId, "Learner dropped");
    }

    private void promoteEarliestEligibleWaitlistedLearner() {
        LinkedHashSet<String> enrolled = offering.enrolledLearnersMutable();
        if (enrolled.size() >= offering.getCapacity() || waitlist.isEmpty()) {
            return;
        }

        List<String> retainedIneligibleLearners = new ArrayList<>();
        while (!waitlist.isEmpty() && enrolled.size() < offering.getCapacity()) {
            String learnerId = waitlist.removeFirst();
            if (prerequisitesMet(learnerId)) {
                enrolled.add(learnerId);
            } else {
                retainedIneligibleLearners.add(learnerId);
            }
        }

        for (String learnerId : retainedIneligibleLearners) {
            waitlist.addLast(learnerId);
        }
    }

    public synchronized Set<String> enrolledLearners() {
        return offering.getEnrolledLearnerIds();
    }

    public synchronized List<String> waitlistedLearners() {
        return Collections.unmodifiableList(new ArrayList<>(waitlist));
    }

    private boolean prerequisitesMet(String learnerId) {
        Set<String> completed = completedCoursesByLearner.getOrDefault(learnerId, Set.of());
        return completed.containsAll(offering.getPrerequisiteCourseIds());
    }

    private boolean validLearnerId(String learnerId) {
        return learnerId != null && !learnerId.isBlank();
    }

    private void validateLearnerId(String learnerId) {
        if (!validLearnerId(learnerId)) {
            throw new IllegalArgumentException("Learner ID is required");
        }
    }
}
