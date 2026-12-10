package com.example.registration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;

class CourseRegistrationServiceTest {
    private CourseRegistrationService service;

    @BeforeEach
    void setUp() {
        CourseOffering offering = new CourseOffering("CS101", 2, Set.of("CS100"));
        service = new CourseRegistrationService(offering);
        for (String learnerId : new String[]{"a", "b", "c", "d", "x"}) {
            service.setCompletedCourses(learnerId, Set.of("CS100"));
        }
    }

    @Test
    void enrollsWhenCapacityRemains() {
        assertEquals(RegistrationStatus.ENROLLED, service.enroll("a").status());
        assertEquals(Set.of("a"), service.enrolledLearners());
    }

    @Test
    void fullCourseWaitlistsEligibleLearnerOnce() {
        assertEquals(RegistrationStatus.ENROLLED, service.enroll("a").status());
        assertEquals(RegistrationStatus.ENROLLED, service.enroll("b").status());
        assertEquals(RegistrationStatus.WAITLISTED, service.enroll("c").status());
        assertEquals(RegistrationStatus.ALREADY_WAITLISTED, service.enroll("c").status());
        assertEquals(java.util.List.of("c"), service.waitlistedLearners());
    }

    @Test
    void duplicateEnrollmentRequestIsNotDuplicated() {
        service.enroll("a");
        assertEquals(RegistrationStatus.ALREADY_ENROLLED, service.enroll("a").status());
        assertEquals(Set.of("a"), service.enrolledLearners());
    }

    @Test
    void dropPromotesEarliestEligibleWaitlistedLearner() {
        service.enroll("a");
        service.enroll("b");
        service.enroll("c");
        service.enroll("d");

        assertEquals(RegistrationStatus.DROPPED, service.drop("a").status());
        assertTrue(service.enrolledLearners().contains("c"));
        assertEquals(java.util.List.of("d"), service.waitlistedLearners());
    }

    @Test
    void ineligibleLearnerIsNotEnrolledAndRemainsWaiting() {
        service.setCompletedCourses("x", Set.of());
        service.enroll("a");
        service.enroll("b");

        assertEquals(RegistrationStatus.PREREQUISITES_NOT_MET, service.enroll("x").status());
        assertFalse(service.waitlistedLearners().contains("x"));
        assertEquals(RegistrationStatus.DROPPED, service.drop("a").status());
        assertTrue(service.enrolledLearners().contains("b"));
    }

    @Test
    void ineligibleWaitlistedLearnerIsRetainedAndSkippedForPromotion() {
        CourseOffering offering = new CourseOffering("CS102", 1, Set.of("CS100"));
        CourseRegistrationService custom = new CourseRegistrationService(offering);
        custom.setCompletedCourses("a", Set.of("CS100"));
        custom.setCompletedCourses("x", Set.of());
        custom.setCompletedCourses("b", Set.of("CS100"));

        custom.enroll("a");
        custom.enroll("x");
        assertEquals(java.util.List.of(), custom.waitlistedLearners());

        custom.enroll("b");
        assertEquals(java.util.List.of("b"), custom.waitlistedLearners());
        assertEquals(RegistrationStatus.DROPPED, custom.drop("a").status());
        assertTrue(custom.enrolledLearners().contains("b"));
        assertEquals(java.util.List.of(), custom.waitlistedLearners());
    }

    @Test
    void invalidAndRepeatedDropsReturnClearResults() {
        assertEquals(RegistrationStatus.INVALID_REQUEST, service.drop(" ").status());
        assertEquals(RegistrationStatus.NOT_DROPPED, service.drop("a").status());
        service.enroll("a");
        assertEquals(RegistrationStatus.DROPPED, service.drop("a").status());
        assertEquals(RegistrationStatus.NOT_DROPPED, service.drop("a").status());
    }

    @Test
    void prerequisiteFailureDoesNotCorruptCapacity() {
        service.setCompletedCourses("x", Set.of());
        assertEquals(RegistrationStatus.PREREQUISITES_NOT_MET, service.enroll("x").status());
        assertTrue(service.enrolledLearners().isEmpty());
        assertTrue(service.waitlistedLearners().isEmpty());
    }

    @Test
    void concurrentEnrollmentCannotExceedCapacity() throws Exception {
        CourseOffering offering = new CourseOffering("CS201", 2, Set.of());
        CourseRegistrationService concurrent = new CourseRegistrationService(offering);

        ExecutorService executor = Executors.newFixedThreadPool(4);
        CountDownLatch ready = new CountDownLatch(4);
        CountDownLatch start = new CountDownLatch(1);

        @SuppressWarnings("unchecked")
        Future<RegistrationResult>[] futures = new Future[4];
        for (int i = 0; i < 4; i++) {
            String learnerId = "learner-" + i;
            futures[i] = executor.submit(() -> {
                ready.countDown();
                start.await();
                return concurrent.enroll(learnerId);
            });
        }

        ready.await();
        start.countDown();
        for (Future<RegistrationResult> future : futures) {
            future.get();
        }
        executor.shutdown();

        assertEquals(2, concurrent.enrolledLearners().size());
        assertEquals(2, concurrent.waitlistedLearners().size());
    }
}
