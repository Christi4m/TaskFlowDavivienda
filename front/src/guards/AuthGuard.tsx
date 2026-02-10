import React from "react";
import { Redirect } from "expo-router";
import { useAuth } from "../hooks";

/**
 * Guard de autenticación
 * Equivalente a guards/AuthGuard.tsx de Flowin
 * Redirige a login si el usuario no está autenticado
 */
export function AuthGuard({ children }: { children: React.ReactNode }) {
  const { isAuthenticated, isLoading } = useAuth();

  if (isLoading) return null; // Splash screen se encarga del loading

  if (!isAuthenticated) {
    return <Redirect href="/(auth)/login" />;
  }

  return <>{children}</>;
}
