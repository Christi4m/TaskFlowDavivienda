import { Stack } from "expo-router";

/**
 * Layout para pantallas de proyecto individual
 */
export default function ProjectLayout() {
  return (
    <Stack screenOptions={{ headerShown: false }}>
      <Stack.Screen name="index" />
      <Stack.Screen name="kanban" />
    </Stack>
  );
}
