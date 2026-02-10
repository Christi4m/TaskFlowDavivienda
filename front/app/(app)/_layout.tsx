import { Redirect, Stack } from "expo-router";
import { useAuth } from "../../src/hooks";

/**
 * Layout del grupo de app (protegido)
 * Equivalente al AuthGuard de Flowin
 */
export default function AppLayout() {
  const { isAuthenticated, isLoading } = useAuth();

  if (isLoading) return null;

  if (!isAuthenticated) {
    return <Redirect href="/(auth)/login" />;
  }

  return (
    <Stack screenOptions={{ headerShown: false }}>
      <Stack.Screen name="(tabs)" />
      <Stack.Screen
        name="project/[id]"
        options={{ animation: "slide_from_right" }}
      />
    </Stack>
  );
}
