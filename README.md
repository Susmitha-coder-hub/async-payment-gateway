# Payment Gateway System

A complete, industry-style full-stack payment gateway solution that supports multiple payment methods (Card & UPI), a hosted checkout experience, and a feature-rich merchant dashboard.

## 🚀 Key Features

* **Multiple Payment Methods**: Enables payment processing through Credit/Debit Cards and UPI.
* **Asynchronous Payment Flow**: Uses background workers and Redis queues to process payments and refunds efficiently.
* **Hosted Checkout Experience**: A professional, embeddable checkout interface integrated using a custom SDK.
* **Merchant Dashboard**:

  * Real-time viewing of payment transactions.
  * Webhook configuration secured using HMAC verification.
  * Webhook delivery logs with support for manual retries.
  * Built-in API documentation for developers.
* **Security-Focused Design**:

  * API authentication using API Key and Secret.
  * HMAC-SHA256 based webhook signature validation.
  * Idempotency handling for critical payment operations.
* **Microservices-Based Architecture**: All services are containerized and managed using Docker Compose.

## 🛠 Technology Stack

* **Backend**: Java 17, Spring Boot, Spring Data JPA, Hibernate, Redisson (Redis client).
* **Frontend**: React, Axios, and Vanilla CSS with a premium UI design.
* **Infrastructure & DevOps**: PostgreSQL, Redis, Docker, and Docker Compose.

## 📦 Getting Started

### Prerequisites

* Docker and Docker Desktop
* Node.js (optional, for frontend development)
* Java 17 and Maven (optional, for backend development)

### Running the Application

1. Clone the repository to your local system.
2. Start the complete application stack using:

   ```bash
   docker-compose up --build
   ```
3. Access the running services:

   * **Merchant Dashboard**: `http://localhost:3000`
   * **Checkout Page**: `http://localhost:3001`
   * **Backend API Server**: `http://localhost:8000`

## 🧪 Demo & Testing

Open the `demo.html` file in a browser to test the payment flow using the provided test merchant credentials.

## 📄 API Documentation

The API documentation is available inside the Merchant Dashboard under the **API Documentation** section.

---

## 👤 Project Owner

**GitHub Repository**: [https://github.com/Susmitha-coder-hub/async-payment-gateway](https://github.com/Susmitha-coder-hub/async-payment-gateway)

Maintained and developed as a full-stack payment gateway project demonstrating real-world system design, secure payment processing, and microservices-based architecture.
