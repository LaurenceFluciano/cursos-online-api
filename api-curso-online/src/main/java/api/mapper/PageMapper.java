package api.mapper;

import api.dto.PageResponse;

import org.springframework.data.domain.Page;

public final class PageMapper {

    private PageMapper() { }

    public static <T> PageResponse<T> toResponse(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }
}