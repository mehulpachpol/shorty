# Shorty: A Scalable URL Shortener with a Real-Time Analytics Pipeline

![Project Architecture Diagram](https://placehold.co/1200x400/000000/FFFFFF?text=System%20Architecture)

Shorty is a high-performance, enterprise-grade URL shortening service built on a modern microservice architecture. It goes beyond simple link creation by incorporating a complete, real-time data analytics pipeline to track, enrich, and visualize clickstream data on a live dashboard. This project serves as a practical implementation of the core concepts discussed in system design literature, including scalability, high availability, caching, rate limiting, and asynchronous processing.

-----

## Core Features

  - **URL Shortening:** Generates unique, non-predictable short keys for any valid URL using a Snowflake ID generator and Base62 encoding.
  - **High-Performance Redirects:** Utilizes a Redis cache for sub-millisecond lookups of frequently accessed URLs, dramatically reducing database load.
  - **Scalability & High Availability:** Runs multiple instances of the core application behind an Nginx load balancer to distribute traffic and ensure the service remains available even if an instance fails.
  - **Rate Limiting:** Protects the shortening API from abuse with a token bucket algorithm implemented using Redis, limiting requests per IP address.
  - **Real-Time Analytics Pipeline:**
      - **Event Capture:** Every click event is captured and streamed into a Kafka topic for asynchronous processing.
      - **Data Enrichment:** A dedicated consumer service enriches each click with GeoIP data (Country/City) and User-Agent information (OS/Browser).
      - **Data Ingestion:** Enriched data is indexed into Elasticsearch for powerful, high-speed querying and aggregation.
  - **Live Dashboard:** A Grafana dashboard visualizes the analytics data from Elasticsearch in real-time, featuring a world map of clicks, time-series graphs, and statistical panels.
  - **Production-Grade Infrastructure:** The entire stack, from the applications to the databases and message queues, is fully containerized and orchestrated with a single Docker Compose file.

-----

## System Architecture

The entire system is designed around a decoupled, event-driven microservice architecture to ensure scalability and resilience.

![Real-time Data Pipeline Architecture](https://placehold.co/800x300/1a1a1a/FFFFFF?text=User%20%E2%86%92%20Nginx%20%E2%86%92%20App%20%E2%86%92%20Kafka%20%E2%86%92%20Consumer%20%E2%86%92%20Elasticsearch%20%E2%86%92%20Grafana)

### Data Flow for Analytics

1.  **Request:** A user's `GET /{shortKey}` request first hits the **Nginx** load balancer.
2.  **Event Production:** Nginx forwards the request to one of the **Spring Boot `app` instances**. The app instantly serves the redirect and asynchronously publishes a `UrlClickedEvent` containing the user's IP and User-Agent to a **Kafka** topic. The core redirect is never blocked by analytics processing.
3.  **Consumption & Enrichment:** The **`analytics-consumer`** service, listening to the Kafka topic, picks up the event. It uses a local MaxMind database to perform a GeoIP lookup on the IP address and the Yauaa library to parse the User-Agent string.
4.  **Ingestion:** The consumer sends the final, enriched JSON document to **Elasticsearch**, where it is indexed.
5.  **Visualization:** **Grafana** is configured with Elasticsearch as a data source and periodically queries it to populate the live analytics dashboard.

-----

## Technology Stack

| Category               | Technology / Tool                                     | Purpose                                                      |
| ---------------------- | ----------------------------------------------------- | ------------------------------------------------------------ |
| **Backend Services** | Java 17, Spring Boot 3                                | Core application logic and microservices.                    |
| **Load Balancer** | Nginx                                                 | Reverse proxy and load balancing across application replicas.  |
| **Database** | MySQL 8.0                                             | Primary data store for URL mappings.                         |
| **In-Memory Cache** | Redis                                                 | Caching for fast URL lookups and rate limiting.              |
| **Streaming Platform** | Apache Kafka (KRaft mode)                             | Asynchronous message queue for streaming click events.         |
| **Search & Analytics** | Elasticsearch                                         | Storing, indexing, and querying enriched analytics data.     |
| **Visualization** | Grafana                                               | Building and displaying the real-time analytics dashboard.   |
| **Containerization** | Docker, Docker Compose                                | Containerizing and orchestrating the entire multi-service stack. |
| **Build Tool** | Maven                                                 | Dependency management and project build.                     |
| **Libraries** | Spring Data JPA, Spring Kafka, Spring Data Elasticsearch, Apache Commons Validator, Yauaa | Key libraries for data access, messaging, and validation.      |

-----

## 🚀 Getting Started

The entire project is orchestrated with Docker Compose. You will need **Docker** and **Docker Compose** installed on your machine to run it.

### 1\. Project Structure

This project contains two main sub-directories which should be parallel to each other:

  - `shorty/`: The main URL shortener application, Nginx config, and the `docker-compose.yml` file.
  - `analytics-consumer/`: The separate microservice for processing analytics data.

### 2\. Configure Environment Variables

The project uses a `.env` file to manage secrets and configurations.

In the `shorty` directory, create a file named `.env` and add the following content, replacing the placeholder with your own secure password:
