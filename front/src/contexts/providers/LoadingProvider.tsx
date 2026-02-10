import React, { createContext, useCallback, useMemo, useState } from "react";
import { registerSetLoading } from "../../utils";

/**
 * Contexto de loading global
 * Equivalente a contexts/LoadingContext + providers/LoadingProvider de Flowin
 */

export interface LoadingContextType {
  loading: boolean;
  setLoading: (value: boolean) => void;
}

export const LoadingContext = createContext<LoadingContextType | null>(null);

export function LoadingProvider({ children }: { children: React.ReactNode }) {
  const [loading, setLoadingState] = useState(false);

  const setLoading = useCallback((value: boolean) => {
    setLoadingState(value);
  }, []);

  // Registrar bridge para uso fuera de React (interceptores Axios)
  React.useEffect(() => {
    registerSetLoading(setLoading);
  }, [setLoading]);

  const value = useMemo<LoadingContextType>(
    () => ({ loading, setLoading }),
    [loading, setLoading],
  );

  return (
    <LoadingContext.Provider value={value}>{children}</LoadingContext.Provider>
  );
}
