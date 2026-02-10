package com.davivienda.taskflow.domain.port.out;

import com.davivienda.taskflow.domain.model.Label;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LabelRepositoryPort {
    Label save(Label label);
    Optional<Label> findById(UUID id);
    List<Label> findByProjectId(UUID projectId);
    void delete(UUID id);
}
