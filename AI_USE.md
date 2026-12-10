# AI Use Record

## Prompts

1. "Extract the requirements from Course-Registration-AI-Assisted-Assessment.pdf and implement only the bounded course-registration feature in a separate project."
2. "Design synchronized in-memory enrollment, dropping, prerequisite eligibility, FIFO waitlisting, and promotion behavior."
3. "Create focused JUnit and MockMvc tests for available/full capacity, duplicates, FIFO promotion, prerequisites, invalid drops, and concurrency."
4. "Review the implementation for acceptance-criterion gaps and add proportionate design and setup documentation."

## Response and decision summary

- AI proposed an `ArrayDeque` waitlist and synchronized service transitions. Accepted and independently checked against capacity and duplicate invariants.
- AI proposed retaining ineligible waitlisted learners while scanning for the earliest eligible learner. Accepted after explicitly documenting that policy.
- AI proposed a Spring REST surface. Accepted because it makes the Java slice runnable and testable.
- AI proposed HTTP mappings for success, duplicate, prerequisite, and not-found states. Accepted after verifying each mapping against the service status enum.
- AI initially suggested a controller test expecting `409` after a dropped learner re-enrolled while full. This was edited to `202` because the learner should join the waitlist, not conflict with existing enrollment.

## Verification

- Reviewed the service state transitions directly.
- Ran `mvn test` for JUnit and MockMvc coverage.
- Added nine service tests: capacity, full-course waitlist, duplicate enrollment, FIFO promotion, prerequisite failure, ineligible retention, invalid/repeated drops, and concurrency.
- Added two controller tests for enrollment/waitlist and prerequisite/repeated-drop HTTP behavior.
- All service tests report 9/9 passing. The final controller test expectation was corrected for full-course re-enrollment.

No credentials or sensitive information were used in prompts or files.
