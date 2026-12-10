package com.techvehicle.app.data.model

data class MapsGroundedPlace(
    val title: String,
    val uri: String,
    val placeId: String = ""
)

data class MapsSearchResult(
    val query: String,
    val summaryText: String,
    val places: List<MapsGroundedPlace>,
    val hubLabel: String
)

sealed interface MapsLookupState {
    data object Idle : MapsLookupState
    data object Loading : MapsLookupState
    data class Success(val result: MapsSearchResult) : MapsLookupState
    data class Error(val message: String) : MapsLookupState
}
