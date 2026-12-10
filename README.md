# Course Registration Java

A bounded Java 17/Spring Boot implementation for one course offering. It demonstrates enrollment, dropping, prerequisite checks, FIFO waitlisting, and seat promotion.

## Prerequisite and waitlist assumptions

- The offering is `CS101`, capacity is 2, and the prerequisite is `CS100`.
- A learner is eligible only if its completed-course set contains `CS100`.
- Ineligible learners are rejected when enrolling and are never added to the waitlist.
- A waitlisted learner remains waiting if later prerequisites change and becomes ineligible. Promotion scans the queue for the earliest eligible learner, retains ineligible entries, and removes learners when they are promoted.
- Learners cannot appear more than once in enrollment or waitlist state.

## Run

```powershell
cd C:\Users\~\course-registration-java
mvn test
mvn spring-boot:run
```

## Example API calls

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/course-offerings/CS101/learners/a/completed -ContentType 'application/json' -Body '{"completedCourseIds":["CS100"]}'
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/course-offerings/CS101/learners/a/enroll
Invoke-RestMethod -Method Delete -Uri http://localhost:8080/api/course-offerings/CS101/learners/a/enroll
Invoke-RestMethod -Uri http://localhost:8080/api/course-offerings/CS101/state
```

## HTTP behavior

- `200` enrolled or dropped
- `202` waitlisted
- `409` duplicate enrolled/waitlisted request
- `422` prerequisite not met
- `404` repeated or invalid drop
- `400` invalid learner input

The API is in-memory only and state resets whenever the process restarts.
