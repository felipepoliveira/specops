/// <reference types="vite/client" />

interface ImportMetaEnv {
  /** Origem da API (ex.: https://api.specops.app). Vazio = mesma origem. */
  readonly VITE_API_BASE_URL?: string
  /** Alvo do proxy de /api no `npm run dev`. Padrão: http://localhost:8080. */
  readonly VITE_API_PROXY_TARGET?: string
}

interface ImportMeta {
  readonly env: ImportMetaEnv
}
