import React, { useCallback, useRef, useState } from "react";
import {
  View,
  Text,
  FlatList,
  ScrollView,
  StyleSheet,
  TouchableOpacity,
  RefreshControl,
  ActivityIndicator,
  Alert,
  Dimensions,
} from "react-native";
import { useLocalSearchParams, router } from "expo-router";
import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { Ionicons } from "@expo/vector-icons";
import { Gesture, GestureDetector } from "react-native-gesture-handler";
import Animated, {
  useSharedValue,
  useAnimatedStyle,
  withSpring,
  withTiming,
  runOnJS,
} from "react-native-reanimated";

import { AppLayout } from "../../../../src/layouts";
import { Dialog, Input, Button } from "../../../../src/components";
import { taskService, projectService } from "../../../../src/services";
import type {
  Task,
  BoardColumn,
  TaskPriority,
  ProjectMember,
} from "../../../../src/models";
import {
  Colors,
  Typography,
  Spacing,
  BorderRadius,
  Shadows,
} from "../../../../src/theme";

const PRIORITIES: { value: TaskPriority; label: string; color: string }[] = [
  { value: "LOW", label: "Baja", color: Colors.priority.low },
  { value: "MEDIUM", label: "Media", color: Colors.priority.medium },
  { value: "HIGH", label: "Alta", color: Colors.priority.high },
  { value: "URGENT", label: "Urgente", color: Colors.priority.urgent },
  { value: "CRITICAL", label: "Crítica", color: Colors.priority.critical },
];

const COLUMN_WIDTH = 280;
const COLUMN_GAP = 8;

// ─── Tarjeta arrastreable ─────────────────────────────────
function DraggableTaskCard({
  task,
  assigneeName,
  onDragStart,
  onDragEnd,
  onPress,
}: {
  task: Task;
  assigneeName: string | null;
  onDragStart: (task: Task, absoluteY: number) => void;
  onDragEnd: (task: Task, absoluteX: number) => void;
  onPress: (task: Task) => void;
}) {
  const priorityColor =
    Colors.priority[
      task.priority.toLowerCase() as keyof typeof Colors.priority
    ] ?? Colors.textMuted;

  const isActive = useSharedValue(false);
  const scale = useSharedValue(1);
  const opacity = useSharedValue(1);
  const lastAbsX = useSharedValue(0);
  const hasMoved = useSharedValue(false);

  const longPressGesture = Gesture.LongPress()
    .minDuration(300)
    .onStart((_e) => {
      isActive.value = true;
      hasMoved.value = false;
      scale.value = withSpring(1.05);
      opacity.value = withTiming(0.6);
      runOnJS(onDragStart)(task, 0);
    });

  const panGesture = Gesture.Pan()
    .activateAfterLongPress(300)
    .onUpdate((e) => {
      lastAbsX.value = e.absoluteX;
      if (Math.abs(e.translationX) > 10 || Math.abs(e.translationY) > 10) {
        hasMoved.value = true;
      }
    })
    .onEnd((_e) => {
      scale.value = withSpring(1);
      opacity.value = withTiming(1);
      isActive.value = false;
      runOnJS(onDragEnd)(task, lastAbsX.value);
    })
    .onFinalize(() => {
      scale.value = withSpring(1);
      opacity.value = withTiming(1);
      isActive.value = false;
    });

  const tapGesture = Gesture.Tap().onEnd(() => {
    runOnJS(onPress)(task);
  });

  const composed = Gesture.Race(
    Gesture.Simultaneous(longPressGesture, panGesture),
    tapGesture,
  );

  const animatedStyle = useAnimatedStyle(() => ({
    transform: [{ scale: scale.value }],
    opacity: opacity.value,
  }));

  return (
    <GestureDetector gesture={composed}>
      <Animated.View style={[styles.taskCard, animatedStyle]}>
        <View style={styles.taskHeader}>
          <View
            style={[styles.priorityDot, { backgroundColor: priorityColor }]}
          />
          <Text style={styles.taskTitle} numberOfLines={2}>
            {task.title}
          </Text>
          <Ionicons
            name="reorder-three-outline"
            size={16}
            color={Colors.textMuted}
          />
        </View>
        {task.description ? (
          <Text style={styles.taskDescription} numberOfLines={2}>
            {task.description}
          </Text>
        ) : null}
        <View style={styles.taskFooter}>
          {task.dueDate && (
            <Text style={styles.dueDate}>
              {new Date(task.dueDate).toLocaleDateString("es", {
                day: "numeric",
                month: "short",
              })}
            </Text>
          )}
          {assigneeName ? (
            <View style={styles.assigneeBadge}>
              <View style={styles.assigneeAvatar}>
                <Text style={styles.assigneeInitial}>
                  {assigneeName.charAt(0).toUpperCase()}
                </Text>
              </View>
              <Text style={styles.assigneeText} numberOfLines={1}>
                {assigneeName}
              </Text>
            </View>
          ) : (
            <View style={styles.unassignedBadge}>
              <Ionicons
                name="person-outline"
                size={12}
                color={Colors.textMuted}
              />
              <Text style={styles.unassignedText}>Sin asignar</Text>
            </View>
          )}
        </View>
      </Animated.View>
    </GestureDetector>
  );
}

// ─── Columna Kanban ───────────────────────────────────────
function KanbanColumnView({
  column,
  tasks,
  members,
  isDropTarget,
  onDragStart,
  onDragEnd,
  onTaskPress,
}: {
  column: BoardColumn;
  tasks: Task[];
  members: ProjectMember[];
  isDropTarget: boolean;
  onDragStart: (task: Task, absoluteY: number) => void;
  onDragEnd: (task: Task, absoluteX: number) => void;
  onTaskPress: (task: Task) => void;
}) {
  const columnColor = column.color || Colors.primary;

  function getAssigneeName(assigneeId: string | null): string | null {
    if (!assigneeId) return null;
    const member = members.find((m) => m.userId === assigneeId);
    return member?.userFullName ?? null;
  }

  return (
    <View
      style={[
        styles.column,
        isDropTarget && {
          borderWidth: 2,
          borderColor: columnColor,
          borderStyle: "dashed",
          backgroundColor: columnColor + "08",
        },
      ]}
    >
      <View style={styles.columnHeader}>
        <View style={[styles.columnDot, { backgroundColor: columnColor }]} />
        <Text style={styles.columnTitle}>{column.name}</Text>
        <View style={styles.countBadge}>
          <Text style={styles.countText}>{tasks.length}</Text>
        </View>
      </View>
      <FlatList
        data={tasks}
        keyExtractor={(item) => item.id}
        renderItem={({ item }) => (
          <DraggableTaskCard
            task={item}
            assigneeName={getAssigneeName(item.assigneeId)}
            onDragStart={onDragStart}
            onDragEnd={onDragEnd}
            onPress={onTaskPress}
          />
        )}
        contentContainerStyle={styles.columnList}
        showsVerticalScrollIndicator={false}
        ListEmptyComponent={
          <View style={styles.emptyColumn}>
            <Text style={styles.emptyText}>Sin tareas</Text>
          </View>
        }
      />
    </View>
  );
}

// ─── Pantalla principal Kanban ────────────────────────────
export default function KanbanScreen() {
  const { id } = useLocalSearchParams<{ id: string }>();
  const queryClient = useQueryClient();
  const scrollRef = useRef<ScrollView>(null);
  const scrollOffsetX = useRef(0);

  // ── Estado del modal ─────────────────────
  const [showCreate, setShowCreate] = useState(false);
  const [taskTitle, setTaskTitle] = useState("");
  const [taskDesc, setTaskDesc] = useState("");
  const [taskPriority, setTaskPriority] = useState<TaskPriority>("MEDIUM");
  const [taskColumnId, setTaskColumnId] = useState<string | null>(null);
  const [formErrors, setFormErrors] = useState<{ title?: string }>({});

  // ── Estado drag & drop ───────────────────
  const [draggingTask, setDraggingTask] = useState<Task | null>(null);
  const [dropTargetColumnId, setDropTargetColumnId] = useState<string | null>(
    null,
  );

  // ── Estado modal edición ─────────────────
  const [editTask, setEditTask] = useState<Task | null>(null);
  const [editAssigneeId, setEditAssigneeId] = useState<string | null>(null);
  const [editColumnId, setEditColumnId] = useState<string>("");

  // ── Queries ──────────────────────────────
  const { data: columns = [], isLoading: columnsLoading } = useQuery({
    queryKey: ["columns", id],
    queryFn: () => taskService.getColumns(id!),
    enabled: !!id,
  });

  const {
    data: tasks = [],
    refetch,
    isRefetching,
  } = useQuery({
    queryKey: ["tasks", id],
    queryFn: () => taskService.getTasks(id!),
    enabled: !!id,
  });

  const sortedColumns = [...columns].sort((a, b) => a.position - b.position);

  // ── Query miembros del proyecto ──────────
  const { data: members = [] } = useQuery({
    queryKey: ["project-members", id],
    queryFn: () => projectService.getMembers(id!),
    enabled: !!id,
  });

  // ── Mutation crear tarea ─────────────────
  const createTaskMutation = useMutation({
    mutationFn: (body: Parameters<typeof taskService.createTask>[1]) =>
      taskService.createTask(id!, body),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["tasks", id] });
      closeCreateModal();
    },
    onError: (err: any) => {
      Alert.alert(
        "Error",
        err?.response?.data?.message || "No se pudo crear la tarea",
      );
    },
  });

  // ── Mutation mover tarea ─────────────────
  const moveTaskMutation = useMutation({
    mutationFn: ({
      taskId,
      targetColumnId,
      newPosition,
    }: {
      taskId: string;
      targetColumnId: string;
      newPosition: number;
    }) => taskService.moveTask(id!, taskId, { targetColumnId, newPosition }),
    onMutate: async ({ taskId, targetColumnId, newPosition }) => {
      // Optimistic update
      await queryClient.cancelQueries({ queryKey: ["tasks", id] });
      const previous = queryClient.getQueryData<Task[]>(["tasks", id]);
      queryClient.setQueryData<Task[]>(["tasks", id], (old = []) =>
        old.map((t) =>
          t.id === taskId
            ? { ...t, columnId: targetColumnId, position: newPosition }
            : t,
        ),
      );
      return { previous };
    },
    onError: (_err, _vars, context) => {
      if (context?.previous) {
        queryClient.setQueryData(["tasks", id], context.previous);
      }
      Alert.alert("Error", "No se pudo mover la tarea");
    },
    onSettled: () => {
      queryClient.invalidateQueries({ queryKey: ["tasks", id] });
    },
  });

  // ── Mutation editar tarea ────────────────
  const updateTaskMutation = useMutation({
    mutationFn: ({
      taskId,
      body,
    }: {
      taskId: string;
      body: Parameters<typeof taskService.updateTask>[2];
    }) => taskService.updateTask(id!, taskId, body),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["tasks", id] });
    },
    onError: (err: any) => {
      Alert.alert(
        "Error",
        err?.response?.data?.message || "No se pudo actualizar la tarea",
      );
    },
  });

  // ── Drag handlers ────────────────────────
  function handleDragStart(task: Task) {
    setDraggingTask(task);
  }

  function handleDragEnd(task: Task, absoluteX: number) {
    // Calcular en qué columna se soltó
    const adjustedX = absoluteX + scrollOffsetX.current - Spacing.md;
    const colIndex = Math.floor(adjustedX / (COLUMN_WIDTH + COLUMN_GAP));
    const clampedIndex = Math.max(
      0,
      Math.min(colIndex, sortedColumns.length - 1),
    );
    const targetColumn = sortedColumns[clampedIndex];

    setDraggingTask(null);
    setDropTargetColumnId(null);

    if (targetColumn && targetColumn.id !== task.columnId) {
      const tasksInTarget = tasks.filter((t) => t.columnId === targetColumn.id);
      moveTaskMutation.mutate({
        taskId: task.id,
        targetColumnId: targetColumn.id,
        newPosition: tasksInTarget.length, // agregar al final
      });
    }
  }

  // ── Modal handlers ───────────────────────
  function openCreateModal(preselectedColumnId?: string) {
    setTaskTitle("");
    setTaskDesc("");
    setTaskPriority("MEDIUM");
    setTaskColumnId(preselectedColumnId ?? sortedColumns[0]?.id ?? null);
    setFormErrors({});
    setShowCreate(true);
  }

  function closeCreateModal() {
    setShowCreate(false);
    setTaskTitle("");
    setTaskDesc("");
    setFormErrors({});
  }

  // ── Edit modal handlers ──────────────────
  function openEditModal(task: Task) {
    setEditTask(task);
    setEditAssigneeId(task.assigneeId);
    setEditColumnId(task.columnId);
  }

  function closeEditModal() {
    setEditTask(null);
    setEditAssigneeId(null);
    setEditColumnId("");
  }

  function handleSaveEdit() {
    if (!editTask) return;

    // 1. Actualizar assignee (y campos obligatorios title/priority)
    updateTaskMutation.mutate({
      taskId: editTask.id,
      body: {
        title: editTask.title,
        description: editTask.description || undefined,
        priority: editTask.priority,
        assigneeId: editAssigneeId,
      },
    });

    // 2. Si cambió de columna, mover
    if (editColumnId && editColumnId !== editTask.columnId) {
      const tasksInTarget = tasks.filter((t) => t.columnId === editColumnId);
      moveTaskMutation.mutate({
        taskId: editTask.id,
        targetColumnId: editColumnId,
        newPosition: tasksInTarget.length,
      });
    }

    closeEditModal();
  }

  function handleCreateTask() {
    const errors: { title?: string } = {};
    if (!taskTitle.trim()) errors.title = "El título es requerido";
    else if (taskTitle.trim().length < 3) errors.title = "Mínimo 3 caracteres";
    if (Object.keys(errors).length > 0) {
      setFormErrors(errors);
      return;
    }
    createTaskMutation.mutate({
      title: taskTitle.trim(),
      description: taskDesc.trim() || undefined,
      priority: taskPriority,
      columnId: taskColumnId ?? undefined,
    });
  }

  if (columnsLoading) {
    return (
      <AppLayout noPadding>
        <View style={styles.header}>
          <TouchableOpacity
            onPress={() => router.back()}
            style={styles.backButton}
          >
            <Ionicons name="arrow-back" size={24} color={Colors.textPrimary} />
          </TouchableOpacity>
          <Text style={styles.headerTitle}>Tablero Kanban</Text>
        </View>
        <View style={styles.loading}>
          <ActivityIndicator size="large" color={Colors.primary} />
        </View>
      </AppLayout>
    );
  }

  return (
    <AppLayout noPadding>
      {/* Header */}
      <View style={styles.header}>
        <TouchableOpacity
          onPress={() => router.back()}
          style={styles.backButton}
        >
          <Ionicons name="arrow-back" size={24} color={Colors.textPrimary} />
        </TouchableOpacity>
        <Text style={styles.headerTitle}>Tablero Kanban</Text>
        <TouchableOpacity
          style={styles.addButton}
          onPress={() => openCreateModal()}
        >
          <Ionicons name="add" size={24} color={Colors.primary} />
        </TouchableOpacity>
      </View>

      {/* Hint de drag & drop */}
      {draggingTask && (
        <View style={styles.dragHint}>
          <Ionicons name="swap-horizontal" size={14} color={Colors.primary} />
          <Text style={styles.dragHintText}>
            Suelta en otra columna para mover
          </Text>
        </View>
      )}

      {sortedColumns.length === 0 ? (
        <View style={styles.loading}>
          <Ionicons name="grid-outline" size={48} color={Colors.textMuted} />
          <Text style={styles.emptyText}>
            No hay columnas en el tablero aún
          </Text>
        </View>
      ) : (
        <ScrollView
          ref={scrollRef}
          horizontal
          showsHorizontalScrollIndicator={false}
          contentContainerStyle={styles.kanbanContainer}
          scrollEnabled={!draggingTask}
          onScroll={(e) => {
            scrollOffsetX.current = e.nativeEvent.contentOffset.x;
          }}
          scrollEventThrottle={16}
          refreshControl={
            <RefreshControl
              refreshing={isRefetching}
              onRefresh={refetch}
              colors={[Colors.primary]}
            />
          }
        >
          {sortedColumns.map((column) => (
            <KanbanColumnView
              key={column.id}
              column={column}
              tasks={tasks.filter((t) => t.columnId === column.id)}
              members={members}
              isDropTarget={
                draggingTask !== null &&
                draggingTask.columnId !== column.id &&
                dropTargetColumnId === column.id
              }
              onDragStart={handleDragStart}
              onDragEnd={handleDragEnd}
              onTaskPress={openEditModal}
            />
          ))}
        </ScrollView>
      )}

      {/* ── Modal crear tarea ─────────────────── */}
      <Dialog
        visible={showCreate}
        title="Nueva Tarea"
        confirmLabel={createTaskMutation.isPending ? "Creando..." : "Crear"}
        onConfirm={handleCreateTask}
        onCancel={closeCreateModal}
        onClose={closeCreateModal}
      >
        <View style={styles.formContainer}>
          <Input
            label="Título"
            placeholder="Ej: Implementar pantalla de login"
            value={taskTitle}
            onChangeText={(t) => {
              setTaskTitle(t);
              if (formErrors.title) setFormErrors({});
            }}
            error={formErrors.title}
            leftIcon="create-outline"
            autoFocus
          />

          <Input
            label="Descripción (opcional)"
            placeholder="Detalles de la tarea..."
            value={taskDesc}
            onChangeText={setTaskDesc}
            multiline
            numberOfLines={3}
            leftIcon="document-text-outline"
          />

          {/* Selector de prioridad */}
          <Text style={styles.fieldLabel}>Prioridad</Text>
          <ScrollView
            horizontal
            showsHorizontalScrollIndicator={false}
            contentContainerStyle={styles.priorityRow}
          >
            {PRIORITIES.map((p) => (
              <TouchableOpacity
                key={p.value}
                style={[
                  styles.priorityChip,
                  taskPriority === p.value && {
                    backgroundColor: p.color + "20",
                    borderColor: p.color,
                  },
                ]}
                onPress={() => setTaskPriority(p.value)}
              >
                <View
                  style={[styles.priorityChipDot, { backgroundColor: p.color }]}
                />
                <Text
                  style={[
                    styles.priorityChipText,
                    taskPriority === p.value && { color: p.color },
                  ]}
                >
                  {p.label}
                </Text>
              </TouchableOpacity>
            ))}
          </ScrollView>

          {/* Selector de columna */}
          {sortedColumns.length > 0 && (
            <>
              <Text style={styles.fieldLabel}>Columna</Text>
              <ScrollView
                horizontal
                showsHorizontalScrollIndicator={false}
                contentContainerStyle={styles.priorityRow}
              >
                {sortedColumns.map((col) => (
                  <TouchableOpacity
                    key={col.id}
                    style={[
                      styles.columnChip,
                      taskColumnId === col.id && {
                        backgroundColor: (col.color || Colors.primary) + "20",
                        borderColor: col.color || Colors.primary,
                      },
                    ]}
                    onPress={() => setTaskColumnId(col.id)}
                  >
                    <View
                      style={[
                        styles.priorityChipDot,
                        { backgroundColor: col.color || Colors.primary },
                      ]}
                    />
                    <Text
                      style={[
                        styles.priorityChipText,
                        taskColumnId === col.id && {
                          color: col.color || Colors.primary,
                        },
                      ]}
                    >
                      {col.name}
                    </Text>
                  </TouchableOpacity>
                ))}
              </ScrollView>
            </>
          )}
        </View>
      </Dialog>

      {/* ── Modal editar tarea ─────────────────── */}
      <Dialog
        visible={editTask !== null}
        title="Editar Tarea"
        confirmLabel={
          updateTaskMutation.isPending ? "Guardando..." : "Guardar"
        }
        onConfirm={handleSaveEdit}
        onCancel={closeEditModal}
        onClose={closeEditModal}
      >
        {editTask && (
          <View style={styles.formContainer}>
            {/* Info de la tarea */}
            <View style={styles.editTaskInfo}>
              <View
                style={[
                  styles.priorityDot,
                  {
                    backgroundColor:
                      Colors.priority[
                        editTask.priority.toLowerCase() as keyof typeof Colors.priority
                      ] ?? Colors.textMuted,
                  },
                ]}
              />
              <Text style={styles.editTaskTitle} numberOfLines={2}>
                {editTask.title}
              </Text>
            </View>

            {/* Selector de asignado */}
            <Text style={styles.fieldLabel}>Asignado</Text>
            <ScrollView
              horizontal
              showsHorizontalScrollIndicator={false}
              contentContainerStyle={styles.priorityRow}
            >
              <TouchableOpacity
                style={[
                  styles.assigneeChip,
                  editAssigneeId === null && {
                    backgroundColor: Colors.textMuted + "20",
                    borderColor: Colors.textMuted,
                  },
                ]}
                onPress={() => setEditAssigneeId(null)}
              >
                <Ionicons
                  name="person-outline"
                  size={14}
                  color={
                    editAssigneeId === null
                      ? Colors.textPrimary
                      : Colors.textMuted
                  }
                />
                <Text
                  style={[
                    styles.priorityChipText,
                    editAssigneeId === null && { color: Colors.textPrimary },
                  ]}
                >
                  Sin asignar
                </Text>
              </TouchableOpacity>
              {members.map((m) => (
                <TouchableOpacity
                  key={m.userId}
                  style={[
                    styles.assigneeChip,
                    editAssigneeId === m.userId && {
                      backgroundColor: Colors.primary + "20",
                      borderColor: Colors.primary,
                    },
                  ]}
                  onPress={() => setEditAssigneeId(m.userId)}
                >
                  <View style={styles.chipAvatar}>
                    <Text style={styles.chipAvatarText}>
                      {m.userFullName?.charAt(0)?.toUpperCase() ?? "?"}
                    </Text>
                  </View>
                  <Text
                    style={[
                      styles.priorityChipText,
                      editAssigneeId === m.userId && {
                        color: Colors.primary,
                      },
                    ]}
                    numberOfLines={1}
                  >
                    {m.userFullName}
                  </Text>
                </TouchableOpacity>
              ))}
            </ScrollView>

            {/* Selector de columna (estado) */}
            <Text style={styles.fieldLabel}>Estado (Columna)</Text>
            <ScrollView
              horizontal
              showsHorizontalScrollIndicator={false}
              contentContainerStyle={styles.priorityRow}
            >
              {sortedColumns.map((col) => (
                <TouchableOpacity
                  key={col.id}
                  style={[
                    styles.columnChip,
                    editColumnId === col.id && {
                      backgroundColor: (col.color || Colors.primary) + "20",
                      borderColor: col.color || Colors.primary,
                    },
                  ]}
                  onPress={() => setEditColumnId(col.id)}
                >
                  <View
                    style={[
                      styles.priorityChipDot,
                      { backgroundColor: col.color || Colors.primary },
                    ]}
                  />
                  <Text
                    style={[
                      styles.priorityChipText,
                      editColumnId === col.id && {
                        color: col.color || Colors.primary,
                      },
                    ]}
                  >
                    {col.name}
                  </Text>
                </TouchableOpacity>
              ))}
            </ScrollView>
          </View>
        )}
      </Dialog>
    </AppLayout>
  );
}

const styles = StyleSheet.create({
  header: {
    flexDirection: "row",
    alignItems: "center",
    paddingVertical: Spacing.md,
    paddingHorizontal: Spacing.md,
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
  addButton: {
    padding: Spacing.xs,
  },
  loading: {
    flex: 1,
    justifyContent: "center",
    alignItems: "center",
    gap: Spacing.md,
  },
  kanbanContainer: {
    paddingHorizontal: Spacing.md,
    paddingBottom: Spacing.xxl,
    gap: COLUMN_GAP,
  },
  column: {
    width: COLUMN_WIDTH,
    backgroundColor: Colors.background,
    borderRadius: BorderRadius.lg,
    padding: Spacing.sm,
    maxHeight: "100%",
  },
  dragHint: {
    flexDirection: "row",
    alignItems: "center",
    justifyContent: "center",
    gap: 6,
    paddingVertical: 6,
    backgroundColor: Colors.primary + "10",
  },
  dragHintText: {
    ...Typography.caption,
    color: Colors.primary,
    fontWeight: "600",
  },
  columnHeader: {
    flexDirection: "row",
    alignItems: "center",
    paddingVertical: Spacing.sm,
    paddingHorizontal: Spacing.xs,
    gap: Spacing.sm,
  },
  columnDot: {
    width: 10,
    height: 10,
    borderRadius: 5,
  },
  columnTitle: {
    ...Typography.label,
    color: Colors.textPrimary,
    flex: 1,
  },
  countBadge: {
    backgroundColor: Colors.border,
    borderRadius: BorderRadius.full,
    paddingHorizontal: 8,
    paddingVertical: 2,
  },
  countText: {
    ...Typography.caption,
    color: Colors.textSecondary,
    fontWeight: "600",
  },
  columnList: {
    gap: Spacing.sm,
  },
  taskCard: {
    backgroundColor: Colors.white,
    borderRadius: BorderRadius.md,
    padding: Spacing.sm,
    ...Shadows.sm,
  },
  taskHeader: {
    flexDirection: "row",
    alignItems: "flex-start",
    gap: Spacing.sm,
  },
  priorityDot: {
    width: 8,
    height: 8,
    borderRadius: 4,
    marginTop: 6,
  },
  taskTitle: {
    ...Typography.bodySmall,
    color: Colors.textPrimary,
    fontWeight: "500",
    flex: 1,
  },
  taskDescription: {
    ...Typography.caption,
    color: Colors.textMuted,
    marginTop: 4,
    marginLeft: 16,
  },
  taskFooter: {
    flexDirection: "row",
    justifyContent: "space-between",
    alignItems: "center",
    marginTop: Spacing.sm,
  },
  dueDate: {
    ...Typography.caption,
    color: Colors.textMuted,
  },
  emptyColumn: {
    padding: Spacing.lg,
    alignItems: "center",
  },
  emptyText: {
    ...Typography.caption,
    color: Colors.textMuted,
  },
  formContainer: {
    gap: Spacing.sm,
  },
  fieldLabel: {
    ...Typography.label,
    color: Colors.textPrimary,
    marginTop: Spacing.xs,
    marginBottom: 4,
  },
  priorityRow: {
    flexDirection: "row",
    gap: Spacing.xs,
    paddingBottom: 2,
  },
  priorityChip: {
    flexDirection: "row",
    alignItems: "center",
    gap: 6,
    paddingHorizontal: Spacing.sm,
    paddingVertical: 6,
    borderRadius: BorderRadius.full,
    borderWidth: 1.5,
    borderColor: Colors.border,
    backgroundColor: Colors.background,
  },
  priorityChipDot: {
    width: 8,
    height: 8,
    borderRadius: 4,
  },
  priorityChipText: {
    ...Typography.caption,
    fontWeight: "600",
    color: Colors.textSecondary,
  },
  columnChip: {
    flexDirection: "row",
    alignItems: "center",
    gap: 6,
    paddingHorizontal: Spacing.sm,
    paddingVertical: 6,
    borderRadius: BorderRadius.full,
    borderWidth: 1.5,
    borderColor: Colors.border,
    backgroundColor: Colors.background,
  },
  assigneeBadge: {
    flexDirection: "row",
    alignItems: "center",
    gap: 4,
  },
  assigneeAvatar: {
    width: 18,
    height: 18,
    borderRadius: 9,
    backgroundColor: Colors.primary,
    alignItems: "center",
    justifyContent: "center",
  },
  assigneeInitial: {
    color: "#FFF",
    fontSize: 10,
    fontWeight: "700",
  },
  assigneeText: {
    ...Typography.caption,
    color: Colors.textSecondary,
    maxWidth: 100,
  },
  unassignedBadge: {
    flexDirection: "row",
    alignItems: "center",
    gap: 3,
  },
  unassignedText: {
    ...Typography.caption,
    color: Colors.textMuted,
    fontSize: 11,
  },
  editTaskInfo: {
    flexDirection: "row",
    alignItems: "center",
    gap: Spacing.sm,
    paddingBottom: Spacing.sm,
    borderBottomWidth: 1,
    borderBottomColor: Colors.border,
    marginBottom: Spacing.xs,
  },
  editTaskTitle: {
    ...Typography.body,
    fontWeight: "600",
    color: Colors.textPrimary,
    flex: 1,
  },
  assigneeChip: {
    flexDirection: "row",
    alignItems: "center",
    gap: 6,
    paddingHorizontal: Spacing.sm,
    paddingVertical: 6,
    borderRadius: BorderRadius.full,
    borderWidth: 1.5,
    borderColor: Colors.border,
    backgroundColor: Colors.background,
    maxWidth: 160,
  },
  chipAvatar: {
    width: 20,
    height: 20,
    borderRadius: 10,
    backgroundColor: Colors.primary,
    alignItems: "center",
    justifyContent: "center",
  },
  chipAvatarText: {
    color: "#FFF",
    fontSize: 10,
    fontWeight: "700",
  },
});
