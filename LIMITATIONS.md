# Limitations and Follow-up Risks

- State is in-memory and reset whenever the application restarts.
- A process-local lock does not coordinate multiple application instances.
- Only `CS101` with capacity 2 and prerequisite `CS100` is configured.
- Prerequisite completion is supplied through the prototype API and has no durable identity source.
- No authentication or authorization is included.
- The HTTP API does not implement pagination or a full registration product.

For production, replace the in-memory store with transactional database entities, add uniqueness constraints for enrollment and waitlist rows, and use optimistic or pessimistic locking appropriate to the database.
