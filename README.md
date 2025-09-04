# Data Benchmark API
A Spring Boot application that simulates external API responses and benchmarks different strategies for saving large datasets of user data.
Designed to demonstrate sequential, batched, and asynchronous concurrent processing with metrics collection.

## Features
- Supports multiple strategies for persisting users:
  - Sequential – Saves users one by one.
  - Batched – Saves users in batches (default batch size: 200).
  - Async Concurrent – Saves users in parallel chunks using a configurable thread pool.
- Automatically benchmarks saving strategies on a fixed schedule.
- Metrics collected for each strategy, including:
  - Average time per execution
  - Average throughput (records/second)
  - Threads used
  - Total runs
- Integrates with Spring Boot Actuator and Prometheus for monitoring.

## Getting Started
### Prerequisites
- Java 17+
- Maven 3.9.9
- Spring Boot
- MySQL or other JDBC-compatible database
- [Fake Data](https://github.com/PedroPazini/Fake-Data-API) running (default port: 8081)
- Prometheus for scraping metrics
- Optional: Grafana for visualization of metrics

### Running the Project
1. Make sure the [Fake Data](https://github.com/PedroPazini/Fake-Data-API) API is running on port 8081. You can configure the number of fake users returned if desired.
2. Clone this repository and navigate to the project folder:
    ```bash
      git clone https://github.com/PedroPazini/Data-Benchmark-API.git
      cd Data-Benchmark-Api
    ```
3. Configure your application.yml.example with your infos and rename it without the '.example'.
4. Run the project:
    ```bash
      ./mvnw spring-boot:run
    ```
5. The API will be available at http://localhost:8080.

### Setting up Prometheus
1. Download Prometheus from https://prometheus.io/download/
2. Extract the archive and open a Command Prompt as Administrator.
3. Configure Prometheus with the following prometheus.yml:
    ```bash
        global:
        scrape_interval: 3s
        scrape_timeout: 2s
        evaluation_interval: 3s
        
        scrape_configs:
        - job_name: "prometheus"
          static_configs:
            - targets: ["localhost:9090"]
              labels:
              app: "prometheus"
        
        - job_name: 'spring-boot-app'
          metrics_path: '/actuator/prometheus'
          static_configs:
            - targets: ["127.0.0.1:8080"]
    ``` 
4. Navigate to the Prometheus folder and run:
    ```bash
      cd C:\path\to\prometheus-<version>
      prometheus.exe --config.file=prometheus.yml
    ```
5. Access Prometheus metrics at http://localhost:9090/actuator/prometheus. 
You can monitor User metrics such as average execution time, throughput, threads used, and total runs.

### Optional: Setting up Grafana
1. Download Grafana from https://grafana.com/grafana/download
2. Extract the archive and open a Command Prompt as Administrator.
3. Navigate to the Grafana bind folder and run:
    ```bash
      cd C:\path\to\grafana-<version>\bin
      grafana-server.exe
    ```
4. Open Grafana in your browser: http://localhost:3000 (default credentials: admin / admin)
5. Configure a new Prometheus data source:
- Type: Prometheus
- URL: http://localhost:9090
- Access: Server (default)
6. Create dashboards or import templates to visualize User metrics (average execution time, throughput, threads used, total runs).

## API Endpoints
### Users
| Method | Endpoint                     | Description                                 |
|--------|------------------------------|---------------------------------------------|
| GET    | `/api/v1/users/all` | Returns all users.|

## Project Structure
| Class / Package                                      | Description                                                                       |
|------------------------------------------------------|-----------------------------------------------------------------------------------|
| `DataApplication`                                    | Spring Boot main application class.                                               |
| `AsyncConfig`                                        | Configures a ThreadPoolTaskExecutor for async tasks.                              |
| `ExternalApiConfig`                                  | Provides a RestTemplate bean for external API calls.                              |
| `FakeApiClient`                                      | Fetches fake users from an external API.                                          |
| `UserService/ UserServiceImpl/ UserServiceAsyncImpl` | Service layer for fetching, saving, processing users, and handling async savings. |
| `UserController`                                     | REST controller exposing endpoints to fetch users.                                      |
| `BenchmarkService/ BenchmarkServiceImpl`             | Runs benchmarks on sequential, batch, and async concurrent strategies.                                      |
| `UserMetrics/ StrategyMetrics`                       | Collects metrics per strategy (time, throughput, threads, runs).                                     |
| `User, AbstractEntity, UserDto, UserMapper`          | Entity, DTO, and mapper for user data.                                    |
| `ScheduleUsers`                                      | Runs benchmarks on a fixed schedule (@Scheduled).                                      |
| `RestResponse/ ApiResponse`                          | Wrapper classes for consistent API responses.                                      |

## Technologies
- Spring Boot – REST API and dependency injection framework
- Java 17
- Spring Data JPA – Database persistence
- Hibernate – ORM and batch configuration
- MySQL – Default database (configurable)
- CompletableFuture + @Async – Asynchronous and concurrent processing
- Spring Boot Actuator & Micrometer – Metrics collection
- Maven 3.9.9 – Build and dependency management
- Devtools - Optional runtime dependency for hot reload in development.
- Tomcat - Embedded server for WAR packaging.

## Motivation
This project was created to study multithreading and concurrency. I wanted to explore how different strategies (sequential, batched, and async concurrent) affect the performance and time it takes to save large amounts of data. Metrics help visualize the differences in real time.

## Future Improvements
- Add new strategies using message queues like RabbitMQ.

## Usage
This project can be used for:

- Developers testing large-scale data persistence strategies.
- Learning and experimenting with multithreading, batching, and asynchronous processing in Spring Boot.
- Benchmarking and comparing performance of different save strategies in a database.
- Generating realistic fake data using an external API to simulate external service responses.

## Third-Party API
This project uses [Fake Data](https://github.com/PedroPazini/Fake-Data-API) (MIT License) for generating fake data.

## License
MIT License