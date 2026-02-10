import React, {
  createContext,
  useCallback,
  useEffect,
  useMemo,
  useState,
} from "react";
import * as SecureStore from "expo-secure-store";
import * as authServiceApi from "../../services/auth.service";
import type {
  SessionUser,
  LoginRequest,
  RegisterRequest,
  AuthResponse,
  GlobalRole,
} from "../../models";
import {
  getAccessToken,
  getRefreshToken,
  saveTokens,
  clearTokens,
  setSessionExpiredHandler,
} from "../../utils";

const USER_INFO_KEY = "user_info";

/**
 * Contexto de autenticación
 * El JWT del backend solo incluye (sub=email, authorities, type).
 * La info del usuario (id, nombre, rol) viene en AuthResponse.user,
 * se persiste en SecureStore y se restaura en el arranque.
 */

export interface AuthContextType {
  user: SessionUser | null;
  isLoading: boolean;
  isAuthenticated: boolean;
  login: (data: LoginRequest) => Promise<void>;
  register: (data: RegisterRequest) => Promise<void>;
  logout: () => Promise<void>;
  hasRole: (role: GlobalRole) => boolean;
}

export const AuthContext = createContext<AuthContextType | null>(null);

/** Extrae SessionUser de la respuesta del servidor */
function buildSessionUser(res: AuthResponse): SessionUser {
  return {
    id: res.user.id,
    email: res.user.email,
    fullName: `${res.user.firstName} ${res.user.lastName}`.trim(),
    role: res.user.role,
  };
}

async function persistUser(user: SessionUser): Promise<void> {
  await SecureStore.setItemAsync(USER_INFO_KEY, JSON.stringify(user));
}

async function loadPersistedUser(): Promise<SessionUser | null> {
  const raw = await SecureStore.getItemAsync(USER_INFO_KEY);
  if (!raw) return null;
  try {
    return JSON.parse(raw) as SessionUser;
  } catch {
    return null;
  }
}

async function clearPersistedUser(): Promise<void> {
  await SecureStore.deleteItemAsync(USER_INFO_KEY);
}

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<SessionUser | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  // ── Restaurar sesión al montar ─────────────────
  useEffect(() => {
    async function restoreSession() {
      try {
        const token = await getAccessToken();
        if (token) {
          const savedUser = await loadPersistedUser();
          if (savedUser) {
            setUser(savedUser);
          } else {
            // Tiene token pero no info de usuario → forzar re-login
            await clearTokens();
          }
        }
      } catch {
        await clearTokens();
        await clearPersistedUser();
      } finally {
        setIsLoading(false);
      }
    }
    restoreSession();
  }, []);

  // ── Registrar handler de sesión expirada ───────
  useEffect(() => {
    setSessionExpiredHandler(async () => {
      setUser(null);
      await clearPersistedUser();
    });
  }, []);

  // ── Login ──────────────────────────────────────
  const login = useCallback(async (data: LoginRequest) => {
    const response = await authServiceApi.login(data);
    await saveTokens(response.accessToken, response.refreshToken);
    const sessionUser = buildSessionUser(response);
    await persistUser(sessionUser);
    setUser(sessionUser);
  }, []);

  // ── Register ───────────────────────────────────
  const register = useCallback(async (data: RegisterRequest) => {
    const response = await authServiceApi.register(data);
    await saveTokens(response.accessToken, response.refreshToken);
    const sessionUser = buildSessionUser(response);
    await persistUser(sessionUser);
    setUser(sessionUser);
  }, []);

  // ── Logout ─────────────────────────────────────
  const logout = useCallback(async () => {
    try {
      const refreshToken = await getRefreshToken();
      if (refreshToken) {
        await authServiceApi.logout(refreshToken);
      }
    } catch {
      // Silenciar error de logout en servidor
    } finally {
      await clearTokens();
      await clearPersistedUser();
      setUser(null);
    }
  }, []);

  // ── Verificar rol ──────────────────────────────
  const hasRole = useCallback(
    (role: GlobalRole) => user?.role === role,
    [user],
  );

  const value = useMemo<AuthContextType>(
    () => ({
      user,
      isLoading,
      isAuthenticated: !!user,
      login,
      register,
      logout,
      hasRole,
    }),
    [user, isLoading, login, register, logout, hasRole],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
