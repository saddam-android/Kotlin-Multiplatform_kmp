package com.logituit.logix.playerkmp.data.paging

import app.cash.paging.PagingSource
import app.cash.paging.PagingState
import arrow.core.Either
import com.logituit.logix.playerkmp.data.model.ApiError
import com.logituit.logix.playerkmp.data.model.Carousel
import com.logituit.logix.playerkmp.data.repository.MobileHomeRepository
import com.logituit.logix.playerkmp.ui.domainUseCase.MobileHomeUseCase
import com.logituit.logix.playerkmp.util.Constants

/**
 * PagingSource implementation for loading mobile home data with pagination.
 */
class MobileHomePagingSource(
    private val mobileHomeUseCase: MobileHomeUseCase,
    private val primaryParameter: String? = null
) : PagingSource<Int, Carousel>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Carousel> {
        // Start with page 1 if undefined
        val page = params.key ?: Constants.Api.DEFAULT_PAGE
        val limit = params.loadSize
        
        return when (val response = mobileHomeUseCase.getMobileHomePageUI(primaryParameter ?:"mobile_home", page, limit)) {
            is Either.Left -> {
                val error = response.value
                LoadResult.Error(Exception(error.message))
            }
            is Either.Right -> {
                val data = response.value.data
                val totalCount = response.value.totalCount
                val totalPages = (totalCount + limit - 1) / limit
                
                LoadResult.Page(
                    data = data,
                    prevKey = if (page > 1) page - 1 else null,
                    nextKey = if (page < totalPages) page + 1 else null
                )
            }
        }
    }
    
    override fun getRefreshKey(state: PagingState<Int, Carousel>): Int? {
        // Try to find the page key of the closest page to anchorPosition
        // from either the prevKey or the nextKey
        return state.anchorPosition?.let { anchorPosition ->
            val anchorPage = state.closestPageToPosition(anchorPosition)
            anchorPage?.prevKey?.plus(1) ?: anchorPage?.nextKey?.minus(1)
        }
    }
}
