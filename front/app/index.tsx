import { Redirect } from "expo-router";
import { useAuth } from "../src/hooks";

/**
 * Pantalla raíz — auto-redirige
 * Equivalente a pages/public/RootRedirect.tsx de Flowin
 */
export default function Index() {
  const { isAuthenticated, isLoading } = useAuth();

  if (isLoading) return null;

  if (isAuthenticated) {
    return <Redirect href="/(app)/(tabs)/projects" />;
  }

  return <Redirect href="/(auth)/login" />;
}
