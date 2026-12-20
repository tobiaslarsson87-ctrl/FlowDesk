package se.tobias.flowdesk.ui.cases.dto;

import java.util.List;

// representation of a paginated response, mirrors PagedModel from case-service
public record PageRep(
        List<CaseRep> content,
        PageInfo page
)
// JSON Example: { "size": 20, "number": 0, "totalElements": 3, "totalPages": 1 }
{
    public record PageInfo (int size, int number, long totalElements, int totalPages) {}
}
