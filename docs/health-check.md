# Health Check Endpoint

<!-- Purpose of this document: explain the health endpoint in plain terms — what it is, why it matters, and how to use it. -->

## What is a health endpoint?

<!-- "What": a small, dedicated URL that reports whether a service is running and able to handle requests. -->

A health endpoint is a lightweight HTTP endpoint (for example, `GET /actuator/health` in a Spring Boot service) that returns the current status of the service, such as `UP` when it is healthy or `DOWN` when it is not. It is not a business feature for end users; it is an operational signal for the platform and for developers.

Example response:

```json
{
  "status": "UP"
}
```

## Why do we need it?

<!-- "Why": without a health signal, tooling cannot tell a live service from a stuck or crashed one. -->

- **Load balancers and orchestrators** (for example, Kubernetes readiness/liveness probes) use it to decide whether to send traffic to an instance or restart it.
- **Monitoring and alerting** tools poll it to detect outages early.
- **Developers and support** can check it first when debugging, to confirm whether the service itself is up before investigating business logic.
- In a microservices system, each service reports its own health, so a failure can be isolated to one service instead of guessing.

## How do we use it?

<!-- "How": call the endpoint, check the HTTP status and the reported status field, and act on the result. -->

1. Start the service.
2. Request the endpoint, for example:

   ```bash
   # Ask the service whether it is healthy
   curl http://localhost:8080/actuator/health
   ```

3. Interpret the result:
   - HTTP `200` with `"status": "UP"` means the service is healthy and ready.
   - HTTP `503` or `"status": "DOWN"` means the service or one of its dependencies (such as a database) is unavailable; check the service logs next.
4. For automated checks, poll the endpoint at a sensible interval and alert only after repeated failures, to avoid false alarms from a single transient error.

<!-- Note: keep the health endpoint cheap and free of sensitive details. It should confirm liveness/readiness without exposing secrets, configuration, or internal data. -->

## Summary

<!-- One-line takeaway for readers skimming this file. -->

The health endpoint is the service's simple "I am alive and ready" signal: call it, read `UP`/`DOWN`, and let automation route traffic and raise alerts based on that answer.
