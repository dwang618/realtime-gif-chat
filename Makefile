SHELL := /bin/bash

.PHONY: help build test run docker-build docker-up docker-down smoke-upload

help:
	@echo "Makefile targets:"
	@echo "  build         - build a runnable jar (./gradlew bootJar)"
	@echo "  test          - run the test suite (./gradlew test)"
	@echo "  run           - run the app in development (./gradlew bootRun)"
	@echo "  docker-build  - build Docker image"
	@echo "  docker-up     - docker compose up --build"
	@echo "  docker-down   - docker compose down"
	@echo "  smoke-upload  - curl upload test (set FILE=/path/to/demo.gif)"

build:
	./gradlew bootJar

test:
	./gradlew test

run:
	./gradlew bootRun

docker-build:
	docker build -t realtime-gif-chat .

docker-up:
	docker compose up --build -d

docker-down:
	docker compose down

smoke-upload:
	@if [ -z "$(FILE)" ]; then echo "Usage: make smoke-upload FILE=/path/to/demo.gif"; exit 1; fi
	curl -v -F "file=@$(FILE)" http://localhost:8080/api/media/upload
