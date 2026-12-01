package com.kivi.kivigalaxyapp.ui.avatar

import com.kivi.kivigalaxyapp.data.model.AvatarConfig

data class AvatarBuilderUiState(
    val config: AvatarConfig = AvatarConfig(),
    val selectedCategory: AvatarCategory = AvatarCategory.SKIN,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false
)

enum class AvatarCategory(val label: String, val icon: String) {
    SKIN("Skin", "🎨"),
    FACE("Face", "😊"),
    HAIR("Hair", "💇"),
    EYES("Eyes", "👁"),
    OUTFIT("Outfit", "👕"),
    ACCESSORIES("Extras", "✨"),
    SPACE_FX("Space FX", "🌌"),
    ORB("Orb", "🔮")
}

sealed class AvatarOption(val id: String) {
    data class ColorSwatch(val optionId: String, val color: androidx.compose.ui.graphics.Color) : AvatarOption(optionId)
    data class StylePreview(val optionId: String, val drawPreview: (androidx.compose.ui.graphics.drawscope.DrawScope) -> Unit) : AvatarOption(optionId)
    data class Toggle(val optionId: String, val label: String, val icon: String) : AvatarOption(optionId)

    fun isSelectedIn(config: AvatarConfig): Boolean {
        // Simple implementation for now
        return false 
    }
}
