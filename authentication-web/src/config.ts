export interface AppConfig {
  apiBaseUrl: string;
  featureFlagsEnabled: boolean;
  analyticsKey: string;
}

type Env = Record<string, string | undefined>;

/** Reads all environment-specific values from env vars; nothing is hardcoded. */
export function loadConfig(env: Env = import.meta.env as Env): AppConfig {
  return {
    apiBaseUrl: env.VITE_API_BASE_URL ?? '',
    featureFlagsEnabled: env.VITE_FEATURE_FLAGS_ENABLED === 'true',
    analyticsKey: env.VITE_ANALYTICS_KEY ?? '',
  };
}
