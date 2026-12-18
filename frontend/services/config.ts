
/**
 * API configuration.
 *
 * Browser requests use the same-origin Next.js proxy.
 * Server-side requests connect directly to the backend.
 */

/**
 * Used by browser-side Axios requests and public media URLs.
 * Next.js rewrites /api/v1/* to the configured backend.
 */
export const BROWSER_API_BASE_URL = "/api/v1";

/**
 * Used by Next.js Server Components and server-side data fetching.
 * Configure API_SERVER_URL in the deployment environment.
 */
export const SERVER_API_BASE_URL =
  process.env.API_SERVER_URL ?? "http://localhost:8080/api/v1";
