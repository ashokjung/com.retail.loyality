# Retail loyalty API

REST API for managing loyalty customers. Java 21, Spring Boot 4, MongoDB.

## Run it

Needs Docker.

```sh
make up      # app on http://localhost:8081, MongoDB on localhost:27017
make logs
make down
```

Swagger UI: `make swagger`, or open http://localhost:8081/swagger-ui.html

To run from source instead (needs JDK 21+ and Maven): `make run`. Run `make` to see all commands.

## Use it

```sh
TOKEN=$(curl -s localhost:8081/authenticate -H 'Content-Type: application/json' \
  -d '{"username":"clubcardAdminUser","password":"password"}' | sed 's/.*"token":"\([^"]*\)".*/\1/')

curl localhost:8081/api/v1/customer -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"firstName":"Asha","lastName":"Rao","age":35,"dateOfbirth":"1990-05-17","gender":"FEMALE"}'
```

| Method | Path | |
|---|---|---|
| POST | `/authenticate` | Get a token (valid for 5 hours) |
| POST | `/api/v1/customer` | Create a customer; returns `customerId` |
| PUT | `/api/v1/customer/{customerId}` | Replace a customer |
| PUT | `/api/v1/customer/address/{customerId}` | Replace the address |
| PUT | `/api/v1/customer/contact/{customerId}` | Replace the contact details |
| GET | `/actuator/health` | Health |

## Configure it

Copy `.env.example` to `.env` for Docker Compose, or set environment variables:

| Variable | Default | |
|---|---|---|
| `MONGODB_URI` | local MongoDB | Connection string (Compose builds it from `MONGO_USERNAME` and `MONGO_PASSWORD`) |
| `JWT_SECRET` | random at each start | Signing secret, at least 64 bytes: `openssl rand -hex 64` |
| `ADMIN_USERNAME` | `clubcardAdminUser` | |
| `ADMIN_PASSWORD_HASH` | hash of `password` | BCrypt hash: `make password-hash` |
| `LOG_FILE` | `logs/retail-loyality.log` | Empty logs to the console only |

**The default credentials are public. Set `ADMIN_PASSWORD_HASH`, `JWT_SECRET` and the MongoDB password in any real deployment.**

## Test it

`make test` runs the unit tests. `make verify` adds integration tests against a real MongoDB (needs Docker) and writes
coverage to `target/site/jacoco`.

## CI and Docker Hub

`.github/workflows/ci.yml` uses the reusable workflows of
[github-actions-platform](https://github.com/ashokjung/github-actions-platform). Every run does tests, an 80% coverage
gate, Checkstyle, SpotBugs, security scans, and an image build and scan. If all of that passes, an image for amd64 and
arm64 is pushed:

| Event | Tags on `<user>/com.retail.loyality` |
|---|---|
| Pull request | none |
| Push to `master` | `latest`, `master`, `sha-<commit>` |
| Tag `v1.2.3` | `1.2.3`, `1.2`, `sha-<commit>` |

Add these once in the GitHub repository under Settings > Secrets and variables > Actions > Secrets:

- `DOCKERHUB_USERNAME`: your Docker Hub user name
- `DOCKERHUB_TOKEN`: a Docker Hub access token with read and write permission
