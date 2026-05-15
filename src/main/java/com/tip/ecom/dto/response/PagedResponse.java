package com.tip.ecom.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Wrapper for paginated results.
 * The static factory {@code of(Page)} applies the Factory Method pattern.
 */
@Getter
@Builder
@Schema(description = "Paginated result wrapper")
public class PagedResponse<T> {

    @Schema(description = "Page content")
    private final List<T> content;

    @Schema(description = "Current page number (0-based)", example = "0")
    private final int page;

    @Schema(description = "Page size", example = "10")
    private final int size;

    @Schema(description = "Total number of elements across all pages", example = "100")
    private final long totalElements;

    @Schema(description = "Total number of pages", example = "10")
    private final int totalPages;

    @Schema(description = "Whether this is the first page", example = "true")
    private final boolean first;

    @Schema(description = "Whether this is the last page", example = "false")
    private final boolean last;

    public static <T> PagedResponse<T> of(Page<T> page) {
        return PagedResponse.<T>builder()
                .content(page.getContent())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }
}
