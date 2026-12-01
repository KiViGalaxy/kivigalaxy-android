package com.kivi.kivigalaxyapp.data.model

import com.google.firebase.firestore.IgnoreExtraProperties
import java.util.UUID

@IgnoreExtraProperties
data class AvatarConfig(
    val id: String = UUID.randomUUID().toString(),
    val userId: String = "",

    // Skin
    val skinTone: Int = 2,    // 0-5 index
    val skinUndertone: SkinUndertone = SkinUndertone.NEUTRAL,

    // Face shape
    val faceShape: Int = 0,    // 0-7

    // Eyes
    val eyeShape: Int = 0,    // 0-11
    val eyeColor: Int = 0,    // 0-9 (inc. cosmic colours)
    val eyebrowShape: Int = 0,    // 0-9
    val eyelashStyle: Int = 0,    // 0-5

    // Nose + Mouth
    val noseShape: Int = 0,    // 0-7
    val mouthShape: Int = 0,    // 0-9
    val lipColor: Int = 0,    // 0-11

    // Hair
    val hairStyle: Int = 0,    // 0-19
    val hairColor: Int = 0,    // 0-15 (inc. cosmic)
    val hairHighlight: Int = -1,   // -1 = none

    // Facial hair
    val facialHair: Int = -1,   // -1 = none, 0-7

    // Outfit
    val outfitStyle: Int = 0,    // 0-15
    val outfitColor1: Long = 0xFF7B2FFF,
    val outfitColor2: Long = 0xFF050714,
    val outfitPattern: Int = 0,

    // Accessories
    val glasses: Int = -1,
    val earrings: Int = -1,
    val hat: Int = -1,
    val neckAccessory: Int = -1,

    // Space FX (KiviGalaxy exclusive)
    val cosmicAura: Int = -1,   // -1=none, 0-5
    val auraColor: Long = 0xFF00E5FF,
    val spaceHelmet: Boolean = false,
    val orbitalRing: Boolean = false,
    val ringColor: Long = 0xFF00E5FF,
    val stardustEffect: Boolean = false,
    val nebulaCloud: Boolean = false,

    // Orb background
    val orbBackground: Int = 0,    // 0-5

    // Body
    val bodyType: Int = 1,    // 0-2
    val height: Float = 0.5f  // 0-1 scale
)

enum class SkinUndertone { COOL, NEUTRAL, WARM }
