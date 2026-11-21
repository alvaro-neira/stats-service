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

Runs on cluster `my-cluster1` (us-central1, project `project1-472613`), exposed at https://stats.camphoto.app/comments via GKE Ingress + ManagedCertificate, behind Identity-Aware Proxy (see below). To deploy a new version:

```bash
./mvnw clean package   # Dockerfile copies target/*.jar; .gcloudignore must keep target/ in the upload
gcloud builds submit --tag us-central1-docker.pkg.dev/project1-472613/my-repo/stats-service:vN
# bump the image tag in k8s-deployment.yaml, then:
kubectl apply -f k8s-deployment.yaml
kubectl rollout status deployment/stats-service
```

### Access: Identity-Aware Proxy

`/comments` lists every support-form submission (names, emails, IP addresses, messages), so it
must never be reachable without signing in. `backend-config.yaml` turns IAP on for every path,
so an anonymous request gets a 302 to Google sign-in. Never apply a BackendConfig without the
`iap` block.

- **Who can get in** is IAM on the backend service, not a file in this repo:
  `gcloud iap web get-iam-policy --resource-type=backend-services --service=k8s1-a329d558-default-stats-service-lb-80-34b04c51`.
  To add or remove an account, use `add-iam-policy-binding` / `remove-iam-policy-binding` with role
  `roles/iap.httpsResourceAccessor`. An account also has to be a test user on the OAuth consent screen.
  The backend service name is derived from the GKE Service. If the Service or Ingress is recreated, the
  name changes, the bindings are gone, and nobody gets in until they are added again (it fails closed).
- **OAuth client.** The project has no Cloud organization, so IAP can't use Google's managed OAuth client.
  The custom Web client "IAP stats" lives in the Cloud Console (Google Auth Platform > Clients). Its consent
  screen is External, publishing status Testing. The client's redirect URI is
  `https://iap.googleapis.com/v1/oauth/clientIds/<client id>:handleRedirect`. The ID and secret are in
  the Kubernetes secret `iap-oauth-client` (keys `client_id`, `client_secret`). Google deprecated the API
  for creating these clients in January 2025, so a replacement client has to be made in the console.
- **Noindex.** The load balancer adds `X-Robots-Tag: noindex` (`customResponseHeaders` in the
  BackendConfig).
- **HTTPS redirect.** `frontend-config.yaml` redirects plain `http://` to `https://`.
- **Required API.** `gcloud iap web ...` needs the Cloud Resource Manager API, which is enabled in the project.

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