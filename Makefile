# Same name as CI, which uses the GitHub repository name.
IMAGE_NAME ?= com.retail.loyality
TAG        ?= latest
SONAR_URL  ?= http://localhost:9000
OPEN       ?= $(if $(filter Darwin,$(shell uname)),open,xdg-open)

.DEFAULT_GOAL := help
.PHONY: help build test verify run up down logs ps swagger db clean-data docker-build docker-push \
        password-hash security-scan sonar clean

help: ## Show this help
	@grep -hE '^[a-z-]+:.*## ' $(MAKEFILE_LIST) | awk -F ':.*## ' '{printf "  %-15s %s\n", $$1, $$2}'

build: ## Build the jar without running tests
	mvn -B package -DskipTests

test: ## Run the unit tests
	mvn -B test

verify: ## Run unit and integration tests with coverage (needs Docker)
	mvn -B verify

run: db ## Run the app from source against MongoDB in Docker
	mvn spring-boot:run

db: ## Start only MongoDB
	docker compose up -d --wait mongodb

up: ## Build and start the app and MongoDB
	docker compose up -d --build --wait

down: ## Stop everything, keeping the data
	docker compose down

clean-data: ## Stop everything and DELETE the database
	docker compose down -v

logs: ## Follow the app log
	docker compose logs -f app

ps: ## Show container status
	docker compose ps

swagger: ## Open Swagger UI in the browser (the app must be running)
	@address=$$(docker compose port app 8081 2>/dev/null); \
	url="http://$${address:-localhost:8081}/swagger-ui.html"; \
	curl -fsSL -m 5 -o /dev/null "$$url" 2>/dev/null \
		|| { echo "Nothing is answering at $$url. Start the app first: make up"; exit 1; }; \
	echo "Swagger UI: $$url"; \
	$(OPEN) "$$url"

docker-build: ## Build the image for this machine
	docker build -t $(IMAGE_NAME):$(TAG) .

docker-push: ## Build and push a multi-arch image: make docker-push DOCKERHUB_USERNAME=you TAG=1.0.0
	@test -n "$(DOCKERHUB_USERNAME)" || { echo "Set DOCKERHUB_USERNAME"; exit 1; }
	docker buildx build --platform linux/amd64,linux/arm64 -t $(DOCKERHUB_USERNAME)/$(IMAGE_NAME):$(TAG) --push .

password-hash: ## Create a BCrypt hash for ADMIN_PASSWORD_HASH (asks for the password)
	@docker run --rm -it httpd:2.4-alpine htpasswd -nBC 10 admin | sed 's/^admin://'

security-scan: ## Check dependencies for known vulnerabilities (set NVD_API_KEY, the first run is slow)
	mvn -B org.owasp:dependency-check-maven:check

sonar: verify ## Analyse with SonarQube: make sonar SONAR_TOKEN=... [SONAR_URL=...]
	@test -n "$(SONAR_TOKEN)" || { echo "Set SONAR_TOKEN"; exit 1; }
	@SONAR_TOKEN="$(SONAR_TOKEN)" mvn -B org.sonarsource.scanner.maven:sonar-maven-plugin:sonar -Dsonar.host.url=$(SONAR_URL)

clean: ## Remove build output
	mvn -B clean
