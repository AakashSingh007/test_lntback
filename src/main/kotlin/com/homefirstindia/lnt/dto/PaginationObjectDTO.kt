package com.homefirstindia.lnt.dto


    data class PaginationResponse<T>(
        val content: List<T>,
        val pageable: PageableResponse,
        val totalPages: Int,
        val totalElements: Int,
        val last: Boolean,
        val first: Boolean,
        val size: Int,
        val number: Int,
        val numberOfElements: Int,
        val sort: SortResponse,
        val empty: Boolean
    )

    data class PageableResponse(
        val sort: SortResponse,
        val pageNumber: Int,
        val pageSize: Int,
        val offset: Long,
        val paged: Boolean,
        val unpaged: Boolean
    )

    data class SortResponse(
        val sorted: Boolean,
        val unsorted: Boolean,
        val empty: Boolean
    )
