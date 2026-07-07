# EchoRadar

EchoRadar is a Java-based backend application featuring an audio streaming service. It is built using Spring Boot and containerized with Docker for easy deployment and scaling.

## Features
* **Audio Streaming Service:** Core backend logic to handle and stream audio data.
* **Containerized Environment:** Fully dockerized setup using `docker-compose` for local development.
* **Spring Boot Architecture:** Leverages the Spring ecosystem for robust and scalable backend services.

## Prerequisites
Before you begin, ensure you have the following installed on your machine:
* [Java 17+](https://adoptium.net/) (or your preferred JDK version)
* [Docker & Docker Compose](https://www.docker.com/products/docker-desktop/)
* [Maven](https://maven.apache.org/) (Optional, as the Maven wrapper `mvnw` is included)

## Project Structure
* `echoradar/`: The main Spring Boot application backend.
  * `src/main/java/com/vad/echoradar/`: Source code including the `AudioStreamingService`.
  * `Dockerfile`: Container configuration for the backend application.
* `vad-system/`: Associated system component/module.
* `docker-compose.yaml`: Orchestrates the services for local testing and deployment.

## Getting Started

### 1. Clone the repository
```bash
git clone [https://github.com/Vikram13579/Echoradar.git](https://github.com/Vikram13579/Echoradar.git)
cd Echoradar
