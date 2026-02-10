import React from "react";
import { View, ActivityIndicator, StyleSheet, Text } from "react-native";
import { Colors, Typography } from "../../theme";

/**
 * Loader fullscreen
 * Equivalente a components/Loader/Loader.tsx de Flowin
 */
interface LoaderProps {
  label?: string;
  overlay?: boolean;
}

export function Loader({ label, overlay = true }: LoaderProps) {
  return (
    <View style={[styles.container, overlay && styles.overlay]}>
      <View style={styles.content}>
        <ActivityIndicator size="large" color={Colors.primary} />
        {label && <Text style={styles.label}>{label}</Text>}
      </View>
    </View>
  );
}
const styles = StyleSheet.create({
  container: {
    ...StyleSheet.absoluteFillObject,
    justifyContent: "center",
    alignItems: "center",
    zIndex: 999,
  },
  overlay: {
    backgroundColor: "rgba(255, 255, 255, 0.85)",
  },
  content: {
    alignItems: "center",
    gap: 12,
  },
  label: {
    ...Typography.bodySmall,
    color: Colors.textSecondary,
  },
});
