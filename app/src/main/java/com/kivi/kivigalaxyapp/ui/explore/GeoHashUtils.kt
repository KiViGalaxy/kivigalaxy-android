package com.kivi.kivigalaxyapp.ui.explore

import kotlin.math.*

object GeoHashUtils {

    private const val BASE32 = "0123456789bcdefghjkmnpqrstuvwxyz"

    fun encode(lat: Double, lng: Double, precision: Int = 5): String {
        var minLat = -90.0; var maxLat = 90.0
        var minLng = -180.0; var maxLng = 180.0
        val hash = StringBuilder()
        var bits = 0; var bitsTotal = 0; var hashValue = 0

        while (hash.length < precision) {
            if (bitsTotal % 2 == 0) {
                val mid = (minLng + maxLng) / 2
                if (lng > mid) { hashValue = (hashValue shl 1) or 1; minLng = mid }
                else { hashValue = hashValue shl 1; maxLng = mid }
            } else {
                val mid = (minLat + maxLat) / 2
                if (lat > mid) { hashValue = (hashValue shl 1) or 1; minLat = mid }
                else { hashValue = hashValue shl 1; maxLat = mid }
            }
            bits++; bitsTotal++
            if (bits == 5) {
                hash.append(BASE32[hashValue])
                bits = 0; hashValue = 0
            }
        }
        return hash.toString()
    }

    fun neighbors(hash: String): List<String> {
        val last = hash.last()
        val idx = BASE32.indexOf(last)
        val prefix = hash.dropLast(1)
        return listOf(
            prefix + BASE32[(idx + 1) % 32],
            prefix + BASE32[(idx - 1 + 32) % 32],
            prefix + BASE32[(idx + 4) % 32],
            prefix + BASE32[(idx - 4 + 32) % 32]
        )
    }

    fun distanceKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val R = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLng / 2).pow(2)
        return R * 2 * atan2(sqrt(a), sqrt(1 - a))
    }
}
