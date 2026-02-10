import React, { useEffect } from "react";
import { Stack } from "expo-router";
import { StatusBar } from "expo-status-bar";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { GestureHandlerRootView } from "react-native-gesture-handler";
import * as SplashScreen from "expo-splash-screen";

import { AuthProvider, LoadingProvider } from "../src/contexts";
import { LoadingHandler } from "../src/components";

// Prevenir cierre del splash hasta que la app esté lista
SplashScreen.preventAutoHideAsync();

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      retry: 2,
      staleTime: 5 * 60 * 1000, // 5 minutos
      gcTime: 10 * 60 * 1000, // 10 minutos
    },
  },
});

/**
 * Layout raíz de la aplicación
 * Árbol de providers: GestureHandler → QueryClient → Loading → Auth → Stack
 * Equivalente al árbol de providers en App.tsx de Flowin
 */
export default function RootLayout() {
  useEffect(() => {
    // Ocultar splash cuando la app esté lista
    SplashScreen.hideAsync();
  }, []);

  return (
    <GestureHandlerRootView style={{ flex: 1 }}>
      <QueryClientProvider client={queryClient}>
        <LoadingProvider>
          <AuthProvider>
            <StatusBar style="auto" />
            <LoadingHandler />
            <Stack screenOptions={{ headerShown: false }}>
              <Stack.Screen name="index" />
              <Stack.Screen name="(auth)" />
              <Stack.Screen name="(app)" />
            </Stack>
          </AuthProvider>
        </LoadingProvider>
      </QueryClientProvider>
    </GestureHandlerRootView>
  );
}
