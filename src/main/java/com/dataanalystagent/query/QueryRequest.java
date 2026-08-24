package com.dataanalystagent.query;

import jakarta.validation.constraints.NotBlank;

public record QueryRequest(@NotBlank String question) {
}
