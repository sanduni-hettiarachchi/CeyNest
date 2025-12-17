package com.example.ceynest

import com.google.android.gms.maps.model.LatLng

data class TravelPlace(
    val name: String,
    val location: LatLng,
    val description: String,
    val activityClass: Class<*>
)

object TravelPlaces {
    val SIGIRIYA = TravelPlace(
        "Sigiriya Rock Fortress",
        LatLng(7.9569, 80.7597),
        "Ancient rock fortress and UNESCO World Heritage Site",
        SigiriyaActivity::class.java
    )
    
    val GALLE_FORT = TravelPlace(
        "Galle Fort",
        LatLng(6.0329, 80.2169),
        "UNESCO World Heritage Site with colonial architecture",
        GalleFortActivity::class.java
    )
    
    val NINE_ARCHES = TravelPlace(
        "Nine Arches Bridge",
        LatLng(6.8636, 81.0444),
        "Stunning colonial-era railway bridge in Ella",
        NineArchesActivity::class.java
    )
    
    fun getAllPlaces(): List<TravelPlace> {
        return listOf(SIGIRIYA, GALLE_FORT, NINE_ARCHES)
    }
}


