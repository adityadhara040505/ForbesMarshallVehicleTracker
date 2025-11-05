package com.example.forbesmarshallvehicletracker

// Simple data class for coordinates (no Google Maps needed)
data class LatLng(
    val latitude: Double,
    val longitude: Double
)

data class Destination(
    val name: String,
    val latLng: LatLng
)

object DestinationsData {
    val puneDestinations = listOf(
        Destination("Dagdu Sheth Halwai", LatLng(18.5204, 73.8567)),
        Destination("VIT Pune (Bibwewadi)", LatLng(18.5602, 73.8192)),
        Destination("Aga Khan Palace", LatLng(18.5447, 73.8244)),
        Destination("Shaniwarwada Fort", LatLng(18.5243, 73.8554)),
        Destination("Osho Ashram", LatLng(18.5631, 73.8234)),
        Destination("Pataleshwar Cave", LatLng(18.5308, 73.8364)),
        Destination("Rasta Peth Market", LatLng(18.5242, 73.8589)),
        Destination("Koregaon Park", LatLng(18.5674, 73.9087)),
        Destination("Baner (North Pune)", LatLng(18.5877, 73.8063)),
        Destination("Hinjewadi IT Park", LatLng(18.5920, 73.7455)),
        Destination("Camp (Central Pune)", LatLng(18.5233, 73.8623)),
        Destination("Katraj", LatLng(18.4745, 73.8667)),
        Destination("Boat Club", LatLng(18.5305, 73.8725)),
        Destination("Phule Garden", LatLng(18.5244, 73.8554)),
        Destination("University of Pune", LatLng(18.5595, 73.8190))
    )
}

