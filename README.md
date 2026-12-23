# URL Shortener

A small REST service that turns long web addresses into short links. Built with Java 17, Spring Boot 3, Spring Data JPA and H2.

## API

| Request | Result |
|---|---|
| `POST /api/links` with `{"url": "https://example.com/a/long/path"}` | `201 Created` with the code and short link |
| `GET /{code}` | `302 Found`, redirecting to the original address |

An invalid address returns `400`, and an unknown code returns `404`.

## How it works

1. The address is checked and saved, and the database gives it a unique id.
2. The id is written in **Base62** (`0-9`, `A-Z`, `a-z`) to make the short code. For example, id 125 becomes `21`.
3. Opening the short link turns the code back into the id and looks it up by primary key.

## Design decisions

| Decision | Reason |
|---|---|
| Code comes from the id | Ids are unique, so two links can never get the same code. There is no retry logic and no extra column or index. |
| Base62 | It uses only letters and digits, which are safe in a URL. Six characters cover more than 56 billion links. |
| `302`, not `301` | Browsers may remember a `301` and stop calling the service. |
| Only `http` and `https` | Blocks unsafe links such as `javascript:`. |

## Limitations

- Codes follow on from each other, so they can be guessed. Private links would need random codes.
- H2 runs in memory, so links are lost on restart. PostgreSQL would be the next step.
- Shortening the same address twice creates two codes.

## Run it

Needs Java 17+ and Maven.

```bash
mvn test
mvn spring-boot:run
```

```bash
curl -i -X POST http://localhost:8080/api/links -H "Content-Type: application/json" -d "{\"url\":\"https://example.com\"}"
curl -i http://localhost:8080/1
```
