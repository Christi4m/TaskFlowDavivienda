package com.davivienda.taskflow.domain.model;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BoardColumn {
    private UUID id;
    private UUID projectId;
    private String name;
    private Integer position;
    private String color;
}
