# WeatherWise

Full-stack weather application built with Spring Boot 3, Thymeleaf, PostgreSQL,
and the OpenWeatherMap API.

## Features
- Real-time weather for any city worldwide
- 5-day / 3-hourly forecast grouped by day
- Dynamic city photo background via Unsplash
- Search history stored in PostgreSQL
- Trending cities based on global search counts
- In-memory caching with Caffeine (10-minute TTL)
- REST API documented with Swagger / OpenAPI 3
- Abstract class architecture (Template Method Pattern)
- Dockerized with multi-stage build
- Deployed on Render

## Tech Stack
| Layer       | Technology                   |
|-------------|------------------------------|
| Backend     | Spring Boot 3.2, Java 17     |
| Templating  | Thymeleaf + Bootstrap 5      |
| Database    | PostgreSQL + Spring Data JPA |
| Caching     | Spring Cache + Caffeine      |
| REST Docs   | SpringDoc OpenAPI / Swagger  |
| Container   | Docker + Docker Compose      |
| Hosting     | Render                       |

## Run Locally

### 1. Set up PostgreSQL
```sql
CREATE DATABASE weatherwise;
CREATE USER weatheruser WITH PASSWORD 'yourpassword';
GRANT ALL PRIVILEGES ON DATABASE weatherwise TO weatheruser;
```

### 2. Set your API key in application.properties
```properties
weather.api.key=ead22796100706794e034e0c58a36a63
spring.datasource.url=jdbc:postgresql://localhost:5432/weatherwise
spring.datasource.username=weatheruser
spring.datasource.password=yourpassword
```

### 3. Run
```bash
mvn spring-boot:run
```

## Deploy to Render

### 1. Push to GitHub
```bash
git init
git add .
git commit -m "Initial commit"
git branch -M main
git remote add origin https://github.com/yourusername/weatherwise.git
git push -u origin main
```

### 2. Deploy on Render
```
1. Go to render.com
2. Click New → Blueprint
3. Connect your GitHub repo
4. Render reads render.yaml and creates the web service + PostgreSQL
5. In Environment settings, add:
   WEATHER_API_KEY = ead22796100706794e034e0c58a36a63
6. Click Deploy
```

## Live URLs
| URL                                          | Description     |
|----------------------------------------------|-----------------|
| https://weatherwise.onrender.com             | Main app        |
| https://weatherwise.onrender.com/swagger-ui.html | Swagger UI  |
| https://weatherwise.onrender.com/api/v1/weather/current?city=London | REST API |

