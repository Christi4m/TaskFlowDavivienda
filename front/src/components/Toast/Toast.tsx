import React from "react";
import { View, Text, StyleSheet, type ViewStyle } from "react-native";
import { Ionicons } from "@expo/vector-icons";
import { Colors, Spacing, BorderRadius, Typography } from "../../theme";

/**
 * Toast/Snackbar con variantes
 * Equivalente a components/Toast/ToastAlert.tsx de Flowin
 */
type ToastVariant = "success" | "danger" | "info" | "warning";

interface ToastProps {
  variant: ToastVariant;
  title: string;
  description?: string;
  style?: ViewStyle;
}

const VARIANT_CONFIG: Record<
  ToastVariant,
  { bg: string; icon: keyof typeof Ionicons.glyphMap; color: string }
> = {
  success: {
    bg: Colors.successLight,
    icon: "checkmark-circle",
    color: Colors.success,
  },
  danger: {
    bg: Colors.dangerLight,
    icon: "alert-circle",
    color: Colors.danger,
  },
  info: {
    bg: Colors.infoLight,
    icon: "information-circle",
    color: Colors.info,
  },
  warning: {
    bg: Colors.warningLight,
    icon: "warning",
    color: Colors.warning,
  },
};

export function Toast({ variant, title, description, style }: ToastProps) {
  const config = VARIANT_CONFIG[variant];

  return (
    <View style={[styles.container, { backgroundColor: config.bg }, style]}>
      <Ionicons name={config.icon} size={24} color={config.color} />
      <View style={styles.content}>
        <Text style={[styles.title, { color: config.color }]}>{title}</Text>
        {description && <Text style={styles.description}>{description}</Text>}
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flexDirection: "row",
    alignItems: "center",
    padding: Spacing.md,
    borderRadius: BorderRadius.lg,
    gap: Spacing.sm,
  },
  content: {
    flex: 1,
  },
  title: {
    ...Typography.label,
  },
  description: {
    ...Typography.caption,
    color: Colors.textSecondary,
    marginTop: 2,
  },
});
