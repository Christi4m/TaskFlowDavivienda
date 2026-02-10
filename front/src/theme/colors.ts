/**
 * Paleta de colores de TaskFlow
 * Inspirada en la identidad visual de Davivienda
 */
export const Colors = {
  primary: "#1E3A5F",
  primaryLight: "#2D5A8E",
  primaryDark: "#0F1F33",

  secondary: "#E63946",
  secondaryLight: "#FF6B6B",

  accent: "#F4A261",
  accentLight: "#F4C584",

  success: "#2ECC71",
  successLight: "#A8E6CF",

  warning: "#F39C12",
  warningLight: "#FFEAA7",

  danger: "#E74C3C",
  dangerLight: "#FFCCCC",

  info: "#3498DB",
  infoLight: "#D6EAF8",

  // Neutros
  white: "#FFFFFF",
  background: "#F5F7FA",
  surface: "#FFFFFF",
  border: "#E1E5EB",
  borderLight: "#F0F2F5",

  // Textos
  textPrimary: "#1A1A2E",
  textSecondary: "#6B7280",
  textMuted: "#9CA3AF",
  textInverse: "#FFFFFF",

  // Estados Kanban
  kanban: {
    todo: "#6B7280",
    inProgress: "#3498DB",
    review: "#F39C12",
    done: "#2ECC71",
  },

  // Prioridades
  priority: {
    low: "#2ECC71",
    medium: "#F39C12",
    high: "#E74C3C",
    urgent: "#8B0000",
    critical: "#4A0010",
  },

  // Overlay
  overlay: "rgba(0, 0, 0, 0.5)",
  overlayLight: "rgba(0, 0, 0, 0.2)",
} as const;
