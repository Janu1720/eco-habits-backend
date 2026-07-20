# 🌱 Eco Habits - Backend API

This repository contains the RESTful backend API for **Eco Habits**, a full-stack application designed to help users track their daily eco-friendly tasks, earn medals, and receive personalized sustainability insights powered by AI.

The backend is built with **Spring Boot (Java 17)** and serves as the bridge between the JavaFX desktop client, the PostgreSQL database, and the Google Gemini API.

## 🚀 Tech Stack

* **Language:** Java 17
* **Framework:** Spring Boot (Spring Web, Spring Data JPA)
* **Database:** PostgreSQL (Hosted on Neon)
* **Build Tool:** Maven
* **Containerization:** Docker
* **Deployment:** Render
* **External APIs:** Google Gemini API (for AI sustainability tips)

## 🗄️ Database Schema

The database consists of relational tables managed via Hibernate ORM:
* **`users`**: Manages authentication, eco-scores, and medal counts (Gold, Silver, Bronze).
* **`eco_tasks`**: Stores individual eco-friendly habits logged by users, including timestamps, point values, and optional base64-encoded images.

## ⚙️ Local Setup & Installation

### Prerequisites
* Java Development Kit (JDK) 17
* Maven installed
* A local or cloud PostgreSQL database (e.g., Neon)

### 1. Clone the Repository
git clone https://github.com/yourusername/eco-habits-backend.git
cd eco-habits-backend

### 2. Configure Environment Variables
To keep credentials secure and avoid hardcoding API keys in the source code, create an `application-dev.properties` file or configure your system environment variables with the following:

# Database Configuration
SPRING_DATASOURCE_URL=jdbc:postgresql://<your-neon-db-url>
SPRING_DATASOURCE_USERNAME=<your-db-username>
SPRING_DATASOURCE_PASSWORD=<your-db-password>

# Hibernate / JPA
SPRING_JPA_HIBERNATE_DDL_AUTO=update
SPRING_JPA_SHOW_SQL=true

# Google Gemini API
GEMINI_API_KEY=<your-gemini-api-key>

### 3. Build and Run
mvn clean install
mvn spring-boot:run

The server will start locally on `http://localhost:8080`.

## 🐳 Docker Deployment

This project includes a `Dockerfile` for easy containerization. 

To build the image locally:
docker build -t eco-habits-api .

To run the container:
docker run -p 8080:8080 --env-file .env eco-habits-api

## ☁️ Cloud Hosting (Render)

The production API is configured for deployment on **Render** as a Web Service. 
* Connects directly to the GitHub repository for CI/CD.
* Environment variables (`DB_URL`, `GEMINI_API_KEY`, etc.) are managed securely within the Render dashboard.
* Uses the `-Xmx256m` JVM flag in the build command to optimize memory usage for free-tier hosting constraints.

## 👥 Team

**Janavi Ajit Patil**
* **GitHub:** [@Janu1720](https://github.com/Janu1720)
* **LinkedIn:** [Janavi Patil](https://www.linkedin.com/in/janavi-patil-291942288)

**Sharmee Das**
* **GitHub:** [@DasSharmee06](https://github.com/DasSharmee06)
* **LinkedIn:** [Sharmee Das](https://www.linkedin.com/in/sharmee-das-b18627331/)


## 🤝 Contributing
Contributions, issues, and feature requests are welcome! Feel free to check the issues page.
