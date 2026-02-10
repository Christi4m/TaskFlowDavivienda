/**
 * Registro de loading global fuera de React
 * Patrón bridge - idéntico a loading.util.ts de Flowin
 */
let setLoadingFn: ((loading: boolean) => void) | null = null;

export function registerSetLoading(fn: (loading: boolean) => void): void {
  setLoadingFn = fn;
}

export function showGlobalLoader(): void {
  setLoadingFn?.(true);
}

export function hideGlobalLoader(): void {
  setLoadingFn?.(false);
}
