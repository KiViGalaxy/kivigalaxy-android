package com.kivi.kivigalaxy.ui.test

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.kivi.kivigalaxy.ui.galaxy.components.GalaxyCanvas
import com.kivi.kivigalaxy.ui.galaxy.components.HyperSpaceBackground
import com.kivi.kivigalaxy.util.MockDataGenerator
import com.kivi.kivigalaxy.ui.theme.KIVIGALAXYTheme

@Preview(showBackground = true, backgroundColor = 0xFF050714)
@Composable
fun Phase6FullCanvasPreview() {
    KIVIGALAXYTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            HyperSpaceBackground()
            
            GalaxyCanvas(
                elements = emptyList(),
                feedItems = MockDataGenerator.getMockFeedItems(),
                mutualMembers = MockDataGenerator.getMockMutualMembers(),
                onElementTap = {},
                onElementDrag = { _, _, _ -> },
                onFeedItemTap = {}
            )
        }
    }
}
