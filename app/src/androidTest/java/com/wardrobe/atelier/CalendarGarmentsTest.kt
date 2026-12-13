package com.wardrobe.atelier

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.wardrobe.atelier.domain.Plan
import com.wardrobe.atelier.domain.Wear
import com.wardrobe.atelier.domain.Wardrobe
import com.wardrobe.atelier.ui.WearRow
import com.wardrobe.atelier.domain.Garment
import com.wardrobe.atelier.ui.CalendarGarments
import java.io.File
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class CalendarGarmentsTest {
    @get:Rule val ui = createComposeRule()

    @Test fun actualWearOpensItsOwnGarmentsAndRecordIndependently() {
        val planned = Garment(id = 1, name = "Planned shirt")
        val worn = Garment(id = 2, name = "Worn shirt")
        val shoes = Garment(id = 3, name = "Shoes", category = "鞋履")
        val plan = Plan(id = 1, items = listOf(planned.id, shoes.id))
        val wear = Wear(id = 8, planId = plan.id, items = listOf(worn.id, shoes.id), notes = "Changed shirt")
        val data = Wardrobe(garments = listOf(planned, worn, shoes), plans = listOf(plan), wears = listOf(wear))
        var opened = 0L
        var recordOpened = false
        ui.setContent { WearRow(wear, data, { opened = it.id }) { recordOpened = true } }
        ui.onNodeWithText(planned.name).assertDoesNotExist()
        ui.onNodeWithText(shoes.name).assertIsDisplayed()
        ui.onNodeWithText(worn.name).performClick()
        assertEquals(worn.id, opened)
        assertFalse(recordOpened)
        ui.onNodeWithText(wear.date).performClick()
        assertTrue(recordOpened)
    }

    @Test fun photosAndIllustrationsWrapInPlanOrderAndOpenTheChosenPiece() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val photo = File.createTempFile("plan-photo", ".png", context.cacheDir)
        try {
            val bitmap = Bitmap.createBitmap(40, 80, Bitmap.Config.ARGB_8888)
            bitmap.eraseColor(android.graphics.Color.MAGENTA)
            photo.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            bitmap.recycle()
            val pieces = (1..5).map { n ->
                Garment(id = n.toLong(), name = "Piece $n", image = if (n == 1) photo.path else "")
            }
            var opened = 0L
            ui.setContent { Box(Modifier.width(300.dp)) { CalendarGarments(pieces) { opened = it.id } } }
            val tiles = pieces.map { ui.onNode(hasClickAction() and hasText(it.name)).assertIsDisplayed() }
            val bounds = tiles.map { it.getUnclippedBoundsInRoot() }
            assertEquals(bounds[0].top, bounds[3].top)
            assertTrue(bounds[1].left > bounds[0].left)
            assertTrue(bounds[4].top >= bounds[0].bottom)
            ui.waitUntil(5000) {
                val pixels = tiles.first().captureToImage().toPixelMap()
                pixels[pixels.width / 2, pixels.width / 2] == Color.Magenta
            }
            val illustration = tiles[1].captureToImage().toPixelMap()
            assertNotEquals(illustration[3, 3], illustration[illustration.width / 2, illustration.width / 2])
            tiles.last().performClick()
            assertEquals(5L, opened)
        } finally {
            photo.delete()
        }
    }
}
