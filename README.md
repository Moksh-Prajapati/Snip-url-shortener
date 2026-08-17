# URL Shortener (Spring Boot + MongoDB)

A minimal URL shortener. No Lombok — everything (constructors, getters, setters) is written out explicitly so you can see what's happening.

## Structure

```
src/main/java/com/example/urlshortener/
├── UrlShortenerApplication.java   # entry point
├── model/UrlMapping.java          # what gets stored in MongoDB
├── repository/UrlRepository.java  # talks to MongoDB (Spring Data generates the queries)
├── service/UrlService.java        # business logic: code generation, duplicate handling
└── controller/
    ├── UrlController.java         # HTTP endpoints
    ├── ShortenRequest.java        # incoming JSON shape
    └── ShortenResponse.java       # outgoing JSON shape
```

## Prerequisites

- Java 17+
- Maven
- MongoDB running locally on port 27017 (or update `application.properties`)

Easiest way to get MongoDB running if you don't have it installed:
```
docker run -d -p 27017:27017 --name mongo mongo
```

## Run it

```
mvn spring-boot:run
```

The app starts on `http://localhost:8080`.

## Try it

**Shorten a URL:**
```
curl -X POST http://localhost:8080/api/shorten \
  -H "Content-Type: application/json" \
  -d '{"url": "https://www.google.com"}'
```

Response:
```json
{
  "shortUrl": "http://localhost:8080/aB3xY9",
  "shortCode": "aB3xY9",
  "originalUrl": "https://www.google.com"
}
```

**Visit the short link:**
Paste `http://localhost:8080/aB3xY9` into your browser — it redirects you to the original URL.

**Try an invalid code:**
```
curl -i http://localhost:8080/doesNotExist
```
Returns a `404`.

## What's already handled

- Duplicate submissions of the same long URL return the *same* short code instead of creating a new one
- Basic URL validation (rejects blank or malformed input)
- Click counting on every redirect (`clickCount` field on the stored document)
- Collision-safe code generation (retries if a randomly generated code already exists)

## Natural next steps

- Add expiry dates to links
- Add a `GET /api/stats/{code}` endpoint to check click counts
- Add user accounts + Spring Security so people can manage their own links (see the "v2 with auth" idea from our chat)
- Add a small frontend (even a single HTML page with a form) instead of using curl
Snip-url-shortener
