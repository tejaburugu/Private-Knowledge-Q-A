# Private Knowledge Q&A

A small web app to upload documents, list them, and ask questions with **source attribution** (which document and passage the answer came from). Backend: **Spring Boot**; frontend: static HTML/JS served by the same app.

## Features

- **Upload** text documents (.txt, .md, .text)
- **List** all uploaded documents
- **Ask** a question and get an answer built from relevant passages
- **Sources** show document name and the exact excerpt used

## Run locally

### With Java 17 + Maven

```bash
mvn spring-boot:run
```

Or build and run the JAR:

```bash
mvn package -DskipTests
java -jar target/private-knowledge-qa-1.0.0.jar
```

If you use the Maven Wrapper (`mvnw` / `mvnw.cmd`), replace `mvn` with `./mvnw` or `mvnw.cmd`.

Open **http://localhost:8080**.

### With Docker (one command)

```bash
docker build -t private-knowledge-qa .
docker run -p 8080:8080 private-knowledge-qa
```

Open **http://localhost:8080**.

## Configuration

Copy `.env.example` to `.env` and adjust if needed. Do **not** commit API keys or secrets.

| Variable | Description |
|----------|-------------|
| `PORT` | Server port (default `8080`). Hosting platforms often set this. |
| `DOCUMENTS_PATH` | Directory for uploaded files (default `./data/documents`). |

## Hosting (live link)

The app is ready to host on any platform that supports Docker or a JAR.

### Render

1. Push this repo to GitHub.
2. In [Render](https://render.com): **New → Web Service**, connect the repo.
3. Set **Runtime** to **Docker** (use the included `Dockerfile`).
4. Add environment variable `PORT=8080` if not auto-set.
5. Deploy. Your live link will be `https://<service-name>.onrender.com`.

**Note:** On Render’s free tier, the filesystem is ephemeral; uploaded documents may be lost on restart. For persistent storage you’d add a database or object store.

### Railway / Fly.io / other

- **Railway:** Connect repo, use Dockerfile, set `PORT` if required.
- **Fly.io:** `fly launch` and use the Dockerfile; set `PORT=8080` in `fly.toml` or env.

## Tech stack

- **Backend:** Spring Boot 3.2, Java 17
- **Storage:** Files on disk (no DB required)
- **Q&A:** Relevance scoring over document paragraphs; answers are composed from top excerpts with source citations

## Security

- No API keys or passwords in code; use `.env` and `.env.example` for configuration.
- Only `.txt`, `.md`, and `.text` uploads are accepted.

## License

MIT.
