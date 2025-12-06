package com.homefirstindia.lnt.util

import com.fasterxml.jackson.databind.ObjectMapper
import com.homefirstindia.lnt.dto.PageableResponse
import com.homefirstindia.lnt.dto.PaginationResponse
import com.homefirstindia.lnt.dto.SortResponse
import org.json.JSONObject
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Component

@Component
class PaginationUtils(
    private val objectMapper: ObjectMapper
) {

    fun createPaginationObject(
        pageable: Pageable,
        totalElements: Int,
        propertyList: List<Any>
    ): JSONObject {

        val isEmpty = propertyList.isEmpty()

        val isPaged = pageable.isPaged

        val totalPages = (totalElements + pageable.pageSize - 1) / pageable.pageSize

        val sort = if (pageable.sort.isSorted) {
            SortResponse(sorted = true, unsorted = false, empty = isEmpty)
        } else {
            SortResponse(sorted = false, unsorted = true, empty = isEmpty)
        }

        val pageableResponse = PageableResponse(
            sort = sort,
            pageNumber = if (isPaged) pageable.pageNumber else 0,
            pageSize = if (isPaged) pageable.pageSize else propertyList.size,
            offset = if (isPaged) pageable.offset else 0,
            paged = isPaged,
            unpaged = !isPaged
        )

        val paginationResponse = PaginationResponse(
            content = propertyList,
            pageable = pageableResponse,
            totalPages = totalPages,
            totalElements = totalElements,
            last = isPaged && pageable.pageNumber >= (totalPages - 1),
            first = isPaged && pageable.pageNumber == 0,
            size = if (isPaged) pageable.pageSize else propertyList.size,
            number = if (isPaged) pageable.pageNumber else 0,
            numberOfElements = totalElements,
            sort = sort,
            empty = isEmpty
        )

        return JSONObject(objectMapper.writeValueAsString(paginationResponse))
    }

}