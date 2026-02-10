import { Ionicons } from "@expo/vector-icons";
import type { UserRole } from "../models";

/**
 * Configuración del menú basada en roles
 * Equivalente a config/menu.config.tsx de Flowin
 */
export interface MenuItem {
  key: string;
  label: string;
  icon: keyof typeof Ionicons.glyphMap;
  route: string;
  allowedRoles?: UserRole[];
}

export const menuItems: MenuItem[] = [
  {
    key: "projects",
    label: "Proyectos",
    icon: "folder-outline",
    route: "/(app)/(tabs)/projects",
  },
  {
    key: "profile",
    label: "Perfil",
    icon: "person-outline",
    route: "/(app)/(tabs)/profile",
  },
];

/**
 * Filtra items del menú según el rol del usuario
 */
export function getMenuItemsByRole(role: UserRole): MenuItem[] {
  return menuItems.filter(
    (item) => !item.allowedRoles || item.allowedRoles.includes(role),
  );
}
