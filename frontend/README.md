# E-commerce Frontend

React + Vite + TypeScript UI for product-service: browse/search the product
catalogue, add a product, adjust stock (+1/-1) and deactivate a product.

## Run

1. Start the backend first (from the repo root, needs Java 21 + Maven):
   `mvn -pl common,product-service -am spring-boot:run` — product-service
   listens on http://localhost:8082
   (see `product-service/src/main/resources/application.yml`).
2. Start the UI:
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
   Open http://localhost:5174.

In dev, `/api` is proxied to http://localhost:8082 (see `vite.config.ts`), so
no CORS setup is needed. To call another host (gateway/prod), copy
`.env.example` to `.env` and set `VITE_API_BASE_URL`.

## Build

```bash
npm run build   # type-checks, then outputs dist/
npm run preview
```

## Structure

- `src/api.ts` — typed product-service client (price as amount + currency).
- `src/App.tsx` — catalogue, search, create and stock screens.
- `src/styles.css` — plain CSS, no framework.
