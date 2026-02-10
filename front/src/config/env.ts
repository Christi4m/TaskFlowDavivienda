/**
 * Configuración de la aplicación
 */

const ENV = {
  API_URL: process.env.EXPO_PUBLIC_API_URL ?? "http://10.0.2.2:8080",
  APP_NAME: "TaskFlow",
  TOKEN_KEY: "access_token",
  REFRESH_TOKEN_KEY: "refresh_token",
} as const;

export default ENV;
