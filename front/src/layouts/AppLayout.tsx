import React from "react";
import { View, StyleSheet, type ViewStyle } from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";
import { Colors, Spacing } from "../theme";

/**
 * Layout principal para pantallas autenticadas
 * Equivalente a layouts/PanelLayout/PanelLayout.tsx de Flowin
 * (sin sidebar porque en mobile usamos tabs)
 */
interface AppLayoutProps {
  children: React.ReactNode;
  style?: ViewStyle;
  noPadding?: boolean;
}

export function AppLayout({
  children,
  style,
  noPadding = false,
}: AppLayoutProps) {
  return (
    <SafeAreaView style={styles.safe} edges={["top"]}>
      <View style={[styles.content, !noPadding && styles.padding, style]}>
        {children}
      </View>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  safe: {
    flex: 1,
    backgroundColor: Colors.background,
  },
  content: {
    flex: 1,
  },
  padding: {
    paddingHorizontal: Spacing.md,
  },
});
