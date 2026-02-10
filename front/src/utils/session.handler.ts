/**
 * Registro de callback global para sesión expirada
 * Patrón callback pattern - idéntico a session.handler.ts de Flowin
 */
let onSessionExpired: (() => void) | null = null;

export function setSessionExpiredHandler(handler: () => void): void {
  onSessionExpired = handler;
}

export function triggerSessionExpired(): void {
  if (onSessionExpired) {
    onSessionExpired();
  }
}
