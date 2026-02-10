package com.davivienda.taskflow.domain.model;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Label {
    private UUID id;
    private UUID projectId;
    private String name;
    private String color;
}
