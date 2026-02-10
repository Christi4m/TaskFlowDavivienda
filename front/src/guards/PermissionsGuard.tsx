import React from "react";
import { Redirect } from "expo-router";
import { useAuth } from "../hooks";
import type { UserRole } from "../models";

/**
 * Guard de permisos (roles)
 * Equivalente a guards/PermissionsGuard.tsx de Flowin
 */
interface PermissionsGuardProps {
  children: React.ReactNode;
  allowedRoles: UserRole[];
}

export function PermissionsGuard({
  children,
  allowedRoles,
}: PermissionsGuardProps) {
  const { user } = useAuth();

  if (!user || !allowedRoles.includes(user.role)) {
    return <Redirect href="/(app)/(tabs)/projects" />;
  }

  return <>{children}</>;
}
