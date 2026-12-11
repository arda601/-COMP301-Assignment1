# station-web

React + TypeScript front end (Vite) for the charging station platform. The first screen lists
stations and filters them by city, connector type and availability (milestone M3).

## Requirements

- Node.js 20.19+ or 22.12+ (required by Vite)
- A running `station-service` (default: `http://localhost:8082`)

## Run

```bash
cd station-web
npm install
npm run dev
```

Open http://localhost:5173.

The Vite dev server forwards every `/api/...` request to station-service, so no CORS setup is
needed. To send requests to the API gateway instead, set `API_PROXY_TARGET`:

```bash
API_PROXY_TARGET=http://localhost:8080 npm run dev
```

## Scripts

| Command           | Description                               |
|-------------------|-------------------------------------------|
| `npm run dev`     | Start the development server              |
| `npm run build`   | Type-check and build into `dist/`         |
| `npm run preview` | Serve the production build locally        |
| `npm run lint`    | Run Oxlint                                |

## Structure

```
src/
  api/stations.ts                  API types, query builder, RFC 7807 error handling
  hooks/useStations.ts             Loads stations when filters change (city input is debounced)
  components/StationFiltersBar.tsx City / connector / availability filters
  components/StationCard.tsx       One station in the list
  App.tsx                          Listing screen
```
