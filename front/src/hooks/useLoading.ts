import { useContext } from "react";
import { LoadingContext, type LoadingContextType } from "../contexts";

/**
 * Hook de loading global
 * Equivalente a hooks/useLoading.ts de Flowin
 */
export function useLoading(): LoadingContextType {
  const context = useContext(LoadingContext);
  if (!context) {
    throw new Error("useLoading debe usarse dentro de un LoadingProvider");
  }
  return context;
}
