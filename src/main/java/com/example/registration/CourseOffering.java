package com.example.registration;

import java.util.LinkedHashSet;
import java.util.Set;

public class CourseOffering {
    private final String courseId;
    private final int capacity;
    private final Set<String> prerequisiteCourseIds;
    private final LinkedHashSet<String> enrolledLearnerIds = new LinkedHashSet<>();

    public CourseOffering(String courseId, int capacity, Set<String> prerequisiteCourseIds) {
        if (courseId == null || courseId.isBlank()) {
            throw new IllegalArgumentException("courseId is required");
        }
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be at least 1");
        }
        this.courseId = courseId;
        this.capacity = capacity;
        this.prerequisiteCourseIds = Set.copyOf(prerequisiteCourseIds);
    }

    public String getCourseId() {
        return courseId;
    }

    public int getCapacity() {
        return capacity;
    }

    public Set<String> getPrerequisiteCourseIds() {
        return prerequisiteCourseIds;
    }

    public Set<String> getEnrolledLearnerIds() {
        return Set.copyOf(enrolledLearnerIds);
    }

    public LinkedHashSet<String> enrolledLearnersMutable() {
        return enrolledLearnerIds;
    }
}
