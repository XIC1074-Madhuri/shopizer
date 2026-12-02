# authentication-web

Scaffold for the Authentication Web experience (story `SCAFFOLD-frontend-app`, **AC-1**).
Stack: Vite + React + TypeScript + React Router. Route shell only: `/login`,
`/forgot-password`, `/reset-password/*`. No auth logic or backend calls.

## Run locally

    cp .env.example .env.local
    npm install
    npm run dev

Scripts: `npm run lint`, `npm run format`, `npm run build`, `npm test`.

## Verification (AC-1)

`src/test/ac1.test.tsx` renders each route shell and checks env-only config loading.

## Unresolved gaps (AC-1)

- Framework choice (Vite/React/TS) was not specified by the spec; chosen as the smallest reasonable scaffold.
- No component/MFE decomposition, UX artifacts or design tokens were available in the repo; pages are placeholders.
- No test commands are declared for this repository (darkfactory.yml), so the platform will not run these tests.
