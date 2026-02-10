package com.davivienda.taskflow.application.service;

import com.davivienda.taskflow.application.dto.request.AddMemberRequest;
import com.davivienda.taskflow.application.dto.request.CreateProjectRequest;
import com.davivienda.taskflow.application.dto.request.UpdateProjectRequest;
import com.davivienda.taskflow.application.dto.response.ProjectMemberResponse;
import com.davivienda.taskflow.application.dto.response.ProjectResponse;
import com.davivienda.taskflow.domain.enums.GlobalRole;
import com.davivienda.taskflow.domain.enums.ProjectRole;
import com.davivienda.taskflow.domain.enums.ProjectStatus;
import com.davivienda.taskflow.domain.exception.DuplicateResourceException;
import com.davivienda.taskflow.domain.exception.ForbiddenException;
import com.davivienda.taskflow.domain.exception.ResourceNotFoundException;
import com.davivienda.taskflow.domain.model.BoardColumn;
import com.davivienda.taskflow.domain.model.Project;
import com.davivienda.taskflow.domain.model.ProjectMember;
import com.davivienda.taskflow.domain.model.User;
import com.davivienda.taskflow.domain.port.out.BoardColumnRepositoryPort;
import com.davivienda.taskflow.domain.port.out.ProjectMemberRepositoryPort;
import com.davivienda.taskflow.domain.port.out.ProjectRepositoryPort;
import com.davivienda.taskflow.domain.port.out.UserRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProjectService Unit Tests")
class ProjectServiceTest {

    @Mock
    private ProjectRepositoryPort projectRepository;

    @Mock
    private ProjectMemberRepositoryPort memberRepository;

    @Mock
    private BoardColumnRepositoryPort columnRepository;

    @Mock
    private UserRepositoryPort userRepository;

    @InjectMocks
    private ProjectService projectService;

    private UUID userId;
    private UUID projectId;
    private User testUser;
    private Project testProject;
    private ProjectMember testMember;
    private CreateProjectRequest createRequest;
    private UpdateProjectRequest updateRequest;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        projectId = UUID.randomUUID();

        testUser = User.builder()
                .id(userId)
                .email("owner@taskflow.com")
                .firstName("Project")
                .lastName("Owner")
                .role(GlobalRole.MEMBER)
                .active(true)
                .createdAt(LocalDateTime.now())
                .build();

        testProject = Project.builder()
                .id(projectId)
                .name("Test Project")
                .description("Project for testing")
                .status(ProjectStatus.ACTIVE)
                .ownerId(userId)
                .createdAt(LocalDateTime.now())
                .build();

        testMember = ProjectMember.builder()
                .id(UUID.randomUUID())
                .projectId(projectId)
                .userId(userId)
                .role(ProjectRole.PROJECT_ADMIN)
                .joinedAt(LocalDateTime.now())
                .build();

        createRequest = CreateProjectRequest.builder()
                .name("New Project")
                .description("A new test project")
                .build();

        updateRequest = UpdateProjectRequest.builder()
                .name("Updated Project")
                .description("Updated description")
                .build();
    }

    @Nested
    @DisplayName("Create Project Tests")
    class CreateProjectTests {

        @Test
        @DisplayName("Should successfully create project with default columns")
        void shouldCreateProjectSuccessfully() {
            // Given
            when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
            when(projectRepository.save(any(Project.class))).thenReturn(testProject);
            when(memberRepository.save(any(ProjectMember.class))).thenReturn(testMember);
            when(columnRepository.save(any(BoardColumn.class))).thenAnswer(i -> i.getArgument(0));

            // When
            ProjectResponse response = projectService.createProject(createRequest, userId);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getName()).isEqualTo(testProject.getName());
            assertThat(response.getStatus()).isEqualTo(ProjectStatus.ACTIVE);

            // Verify project saved
            verify(projectRepository).save(argThat(project ->
                    project.getStatus() == ProjectStatus.ACTIVE &&
                    project.getOwnerId().equals(userId)
            ));

            // Verify creator added as PROJECT_ADMIN
            verify(memberRepository).save(argThat(member ->
                    member.getRole() == ProjectRole.PROJECT_ADMIN &&
                    member.getUserId().equals(userId)
            ));

            // Verify default columns created (To Do, In Progress, Review, Done)
            verify(columnRepository, times(4)).save(any(BoardColumn.class));
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when user not found")
        void shouldThrowExceptionWhenUserNotFound() {
            // Given
            when(userRepository.findById(userId)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> projectService.createProject(createRequest, userId))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessage("User not found");

            verify(userRepository).findById(userId);
            verify(projectRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should create 4 default Kanban columns")
        void shouldCreateFourDefaultColumns() {
            // Given
            when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
            when(projectRepository.save(any(Project.class))).thenReturn(testProject);
            when(memberRepository.save(any(ProjectMember.class))).thenReturn(testMember);
            when(columnRepository.save(any(BoardColumn.class))).thenAnswer(i -> i.getArgument(0));

            ArgumentCaptor<BoardColumn> columnCaptor = ArgumentCaptor.forClass(BoardColumn.class);

            // When
            projectService.createProject(createRequest, userId);

            // Then
            verify(columnRepository, times(4)).save(columnCaptor.capture());
            List<BoardColumn> columns = columnCaptor.getAllValues();

            assertThat(columns).hasSize(4);
            assertThat(columns).extracting(BoardColumn::getName)
                    .containsExactly("To Do", "In Progress", "In Review", "Done");
            assertThat(columns).allMatch(col -> col.getProjectId().equals(testProject.getId()));
        }

        @Test
        @DisplayName("Should set owner as creator of project")
        void shouldSetOwnerAsCreator() {
            // Given
            when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
            when(projectRepository.save(any(Project.class))).thenReturn(testProject);
            when(memberRepository.save(any(ProjectMember.class))).thenReturn(testMember);
            when(columnRepository.save(any(BoardColumn.class))).thenAnswer(i -> i.getArgument(0));

            // When
            projectService.createProject(createRequest, userId);

            // Then
            verify(projectRepository).save(argThat(project ->
                    project.getOwnerId().equals(userId)
            ));
        }
    }

    @Nested
    @DisplayName("Get Projects Tests")
    class GetProjectsTests {

        @Test
        @DisplayName("Should return all projects for ADMIN users")
        void shouldReturnAllProjectsForAdmin() {
            // Given
            List<Project> allProjects = Arrays.asList(testProject,
                    Project.builder()
                            .id(UUID.randomUUID())
                            .name("Another Project")
                            .description("Another project")
                            .status(ProjectStatus.ACTIVE)
                            .ownerId(UUID.randomUUID())
                            .createdAt(LocalDateTime.now())
                            .build()
            );

            when(projectRepository.findAll()).thenReturn(allProjects);

            // When
            List<ProjectResponse> response = projectService.getProjectsByUser(userId, GlobalRole.ADMIN);

            // Then
            assertThat(response).hasSize(2);
            verify(projectRepository).findAll();
            verify(projectRepository, never()).findByUserId(any());
        }

        @Test
        @DisplayName("Should return only user's projects for MEMBER users")
        void shouldReturnUserProjectsForMember() {
            // Given
            List<Project> userProjects = Arrays.asList(testProject);
            when(projectRepository.findByUserId(userId)).thenReturn(userProjects);

            // When
            List<ProjectResponse> response = projectService.getProjectsByUser(userId, GlobalRole.MEMBER);

            // Then
            assertThat(response).hasSize(1);
            assertThat(response.get(0).getName()).isEqualTo(testProject.getName());
            verify(projectRepository).findByUserId(userId);
            verify(projectRepository, never()).findAll();
        }

        @Test
        @DisplayName("Should return empty list when user has no projects")
        void shouldReturnEmptyListWhenNoProjects() {
            // Given
            when(projectRepository.findByUserId(userId)).thenReturn(Arrays.asList());

            // When
            List<ProjectResponse> response = projectService.getProjectsByUser(userId, GlobalRole.MEMBER);

            // Then
            assertThat(response).isEmpty();
            verify(projectRepository).findByUserId(userId);
        }
    }

    @Nested
    @DisplayName("Get Project By ID Tests")
    class GetProjectByIdTests {

        @Test
        @DisplayName("Should return project when user is member")
        void shouldReturnProjectWhenUserIsMember() {
            // Given
            when(projectRepository.findById(projectId)).thenReturn(Optional.of(testProject));
            when(memberRepository.existsByProjectIdAndUserId(projectId, userId)).thenReturn(true);

            // When
            ProjectResponse response = projectService.getProjectById(projectId, userId, GlobalRole.MEMBER);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getId()).isEqualTo(projectId);
            assertThat(response.getName()).isEqualTo(testProject.getName());

            verify(projectRepository).findById(projectId);
            verify(memberRepository).existsByProjectIdAndUserId(projectId, userId);
        }

        @Test
        @DisplayName("Should return project when user is ADMIN")
        void shouldReturnProjectWhenUserIsAdmin() {
            // Given
            when(projectRepository.findById(projectId)).thenReturn(Optional.of(testProject));

            // When
            ProjectResponse response = projectService.getProjectById(projectId, userId, GlobalRole.ADMIN);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getId()).isEqualTo(projectId);

            verify(projectRepository).findById(projectId);
            verify(memberRepository, never()).existsByProjectIdAndUserId(any(), any());
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when project not found")
        void shouldThrowExceptionWhenProjectNotFound() {
            // Given
            when(projectRepository.findById(projectId)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> projectService.getProjectById(projectId, userId, GlobalRole.MEMBER))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessage("Project not found");

            verify(projectRepository).findById(projectId);
            verify(memberRepository, never()).existsByProjectIdAndUserId(any(), any());
        }

        @Test
        @DisplayName("Should throw ForbiddenException when user is not member")
        void shouldThrowExceptionWhenUserNotMember() {
            // Given
            UUID unauthorizedUserId = UUID.randomUUID();
            when(projectRepository.findById(projectId)).thenReturn(Optional.of(testProject));
            when(memberRepository.existsByProjectIdAndUserId(projectId, unauthorizedUserId)).thenReturn(false);

            // When & Then
            assertThatThrownBy(() -> projectService.getProjectById(projectId, unauthorizedUserId, GlobalRole.MEMBER))
                    .isInstanceOf(ForbiddenException.class)
                    .hasMessage("Access denied to this project");

            verify(projectRepository).findById(projectId);
            verify(memberRepository).existsByProjectIdAndUserId(projectId, unauthorizedUserId);
        }
    }

    @Nested
    @DisplayName("Update Project Tests")
    class UpdateProjectTests {

        @Test
        @DisplayName("Should successfully update project as PROJECT_ADMIN")
        void shouldUpdateProjectAsAdmin() {
            // Given
            when(projectRepository.findById(projectId)).thenReturn(Optional.of(testProject));
            when(memberRepository.hasRole(projectId, userId, ProjectRole.PROJECT_ADMIN))
                    .thenReturn(true);
            
            Project updatedProject = Project.builder()
                    .id(projectId)
                    .name(updateRequest.getName())
                    .description(updateRequest.getDescription())
                    .status(ProjectStatus.ACTIVE)
                    .ownerId(userId)
                    .createdAt(testProject.getCreatedAt())
                    .updatedAt(LocalDateTime.now())
                    .build();
            
            when(projectRepository.save(any(Project.class))).thenReturn(updatedProject);

            // When
            ProjectResponse response = projectService.updateProject(projectId, updateRequest, userId, GlobalRole.MEMBER);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getName()).isEqualTo(updateRequest.getName());
            assertThat(response.getDescription()).isEqualTo(updateRequest.getDescription());

            verify(projectRepository).findById(projectId);
            verify(memberRepository).hasRole(projectId, userId, ProjectRole.PROJECT_ADMIN);
            verify(projectRepository).save(any(Project.class));
        }

        @Test
        @DisplayName("Should throw ForbiddenException when user is not PROJECT_ADMIN")
        void shouldThrowExceptionWhenNotProjectAdmin() {
            // Given
            when(projectRepository.findById(projectId)).thenReturn(Optional.of(testProject));
            when(memberRepository.hasRole(projectId, userId, ProjectRole.PROJECT_ADMIN))
                    .thenReturn(false);

            // When & Then
            assertThatThrownBy(() -> projectService.updateProject(projectId, updateRequest, userId, GlobalRole.MEMBER))
                    .isInstanceOf(ForbiddenException.class);

            verify(projectRepository).findById(projectId);
            verify(memberRepository).hasRole(projectId, userId, ProjectRole.PROJECT_ADMIN);
            verify(projectRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Archive Project Tests")
    class ArchiveProjectTests {

        @Test
        @DisplayName("Should successfully archive project")
        void shouldArchiveProjectSuccessfully() {
            // Given
            when(projectRepository.findById(projectId)).thenReturn(Optional.of(testProject));
            when(memberRepository.hasRole(projectId, userId, ProjectRole.PROJECT_ADMIN))
                    .thenReturn(true);
            
            Project archivedProject = Project.builder()
                    .id(projectId)
                    .name(testProject.getName())
                    .description(testProject.getDescription())
                    .status(ProjectStatus.ARCHIVED)
                    .ownerId(userId)
                    .createdAt(testProject.getCreatedAt())
                    .updatedAt(LocalDateTime.now())
                    .build();
            
            when(projectRepository.save(any(Project.class))).thenReturn(archivedProject);

            // When
            projectService.archiveProject(projectId, userId, GlobalRole.MEMBER);

            // Then
            verify(projectRepository).findById(projectId);
            verify(projectRepository).save(argThat(project -> 
                    project.getStatus() == ProjectStatus.ARCHIVED
            ));
        }

        @Test
        @DisplayName("Should throw ForbiddenException when non-admin tries to archive")
        void shouldThrowExceptionWhenNonAdminTriesToArchive() {
            // Given
            when(projectRepository.findById(projectId)).thenReturn(Optional.of(testProject));
            when(memberRepository.hasRole(projectId, userId, ProjectRole.PROJECT_ADMIN))
                    .thenReturn(false);

            // When & Then
            assertThatThrownBy(() -> projectService.archiveProject(projectId, userId, GlobalRole.MEMBER))
                    .isInstanceOf(ForbiddenException.class);

            verify(projectRepository).findById(projectId);
            verify(projectRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Add Member Tests")
    class AddMemberTests {

        @Test
        @DisplayName("Should successfully add member as PROJECT_ADMIN")
        void shouldAddMemberAsProjectAdmin() {
            // Given
            UUID newMemberId = UUID.randomUUID();
            AddMemberRequest request = AddMemberRequest.builder()
                    .userId(newMemberId)
                    .role(ProjectRole.PROJECT_MEMBER)
                    .build();

            User newUser = User.builder()
                    .id(newMemberId)
                    .email("newmember@taskflow.com")
                    .firstName("New")
                    .lastName("Member")
                    .role(GlobalRole.MEMBER)
                    .active(true)
                    .createdAt(LocalDateTime.now())
                    .build();

            when(projectRepository.findById(projectId)).thenReturn(Optional.of(testProject));
            when(memberRepository.hasRole(projectId, userId, ProjectRole.PROJECT_ADMIN))
                    .thenReturn(true);
            when(userRepository.findById(newMemberId)).thenReturn(Optional.of(newUser));
            when(memberRepository.existsByProjectIdAndUserId(projectId, newMemberId)).thenReturn(false);
            when(memberRepository.save(any(ProjectMember.class))).thenAnswer(i -> i.getArgument(0));

            // When
            ProjectMemberResponse response = projectService.addMember(projectId, request, userId, GlobalRole.MEMBER);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getUserId()).isEqualTo(newMemberId);
            assertThat(response.getRole()).isEqualTo(ProjectRole.PROJECT_MEMBER);

            verify(memberRepository).save(argThat(member ->
                    member.getProjectId().equals(projectId) &&
                    member.getUserId().equals(newMemberId) &&
                    member.getRole() == ProjectRole.PROJECT_MEMBER
            ));
        }

        @Test
        @DisplayName("Should throw ForbiddenException when non-admin tries to add member")
        void shouldThrowExceptionWhenNonAdminTriesToAddMember() {
            // Given
            UUID newMemberId = UUID.randomUUID();
            AddMemberRequest request = AddMemberRequest.builder()
                    .userId(newMemberId)
                    .role(ProjectRole.PROJECT_MEMBER)
                    .build();

            when(projectRepository.findById(projectId)).thenReturn(Optional.of(testProject));
            when(memberRepository.hasRole(projectId, userId, ProjectRole.PROJECT_ADMIN))
                    .thenReturn(false);

            // When & Then
            assertThatThrownBy(() -> projectService.addMember(projectId, request, userId, GlobalRole.MEMBER))
                    .isInstanceOf(ForbiddenException.class);

            verify(memberRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw DuplicateResourceException when user already member")
        void shouldThrowExceptionWhenUserAlreadyMember() {
            // Given
            UUID newMemberId = UUID.randomUUID();
            AddMemberRequest request = AddMemberRequest.builder()
                    .userId(newMemberId)
                    .role(ProjectRole.PROJECT_MEMBER)
                    .build();

            when(projectRepository.findById(projectId)).thenReturn(Optional.of(testProject));
            when(memberRepository.hasRole(projectId, userId, ProjectRole.PROJECT_ADMIN))
                    .thenReturn(true);
            when(userRepository.findById(newMemberId)).thenReturn(Optional.of(testUser));
            when(memberRepository.existsByProjectIdAndUserId(projectId, newMemberId)).thenReturn(true);

            // When & Then
            assertThatThrownBy(() -> projectService.addMember(projectId, request, userId, GlobalRole.MEMBER))
                    .isInstanceOf(DuplicateResourceException.class);

            verify(memberRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Remove Member Tests")
    class RemoveMemberTests {

        @Test
        @DisplayName("Should successfully remove member as PROJECT_ADMIN")
        void shouldRemoveMemberAsProjectAdmin() {
            // Given
            UUID memberToRemoveId = UUID.randomUUID();

            when(memberRepository.hasRole(projectId, userId, ProjectRole.PROJECT_ADMIN))
                    .thenReturn(true);

            // When
            projectService.removeMember(projectId, memberToRemoveId, userId, GlobalRole.MEMBER);

            // Then
            verify(memberRepository).delete(memberToRemoveId);
        }

        @Test
        @DisplayName("Should throw ForbiddenException when non-admin tries to remove member")
        void shouldThrowExceptionWhenNonAdminTriesToRemoveMember() {
            // Given
            UUID memberToRemoveId = UUID.randomUUID();

            when(memberRepository.hasRole(projectId, userId, ProjectRole.PROJECT_ADMIN))
                    .thenReturn(false);

            // When & Then
            assertThatThrownBy(() -> projectService.removeMember(projectId, memberToRemoveId, userId, GlobalRole.MEMBER))
                    .isInstanceOf(ForbiddenException.class);

            verify(memberRepository, never()).delete(any());
        }
    }
}
