# ptiago.pxrtal
Portal for my projects :)

## Run it

Copy `.env.example` to `.env` and set your own values. Then start the whole portal with Docker, at http://localhost:3000:

```bash
docker compose --profile portal up -d --build
```

For development, `docker compose up -d` starts only the database.
