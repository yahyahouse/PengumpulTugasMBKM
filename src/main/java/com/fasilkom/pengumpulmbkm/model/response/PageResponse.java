package com.fasilkom.pengumpulmbkm.model.response;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

/** One page of a list plus what a client needs to render pagination. page is zero-based. */
public record PageResponse<T>(List<T> items, int page, int size, long totalItems, int totalPages) {

    public static <S, T> PageResponse<T> of(Page<S> page, Function<S, T> mapper) {
        return new PageResponse<>(page.getContent().stream().map(mapper).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }
}
