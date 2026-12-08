package com.ousl.student_management.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StudentRequest(

        @NotBlank(message = "Name is required")
        @Size(max = 100)
        String name,

        @NotBlank(message = "Course is required")
        @Size(max = 100)
        String course,

        @Size(max = 200)
        String address

) {
}