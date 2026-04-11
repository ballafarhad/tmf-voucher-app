# tmf-voucher-app

Spring Boot service implementing the **TMF620 Product Catalog API (v5)**.

This repository contains the application layer of the TMF Voucher Platform and is designed to be deployed via GitOps on AWS EKS.

---

## Overview

- Spring Boot 3.3 / Java 17 service
- TMF620 API interfaces generated from OpenAPI specification
- H2 in-memory database for local development
- Containerized with a multi-stage Docker build
- CI pipelines for testing, security scanning, image build, and publishing

---

## Repository Structure

```

services/
└── tmf620-product-catalog/
├── src/
├── pom.xml
├── Dockerfile
└── mvnw

````

---

## How it fits in the platform

| Layer | Repo |
|---|---|
| Application (this repo) | `tmf-voucher-app` |
| Kubernetes (GitOps) | `platform-gitops` |
| Infrastructure (Terraform) | `platform-infra` |

This repository does not deploy directly.

- CI builds and pushes container images to ECR
- Image tags are updated in the GitOps repository
- Flux reconciles and applies changes to the cluster

---

## Run locally

### Requirements

- Java 17+

### Start the service

```bash
cd services/tmf620-product-catalog
./mvnw spring-boot:run
````

The application runs using an **H2 in-memory database** — no external dependencies required.

### Endpoints

| Purpose             | URL                                                                                                                                                    |
| ------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------ |
| ProductOffering API | [http://localhost:8080/tmf-api/productCatalogManagement/v5/productOffering](http://localhost:8080/tmf-api/productCatalogManagement/v5/productOffering) |
| Swagger UI          | [http://localhost:8080/tmf-api/productCatalogManagement/v5/swagger-ui.html](http://localhost:8080/tmf-api/productCatalogManagement/v5/swagger-ui.html) |
| Health check        | [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health)                                                                         |

---

## Build container

```bash
cd services/tmf620-product-catalog
docker build -t tmf620-product-catalog .
```

* Multi-stage build (Temurin JDK → JRE)
* Runs as non-root user
* Includes OpenTelemetry Java agent for instrumentation

---

## CI/CD

This repository uses multiple GitHub Actions workflows:

### CI (main branch / PR)

* Runs tests (Maven)
* Enforces code coverage threshold
* Performs security scans (filesystem and container)
* Builds and pushes image to ECR (commit SHA tag)
* Signs image (cosign)
* Generates SBOM (CycloneDX)
* Updates staging environment in GitOps repo

### Release

* Semantic versioning based on commits
* Creates version tags (`vX.Y.Z`)

### Build Release

* Builds and publishes versioned images
* Signs images and generates SBOM

### Production Promotion

* Manual workflow
* Promotes a specific version to production via GitOps update

Authentication to AWS is handled via **OIDC federation** (no stored credentials).

---

## Observability & Runtime

* Spring Boot Actuator enabled (`health`, `info`, `metrics`)
* OpenTelemetry Java agent included in container image
* Structured JSON logging via Logback encoder

---

## ADRs

Architecture decisions are documented under:

```
docs/adr/
```

Notes:

* Some ADRs describe future or platform-level architecture not fully implemented in this repository.

---

## Related repositories

| Repo                                                                 | Purpose              |
| -------------------------------------------------------------------- | -------------------- |
| [tmf-voucher-app](https://github.com/ballafarhad/tmf-voucher-app) | Application layer    |
| [platform-gitops](https://github.com/ballafarhad/platform-gitops) | Kubernetes manifests |
| [platform-infra](https://github.com/ballafarhad/platform-infra)   | AWS infrastructure   |


## Limitations

- Only TMF620 API is implemented
- No persistent database configured (H2 used for local development)
- Other platform components (orders, payments, notifications) are not part of this repository

