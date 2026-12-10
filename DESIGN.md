# Design

## Boundary

The implementation is a single in-process Spring Boot service for one offering: `CS101`, capacity 2, prerequisite `CS100`. `CourseRegistrationService` owns enrollment, waitlist, prerequisite data, and capacity transitions. The REST controller exposes HTTP operations and maps results to status codes.

## Data and API

- `CourseOffering` stores the immutable course ID, capacity, prerequisite set, and enrolled learner set.
- `CourseRegistrationService` stores prerequisite completion by learner and an `ArrayDeque` of waitlisted learner IDs.
- `RegistrationResult` provides a stable status and message.
- `POST .../learners/{learnerId}/completed` records completed prerequisites.
- `POST .../learners/{learnerId}/enroll` enrolls or waitlists.
- `DELETE .../learners/{learnerId}/enroll` drops and may promote a learner.
- `GET .../state` exposes enrollment and waitlist state.

## Invariants

- A learner appears at most once in the enrolled set.
- A learner appears at most once in the waitlist.
- Enrolled learners never exceed configured capacity.
- Every enrolled or promoted learner satisfies the prerequisite set.
- Invalid or repeated drops do not modify capacity or queue state.

## Waitlist rule

When full, eligible learners join the FIFO waitlist. When a seat opens, the service scans the queue from the front and promotes the earliest eligible learner. Ineligible entries are retained in the queue and placed after entries that were not scanned; they are never enrolled. This policy keeps the queue stable for eligible learners while avoiding repeated promotion of an ineligible entry.

## Concurrency and persistence

All service state transitions are synchronized on the service instance. For this small in-memory prototype this prevents lost updates and over-capacity enrollment from concurrent threads in one JVM. Data is process-local and is reset on restart. A production implementation would use transactional persistence and database constraints.

## Limitations

The scope is intentionally one offering and two REST data assumptions. It has no authentication, database, catalog, multiple offerings, or durable prerequisite source.
