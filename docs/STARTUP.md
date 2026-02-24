# Startup — Local Development

This file contains quick, copy-paste commands and smoke-test instructions for running the project locally.

## Local run

Run tests then start the app in development mode:

```bash
./gradlew test
./gradlew bootRun
```

## Prerequisites

- Install JDK 21 (project toolchain target). On macOS using Homebrew:

```bash
brew install --cask temurin
```

- Make the Gradle wrapper executable (once):

```bash
chmod +x ./gradlew
```

## Run tests

```bash
./gradlew test
```

## Run in development

```bash
./gradlew bootRun
```

## Build and run a standalone jar

```bash
./gradlew bootJar
java -jar build/libs/realtime-gif-chat-0.0.1-SNAPSHOT.jar --server.port=8080
```

## Smoke test the media API

Upload a GIF (replace `/path/to/demo.gif`):

```bash
curl -v -F "file=@/path/to/demo.gif" http://localhost:8080/api/media/upload
```

Fetch the GIF (replace `<fileName>` from the upload response):

```bash
curl http://localhost:8080/api/media/files/<fileName> --output demo.gif
```

## Notes

- The project expects GIF uploads over HTTP and metadata over STOMP. The STOMP endpoint is `/ws` and application destinations are under `/app/**`.
- If you prefer containerized runs, see the `docker-compose.yml` at the project root and the `Dockerfile`.

## Makefile

This repository includes a `Makefile` with convenient targets for common tasks. From the project root you can run:

```bash
make help         # show available targets
make build        # build runnable jar (delegates to ./gradlew bootJar)
make test         # run the test suite (./gradlew test)
make run          # run the app in development (./gradlew bootRun)
make docker-build # build the Docker image
make docker-up    # bring up containers (docker compose up --build -d)
make docker-down  # stop containers (docker compose down)
make smoke-upload FILE=/path/to/demo.gif  # upload a GIF to the running server
```

The `smoke-upload` target expects an environment variable `FILE` with the path to a GIF file.

## Docker Compose

You can run the application in Docker using the provided `docker-compose.yml` and `Dockerfile`.

Build and start the containerized app:

```bash
docker compose up --build -d
```

Follow logs:

```bash
docker compose logs -f
```

Stop and remove the containers:

```bash
docker compose down
```

If you prefer to build the image locally first and then run compose, use:

```bash
make docker-build
docker compose up -d
```

Notes:
- The app exposes port `8080` by default. If you change the host port mapping in `docker-compose.yml`, update the smoke-test URLs accordingly.
- Use `make smoke-upload FILE=/path/to/demo.gif` after the container is running to test the upload endpoint.
