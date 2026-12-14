package se.tobias.flowdesk.cases.casehandling.dto;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateRequest(
        @NotEmpty
        @Size(max = 255)
        String title,

        @Size(max = 2000)
        String description,

        @NotNull
        Long caseTypeId
){}
