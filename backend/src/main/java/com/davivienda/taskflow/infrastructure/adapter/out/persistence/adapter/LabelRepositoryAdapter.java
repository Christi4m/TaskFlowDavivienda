package com.davivienda.taskflow.infrastructure.adapter.out.persistence.adapter;

import com.davivienda.taskflow.domain.model.Label;
import com.davivienda.taskflow.domain.port.out.LabelRepositoryPort;
import com.davivienda.taskflow.infrastructure.adapter.out.persistence.mapper.LabelMapper;
import com.davivienda.taskflow.infrastructure.adapter.out.persistence.repository.JpaLabelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class LabelRepositoryAdapter implements LabelRepositoryPort {

    private final JpaLabelRepository jpaRepository;
    private final LabelMapper mapper;

    @Override
    public Label save(Label label) {
        var entity = mapper.toEntity(label);
        var saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Label> findById(UUID id) {
        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public List<Label> findByProjectId(UUID projectId) {
        return jpaRepository.findByProjectId(projectId).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(UUID id) {
        jpaRepository.deleteById(id);
    }
}
