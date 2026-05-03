package com.victorseidel.starter_project.exceptions;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ErrorResponse
{
    private Integer status;
    private String message;
}