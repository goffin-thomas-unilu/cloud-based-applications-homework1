# Cloud-based Applications – Homework 1

**Author:** Thomas GOFFIN (0247047943)

## Status

| Part | Status |
|------|--------|
| 1. REST WS (Spring Boot) | working |
| 2. Docker multi-stage | working |
| 3. Kubernetes (minikube, 2 replicas) | working |

All three parts were tested with the same 5 test cases (valid, lat out of range, missing lon, non-numeric lat, ocean).

**Requirements:** JDK 21, Maven, Docker Desktop, kubectl, minikube.

## Part 1 – REST service

```bash
mvn clean package
java -jar target/geo-service-1.0.0.jar
```

Example (in another terminal; on Windows PowerShell use `curl.exe`):

```bash
curl "http://localhost:8080/country?lat=48.8584&lon=2.2945"
```

Browser: http://localhost:8080/country?lat=48.8584&lon=2.2945

Response: `{"country":"France","countryCode":"FR"}`

| Case | Request | HTTP | Response |
|------|---------|------|----------|
| Out-of-range lat | `lat=91&lon=2` | 400 | `"lat must be between -90.0 and 90.0"` |
| Missing lon | `lat=48` | 400 | `"Missing parameter: lon"` |
| Non-numeric lat | `lat=abc&lon=2` | 400 | `"Invalid number for lat"` |
| Ocean / API failure | `lat=0&lon=-30` | 502 | `"External API returned an unusable response"` |

## Part 2 – Docker

```bash
docker build -t geo-service:1.0 .
docker images geo-service:1.0
docker run --rm -p 8080:8080 geo-service:1.0
```

```text
IMAGE             ID             DISK USAGE   CONTENT SIZE
geo-service:1.0   cf39a0ebd16f   340MB        99.7MB
```

Final image size: **340 MB** on disk (99.7 MB compressed).
Multi-stage build: Maven/JDK 21 to build, eclipse-temurin 21 JRE Alpine to run.

## Part 3 – Kubernetes (minikube)

```bash
minikube start --driver=docker
kubectl get nodes
minikube image load geo-service:1.0
kubectl apply -f k8s/app.yaml
kubectl get pods
minikube service geo-service --url
```

The last command prints `http://127.0.0.1:XXXXX` (the port changes each run: keep that terminal open). Then:

```bash
curl "http://127.0.0.1:XXXXX/country?lat=48.8584&lon=2.2945"
```

```text
NAME                           READY   STATUS    RESTARTS   AGE
geo-service-6b94876db4-gm2tw   1/1     Running   0          4s
geo-service-6b94876db4-zlckt   1/1     Running   0          5s

NAME          READY   UP-TO-DATE   AVAILABLE   AGE
geo-service   2/2     2            2           13m
```

The Deployment runs 2 replicas (see `k8s/app.yaml`).

**Screencast (unlisted):** https://youtu.be/wsazBOR00XU