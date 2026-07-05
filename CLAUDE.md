# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a Spring Boot microservice called `stats-service` for the CamPhoto application. It manages comment statistics and displays using GCP Firestore as the data store and Thymeleaf for web templates.

## Build and Development Commands

### Maven Commands
- **Build the project**: `mvn clean compile`
- **Run tests**: `mvn test`
- **Run the application**: `mvn spring-boot:run`
- **Package the application**: `mvn clean package`

### Development Server
- **Local development**: The application runs on port 5000 (configured in application.properties)
- **Hot reload**: Spring Boot DevTools is included for automatic restart during development

### Deployment (GKE Autopilot)

Runs on cluster `my-cluster1` (us-central1, project `project1-472613`), exposed at https://stats.camphoto.app/comments via GKE Ingress + ManagedCertificate. To deploy a new version:

```bash
./mvnw clean package   # Dockerfile copies target/*.jar; .gcloudignore must keep target/ in the upload
gcloud builds submit --tag us-central1-docker.pkg.dev/project1-472613/my-repo/stats-service:vN
# bump the image tag in k8s-deployment.yaml, then:
kubectl apply -f k8s-deployment.yaml
kubectl rollout status deployment/stats-service
```

Firestore auth uses Workload Identity: `roles/datastore.user` is granted to the pod's principal (`.../workloadIdentityPools/project1-472613.svc.id.goog/subject/ns/default/sa/default`) — no key files or credential env vars. kubectl needs `gke-gcloud-auth-plugin` (installed as a gcloud component, symlinked into /opt/homebrew/bin).

## Architecture

### Package Structure
- `com.camphotoapp.common.model` - Shared Firestore entity models (kept in sync with comment-service)
- `com.camphotoapp.stats.controller` - Web controllers for Thymeleaf views
- `com.camphotoapp.stats.repository` - Data access layer for Firestore operations

### Key Components

**Firestore Integration**:
- Uses Spring Cloud GCP (`spring-cloud-gcp-starter-data-firestore`) with `FirestoreTemplate`
- GCP project `project1-472613`; needs Application Default Credentials (`gcloud auth application-default login` locally)
- `Comment` entity maps to the `comments` collection with `commentId` as the document id

**Data Model**:
- Comments have type, status, attachments, locale, and audit fields
- Shared with comment-service, which writes the documents this service reads

**Web Layer**:
- Thymeleaf templates in `src/main/resources/templates/`
- Controllers serve HTML views, not REST APIs
- Comment listing at `/comments` endpoint

### Technology Stack
- Spring Boot 3.5.4 with Java 17
- GCP Firestore (Spring Cloud GCP) for persistence
- Thymeleaf for server-side templating
- Lombok for reducing boilerplate code
- Spring Boot DevTools for development