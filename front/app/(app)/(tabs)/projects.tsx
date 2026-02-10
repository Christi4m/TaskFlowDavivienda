import React, { useState, useCallback } from "react";
import {
  View,
  Text,
  FlatList,
  TouchableOpacity,
  StyleSheet,
  RefreshControl,
  Alert,
} from "react-native";
import { router } from "expo-router";
import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { Ionicons } from "@expo/vector-icons";

import { AppLayout } from "../../../src/layouts";
import { SearchField, Button, Input, Dialog } from "../../../src/components";
import { projectService } from "../../../src/services";
import type { Project } from "../../../src/models";
import {
  Colors,
  Typography,
  Spacing,
  BorderRadius,
  Shadows,
} from "../../../src/theme";

export default function ProjectsScreen() {
  const [searchTerm, setSearchTerm] = useState("");
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [newName, setNewName] = useState("");
  const [newDescription, setNewDescription] = useState("");
  const [formErrors, setFormErrors] = useState<{
    name?: string;
    description?: string;
  }>({});

  const queryClient = useQueryClient();

  const {
    data: projects = [],
    isLoading,
    refetch,
    isRefetching,
  } = useQuery({
    queryKey: ["projects"],
    queryFn: projectService.getProjects,
    retry: 1,
  });

  const createMutation = useMutation({
    mutationFn: projectService.createProject,
    onSuccess: (created) => {
      queryClient.invalidateQueries({ queryKey: ["projects"] });
      closeCreateModal();
      router.push(`/(app)/project/${created.id}`);
    },
    onError: (err: Error) => {
      Alert.alert("Error", err.message || "No se pudo crear el proyecto");
    },
  });

  const openCreateModal = useCallback(() => {
    setNewName("");
    setNewDescription("");
    setFormErrors({});
    setShowCreateModal(true);
  }, []);

  const closeCreateModal = useCallback(() => {
    setShowCreateModal(false);
    setNewName("");
    setNewDescription("");
    setFormErrors({});
  }, []);

  const handleCreate = useCallback(() => {
    const errors: { name?: string; description?: string } = {};
    if (!newName.trim()) errors.name = "El nombre es requerido";
    if (newName.trim().length < 3) errors.name = "Mínimo 3 caracteres";
    if (Object.keys(errors).length > 0) {
      setFormErrors(errors);
      return;
    }
    createMutation.mutate({
      name: newName.trim(),
      description: newDescription.trim(),
    });
  }, [newName, newDescription, createMutation]);

  const filteredProjects = projects.filter((p) =>
    p.name.toLowerCase().includes(searchTerm.toLowerCase()),
  );

  const navigateToProject = useCallback((project: Project) => {
    router.push(`/(app)/project/${project.id}`);
  }, []);

  const renderProject = useCallback(
    ({ item }: { item: Project }) => (
      <TouchableOpacity
        style={styles.projectCard}
        onPress={() => navigateToProject(item)}
        activeOpacity={0.7}
      >
        <View style={styles.projectHeader}>
          <View style={styles.projectIcon}>
            <Ionicons name="folder" size={24} color={Colors.primary} />
          </View>
          <View style={styles.projectInfo}>
            <Text style={styles.projectName} numberOfLines={1}>
              {item.name}
            </Text>
            <Text style={styles.projectDescription} numberOfLines={2}>
              {item.description || "Sin descripción"}
            </Text>
          </View>
          <View
            style={[
              styles.statusBadge,
              {
                backgroundColor:
                  item.status === "ACTIVE"
                    ? Colors.successLight
                    : Colors.textMuted + "20",
              },
            ]}
          >
            <Text
              style={[
                styles.statusText,
                {
                  color:
                    item.status === "ACTIVE"
                      ? Colors.success
                      : Colors.textMuted,
                },
              ]}
            >
              {item.status === "ACTIVE" ? "Activo" : "Archivado"}
            </Text>
          </View>
        </View>
      </TouchableOpacity>
    ),
    [navigateToProject],
  );

  return (
    <AppLayout>
      <View style={styles.topBar}>
        <Text style={styles.screenTitle}>Mis Proyectos</Text>
        <Button
          title="Nuevo"
          onPress={openCreateModal}
          style={styles.newButton}
        />
      </View>

      <SearchField
        value={searchTerm}
        onChangeText={setSearchTerm}
        placeholder="Buscar proyecto..."
      />

      <FlatList
        data={filteredProjects}
        renderItem={renderProject}
        keyExtractor={(item) => String(item.id)}
        contentContainerStyle={styles.list}
        showsVerticalScrollIndicator={false}
        refreshControl={
          <RefreshControl
            refreshing={isRefetching}
            onRefresh={refetch}
            colors={[Colors.primary]}
          />
        }
        ListEmptyComponent={
          <View style={styles.empty}>
            <Ionicons
              name="folder-open-outline"
              size={64}
              color={Colors.textMuted}
            />
            <Text style={styles.emptyText}>
              {isLoading
                ? "Cargando proyectos..."
                : searchTerm
                  ? "No se encontraron proyectos"
                  : "No tienes proyectos aún"}
            </Text>
            {!isLoading && !searchTerm && (
              <Button
                title="Crear primer proyecto"
                variant="outline"
                onPress={openCreateModal}
              />
            )}
          </View>
        }
      />

      {/* Modal de creación de proyecto */}
      <Dialog
        visible={showCreateModal}
        title="Nuevo Proyecto"
        confirmLabel={createMutation.isPending ? "Creando..." : "Crear"}
        onConfirm={handleCreate}
        onCancel={closeCreateModal}
        onClose={closeCreateModal}
      >
        <View style={styles.formContainer}>
          <Input
            label="Nombre del proyecto"
            placeholder="Ej: App Mobile Davivienda"
            value={newName}
            onChangeText={(text) => {
              setNewName(text);
              if (formErrors.name)
                setFormErrors((e) => ({ ...e, name: undefined }));
            }}
            error={formErrors.name}
            leftIcon="folder-outline"
            autoFocus
          />
          <Input
            label="Descripción (opcional)"
            placeholder="Describe brevemente el proyecto..."
            value={newDescription}
            onChangeText={setNewDescription}
            multiline
            numberOfLines={3}
            error={formErrors.description}
            leftIcon="document-text-outline"
          />
        </View>
      </Dialog>
    </AppLayout>
  );
}

const styles = StyleSheet.create({
  topBar: {
    flexDirection: "row",
    justifyContent: "space-between",
    alignItems: "center",
    paddingVertical: Spacing.md,
  },
  screenTitle: {
    ...Typography.h2,
    color: Colors.textPrimary,
  },
  newButton: {
    paddingHorizontal: Spacing.md,
    paddingVertical: Spacing.sm,
    minHeight: 40,
  },
  list: {
    paddingTop: Spacing.md,
    paddingBottom: Spacing.xxl,
    gap: Spacing.sm,
  },
  projectCard: {
    backgroundColor: Colors.surface,
    borderRadius: BorderRadius.lg,
    padding: Spacing.md,
    ...Shadows.sm,
  },
  projectHeader: {
    flexDirection: "row",
    alignItems: "center",
    gap: Spacing.sm,
  },
  projectIcon: {
    width: 44,
    height: 44,
    borderRadius: BorderRadius.md,
    backgroundColor: Colors.primary + "15",
    alignItems: "center",
    justifyContent: "center",
  },
  projectInfo: {
    flex: 1,
  },
  projectName: {
    ...Typography.h4,
    color: Colors.textPrimary,
  },
  projectDescription: {
    ...Typography.caption,
    color: Colors.textSecondary,
    marginTop: 2,
  },
  statusBadge: {
    paddingHorizontal: Spacing.sm,
    paddingVertical: 4,
    borderRadius: BorderRadius.full,
  },
  statusText: {
    ...Typography.caption,
    fontWeight: "600",
  },
  empty: {
    alignItems: "center",
    justifyContent: "center",
    paddingVertical: Spacing.xxl * 2,
    gap: Spacing.md,
  },
  emptyText: {
    ...Typography.body,
    color: Colors.textMuted,
    textAlign: "center",
  },
  formContainer: {
    marginTop: Spacing.sm,
    marginBottom: Spacing.sm,
  },
});
