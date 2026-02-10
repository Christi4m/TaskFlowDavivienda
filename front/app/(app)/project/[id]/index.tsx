import React, { useState } from "react";
import {
  View,
  Text,
  StyleSheet,
  TouchableOpacity,
  ActivityIndicator,
  FlatList,
  Alert,
} from "react-native";
import { useLocalSearchParams, router } from "expo-router";
import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { Ionicons } from "@expo/vector-icons";

import { AppLayout } from "../../../../src/layouts";
import { Button, Dialog, Input } from "../../../../src/components";
import { projectService } from "../../../../src/services";
import type { ProjectMember } from "../../../../src/models";
import {
  Colors,
  Typography,
  Spacing,
  BorderRadius,
  Shadows,
} from "../../../../src/theme";

export default function ProjectDetailScreen() {
  const { id } = useLocalSearchParams<{ id: string }>();
  const queryClient = useQueryClient();

  const [showAddMember, setShowAddMember] = useState(false);
  const [memberUserId, setMemberUserId] = useState("");

  const {
    data: project,
    isLoading,
    isError,
    error,
    refetch,
  } = useQuery({
    queryKey: ["project", id],
    queryFn: () => projectService.getProjectById(id!),
    enabled: !!id,
    retry: 1,
  });

  const {
    data: members = [],
    isLoading: membersLoading,
    refetch: refetchMembers,
  } = useQuery({
    queryKey: ["project-members", id],
    queryFn: () => projectService.getMembers(id!),
    enabled: !!id,
  });

  const addMemberMutation = useMutation({
    mutationFn: (userId: string) =>
      projectService.addMember(id!, { userId, role: "PROJECT_MEMBER" }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["project-members", id] });
      setShowAddMember(false);
      setMemberUserId("");
    },
    onError: (err: any) => {
      Alert.alert(
        "Error",
        err?.response?.data?.message || "No se pudo agregar el miembro",
      );
    },
  });

  const removeMemberMutation = useMutation({
    mutationFn: (memberId: string) =>
      projectService.removeMember(id!, memberId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["project-members", id] });
    },
  });

  if (isLoading) {
    return (
      <AppLayout>
        <View style={styles.header}>
          <TouchableOpacity
            onPress={() => router.back()}
            style={styles.backButton}
          >
            <Ionicons name="arrow-back" size={24} color={Colors.textPrimary} />
          </TouchableOpacity>
          <Text style={styles.headerTitle}>Proyecto</Text>
        </View>
        <View style={styles.loading}>
          <ActivityIndicator size="large" color={Colors.primary} />
          <Text style={styles.loadingText}>Cargando proyecto...</Text>
        </View>
      </AppLayout>
    );
  }

  if (isError || !project) {
    return (
      <AppLayout>
        <View style={styles.header}>
          <TouchableOpacity
            onPress={() => router.back()}
            style={styles.backButton}
          >
            <Ionicons name="arrow-back" size={24} color={Colors.textPrimary} />
          </TouchableOpacity>
          <Text style={styles.headerTitle}>Proyecto</Text>
        </View>
        <View style={styles.loading}>
          <Ionicons
            name="cloud-offline-outline"
            size={64}
            color={Colors.textMuted}
          />
          <Text style={styles.errorTitle}>No se pudo cargar el proyecto</Text>
          <Text style={styles.errorDetail}>
            {error?.message || "Verifica tu conexión e intenta de nuevo"}
          </Text>
          <Button title="Reintentar" onPress={() => refetch()} />
          <Button
            title="Volver"
            variant="ghost"
            onPress={() => router.back()}
          />
        </View>
      </AppLayout>
    );
  }

  function renderMember({ item }: { item: ProjectMember }) {
    return (
      <View style={styles.memberRow}>
        <View style={styles.memberAvatar}>
          <Text style={styles.memberInitial}>
            {item.userFullName?.charAt(0)?.toUpperCase() ?? "?"}
          </Text>
        </View>
        <View style={styles.memberInfo}>
          <Text style={styles.memberName}>{item.userFullName}</Text>
          <Text style={styles.memberEmail}>{item.userEmail}</Text>
        </View>
        <View
          style={[
            styles.roleBadge,
            {
              backgroundColor:
                item.role === "PROJECT_ADMIN"
                  ? Colors.primary + "20"
                  : Colors.textMuted + "20",
            },
          ]}
        >
          <Text
            style={[
              styles.roleText,
              {
                color:
                  item.role === "PROJECT_ADMIN"
                    ? Colors.primary
                    : Colors.textMuted,
              },
            ]}
          >
            {item.role === "PROJECT_ADMIN" ? "Admin" : "Miembro"}
          </Text>
        </View>
        {item.role !== "PROJECT_ADMIN" && (
          <TouchableOpacity
            onPress={() =>
              Alert.alert(
                "Eliminar miembro",
                `¿Eliminar a ${item.userFullName}?`,
                [
                  { text: "Cancelar", style: "cancel" },
                  {
                    text: "Eliminar",
                    style: "destructive",
                    onPress: () => removeMemberMutation.mutate(item.id),
                  },
                ],
              )
            }
          >
            <Ionicons
              name="close-circle-outline"
              size={20}
              color={Colors.danger}
            />
          </TouchableOpacity>
        )}
      </View>
    );
  }

  return (
    <AppLayout>
      {/* Header con back */}
      <View style={styles.header}>
        <TouchableOpacity
          onPress={() => router.back()}
          style={styles.backButton}
        >
          <Ionicons name="arrow-back" size={24} color={Colors.textPrimary} />
        </TouchableOpacity>
        <Text style={styles.headerTitle} numberOfLines={1}>
          {project.name}
        </Text>
        <TouchableOpacity style={styles.moreButton}>
          <Ionicons
            name="ellipsis-vertical"
            size={20}
            color={Colors.textSecondary}
          />
        </TouchableOpacity>
      </View>

      {/* Info del proyecto */}
      <View style={styles.card}>
        <Text style={styles.description}>
          {project.description || "Sin descripción"}
        </Text>
        <View style={styles.meta}>
          <View style={styles.metaItem}>
            <Ionicons
              name="calendar-outline"
              size={16}
              color={Colors.textMuted}
            />
            <Text style={styles.metaText}>
              Creado: {new Date(project.createdAt).toLocaleDateString()}
            </Text>
          </View>
          <View style={styles.metaItem}>
            <Ionicons
              name="shield-checkmark-outline"
              size={16}
              color={
                project.status === "ACTIVE" ? Colors.success : Colors.textMuted
              }
            />
            <Text style={styles.metaText}>
              Estado: {project.status === "ACTIVE" ? "Activo" : "Archivado"}
            </Text>
          </View>
        </View>
      </View>

      {/* Acciones principales */}
      <View style={styles.actions}>
        <Button
          title="Ver Tablero Kanban"
          onPress={() => router.push(`/(app)/project/${id}/kanban`)}
          fullWidth
        />
      </View>

      {/* Sección Miembros */}
      <View style={styles.membersSection}>
        <View style={styles.membersHeader}>
          <Text style={styles.sectionTitle}>Miembros ({members.length})</Text>
          <TouchableOpacity onPress={() => setShowAddMember(true)}>
            <Ionicons
              name="person-add-outline"
              size={22}
              color={Colors.primary}
            />
          </TouchableOpacity>
        </View>

        {membersLoading ? (
          <ActivityIndicator
            size="small"
            color={Colors.primary}
            style={{ marginTop: Spacing.md }}
          />
        ) : members.length === 0 ? (
          <Text style={styles.emptyMembers}>Sin miembros aún</Text>
        ) : (
          <FlatList
            data={members}
            keyExtractor={(m) => m.id}
            renderItem={renderMember}
            scrollEnabled={false}
            contentContainerStyle={{ gap: Spacing.sm }}
          />
        )}
      </View>

      {/* Modal agregar miembro */}
      <Dialog
        visible={showAddMember}
        title="Agregar Miembro"
        confirmLabel={addMemberMutation.isPending ? "Agregando..." : "Agregar"}
        onConfirm={() => {
          if (!memberUserId.trim()) {
            Alert.alert("Error", "El ID del usuario es requerido");
            return;
          }
          addMemberMutation.mutate(memberUserId.trim());
        }}
        onCancel={() => {
          setShowAddMember(false);
          setMemberUserId("");
        }}
        onClose={() => {
          setShowAddMember(false);
          setMemberUserId("");
        }}
      >
        <Input
          label="ID del usuario (UUID)"
          placeholder="ej: 550e8400-e29b-41d4-a716..."
          value={memberUserId}
          onChangeText={setMemberUserId}
          leftIcon="person-outline"
          autoCapitalize="none"
        />
      </Dialog>
    </AppLayout>
  );
}

const styles = StyleSheet.create({
  header: {
    flexDirection: "row",
    alignItems: "center",
    paddingVertical: Spacing.md,
    gap: Spacing.sm,
  },
  backButton: {
    padding: Spacing.xs,
  },
  headerTitle: {
    ...Typography.h3,
    color: Colors.textPrimary,
    flex: 1,
  },
  moreButton: {
    padding: Spacing.xs,
  },
  card: {
    backgroundColor: Colors.surface,
    borderRadius: BorderRadius.lg,
    padding: Spacing.md,
    ...Shadows.sm,
  },
  description: {
    ...Typography.body,
    color: Colors.textSecondary,
    marginBottom: Spacing.md,
  },
  meta: {
    gap: Spacing.sm,
  },
  metaItem: {
    flexDirection: "row",
    alignItems: "center",
    gap: Spacing.xs,
  },
  metaText: {
    ...Typography.caption,
    color: Colors.textMuted,
  },
  actions: {
    gap: Spacing.sm,
    marginTop: Spacing.lg,
  },
  loading: {
    flex: 1,
    justifyContent: "center",
    alignItems: "center",
    gap: Spacing.md,
  },
  loadingText: {
    ...Typography.body,
    color: Colors.textMuted,
    marginTop: Spacing.sm,
  },
  errorTitle: {
    ...Typography.h4,
    color: Colors.textPrimary,
    marginTop: Spacing.sm,
  },
  errorDetail: {
    ...Typography.body,
    color: Colors.textMuted,
  },
  membersSection: {
    marginTop: Spacing.xl,
  },
  membersHeader: {
    flexDirection: "row",
    justifyContent: "space-between",
    alignItems: "center",
    marginBottom: Spacing.md,
  },
  sectionTitle: {
    ...Typography.h4,
    color: Colors.textPrimary,
  },
  emptyMembers: {
    ...Typography.body,
    color: Colors.textMuted,
    textAlign: "center",
    paddingVertical: Spacing.lg,
  },
  memberRow: {
    flexDirection: "row",
    alignItems: "center",
    backgroundColor: Colors.surface,
    borderRadius: BorderRadius.md,
    padding: Spacing.sm,
    gap: Spacing.sm,
    ...Shadows.sm,
  },
  memberAvatar: {
    width: 36,
    height: 36,
    borderRadius: 18,
    backgroundColor: Colors.primary,
    alignItems: "center",
    justifyContent: "center",
  },
  memberInitial: {
    color: "#FFF",
    fontWeight: "700",
    fontSize: 16,
  },
  memberInfo: {
    flex: 1,
  },
  memberName: {
    ...Typography.body,
    fontWeight: "600",
    color: Colors.textPrimary,
  },
  memberEmail: {
    ...Typography.caption,
    color: Colors.textMuted,
  },
  roleBadge: {
    paddingHorizontal: Spacing.sm,
    paddingVertical: 2,
    borderRadius: BorderRadius.sm,
  },
  roleText: {
    ...Typography.caption,
    fontWeight: "600",
  },
});
