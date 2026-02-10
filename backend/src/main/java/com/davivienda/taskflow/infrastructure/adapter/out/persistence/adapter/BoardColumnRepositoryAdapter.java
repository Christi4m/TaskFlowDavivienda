package com.davivienda.taskflow.infrastructure.adapter.out.persistence.adapter;

import com.davivienda.taskflow.domain.model.BoardColumn;
import com.davivienda.taskflow.domain.port.out.BoardColumnRepositoryPort;
import com.davivienda.taskflow.infrastructure.adapter.out.persistence.mapper.BoardColumnMapper;
import com.davivienda.taskflow.infrastructure.adapter.out.persistence.repository.JpaBoardColumnRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class BoardColumnRepositoryAdapter implements BoardColumnRepositoryPort {

    private final JpaBoardColumnRepository jpaRepository;
    private final BoardColumnMapper mapper;

    @Override
    public BoardColumn save(BoardColumn column) {
        var entity = mapper.toEntity(column);
        var saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<BoardColumn> findById(UUID id) {
        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public List<BoardColumn> findByProjectIdOrderByPosition(UUID projectId) {
        return jpaRepository.findByProjectIdOrderByPosition(projectId).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(UUID id) {
        jpaRepository.deleteById(id);
    }
}
