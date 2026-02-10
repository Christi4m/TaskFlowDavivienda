import * as SecureStore from "expo-secure-store";
import ENV from "../config/env";

/**
 * Almacenamiento seguro de tokens
 * Equivalente a localStorage de Flowin pero con encriptación nativa
 */
export async function getAccessToken(): Promise<string | null> {
  return SecureStore.getItemAsync(ENV.TOKEN_KEY);
}

export async function getRefreshToken(): Promise<string | null> {
  return SecureStore.getItemAsync(ENV.REFRESH_TOKEN_KEY);
}

export async function saveTokens(
  accessToken: string,
  refreshToken: string,
): Promise<void> {
  await Promise.all([
    SecureStore.setItemAsync(ENV.TOKEN_KEY, accessToken),
    SecureStore.setItemAsync(ENV.REFRESH_TOKEN_KEY, refreshToken),
  ]);
}

export async function clearTokens(): Promise<void> {
  await Promise.all([
    SecureStore.deleteItemAsync(ENV.TOKEN_KEY),
    SecureStore.deleteItemAsync(ENV.REFRESH_TOKEN_KEY),
  ]);
}
