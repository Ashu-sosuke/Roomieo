package com.roomieo.app.core.data.repository

import com.roomieo.app.core.model.HostListing
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface ListingRepository {
    val myListing: StateFlow<HostListing?>
    suspend fun saveListing(listing: HostListing): Result<HostListing>
    suspend fun deleteListing(): Result<Unit>
}

class MockListingRepository : ListingRepository {

    private val _myListing = MutableStateFlow<HostListing?>(HostListing())
    override val myListing: StateFlow<HostListing?> = _myListing.asStateFlow()

    companion object {
        val instance: MockListingRepository by lazy { MockListingRepository() }
    }

    override suspend fun saveListing(listing: HostListing): Result<HostListing> {
        val saved = listing.copy(isPublished = true)
        _myListing.value = saved
        return Result.success(saved)
    }

    override suspend fun deleteListing(): Result<Unit> {
        _myListing.value = null
        return Result.success(Unit)
    }
}
