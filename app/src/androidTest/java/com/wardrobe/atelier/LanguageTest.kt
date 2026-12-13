package com.wardrobe.atelier

import androidx.compose.ui.test.*
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import com.wardrobe.atelier.domain.Garment
import com.wardrobe.atelier.ui.displayName
import com.wardrobe.atelier.ui.displayNotes
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.wardrobe.atelier.presentation.LanguagePreferences
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LanguageTest {
    private val ui = createAndroidComposeRule<MainActivity>()
    @get:Rule val rules: org.junit.rules.TestRule = org.junit.rules.RuleChain.outerRule(object : org.junit.rules.ExternalResource() {
        override fun before() {
            val context = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext
            check(context.packageName.endsWith(".preview"))
            com.wardrobe.atelier.data.LocalStore(context).use { it.logout() }
            context.deleteDatabase("wardrobe.db") // Fresh demo without user-created records from other preview tests.
        }
    }).around(ui)
    private fun assertEnglishScreen() {
        val nodes = ui.onAllNodes(SemanticsMatcher("has displayed text") { node ->
            val config = node.config
            val values = config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } +
                config.getOrNull(SemanticsProperties.ContentDescription).orEmpty() +
                config.getOrNull(SemanticsProperties.EditableText)?.text.orEmpty()
            values.any { text -> text.any { Character.UnicodeScript.of(it.code) == Character.UnicodeScript.HAN } }
        }, useUnmergedTree = true)
        nodes.assertCountEquals(0)
    }

    private fun shot(name: String) {
        assertEnglishScreen()
        ui.waitForIdle()
        val bitmap = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        val folder = java.io.File(ui.activity.getExternalFilesDir(null), "language-qa").apply { mkdirs() }
        java.io.File(folder, "$name.png").outputStream().use { bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }
    @Test fun switchLanguageAndRestoreAfterRecreation() {
        ui.waitUntil(10000) { ui.onAllNodesWithText("English").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithText("English").performScrollTo().performClick()
        ui.onNodeWithText("Start my wardrobe").assertExists()
        ui.onNodeWithText("Explore the demo wardrobe").assertExists()
        shot("01-english-welcome")
        assertTrue(ui.activity.getSharedPreferences("appearance", 0).getBoolean("english", false))
        ui.activityRule.scenario.recreate()
        ui.waitForIdle()
        ui.onNodeWithText("Start my wardrobe").assertExists()
        ui.onNodeWithText("Explore the demo wardrobe").performScrollTo().performClick()
        ui.waitUntil(10000) { ui.onAllNodesWithText("What are you looking for?").fetchSemanticsNodes().isNotEmpty() }
        shot("02-english-wardrobe")
        ui.onNodeWithText("Add clothing").performClick()
        ui.onNodeWithText("Add a new item").assertExists()
        assertEnglishScreen()
        ui.onNodeWithContentDescription("Back").performClick()
        ui.runOnIdle {
            com.wardrobe.atelier.data.LocalStore(ui.activity).use { store ->
                val data = store.snapshot()
                val g = data.active.first()
                assertTrue(data.active.all { it.displayName.all { c -> c.code < 128 } })
                assertTrue(data.outfits.all { it.displayName.all { c -> c.code < 128 } && it.displayNotes.all { c -> c.code < 128 } })
                assertEquals("奶油白基础衬衫", Garment(name = "奶油白基础衬衫").displayName)
                assertEquals("Blue shirt", Garment(name = "蓝色衬衫", systemName = true).displayName)
                assertTrue(com.wardrobe.atelier.ui.matchesLocalized(g, g.displayName))
                assertTrue(com.wardrobe.atelier.ui.matchesLocalized(g, "${com.wardrobe.atelier.ui.localized(g.color)} ${com.wardrobe.atelier.ui.localized(g.category)}"))
                assertTrue(com.wardrobe.atelier.ui.matchesLocalized(g, g.name))
            }
        }
        val before = com.wardrobe.atelier.data.LocalStore(ui.activity).use { it.snapshot() }
        ui.onNodeWithText("Outfit ideas").performScrollTo().performClick()
        ui.waitForIdle()
        ui.waitUntil(10000) { ui.onAllNodesWithText("Tap a piece to lock it").fetchSemanticsNodes().isNotEmpty() }
        shot("03-english-inspiration")
        ui.onAllNodes(hasContentDescription("Lock ", substring = true) and hasClickAction()).onFirst().performClick()
        ui.onNodeWithText("1 locked · 0 excluded").assertExists()
        ui.onNodeWithText("Adjust pieces").performScrollTo().performClick()
        ui.onNodeWithText("Hide pieces").assertExists()
        assertEnglishScreen()
        ui.onNodeWithText("Hide pieces").performClick()
        ui.onNodeWithText("Pickup list").performScrollTo().performClick()
        ui.onNodeWithContentDescription("Back").assertExists()
        assertEnglishScreen()
        ui.onNodeWithContentDescription("Back").performClick()
        ui.onNodeWithText("Tap a piece to lock it").assertExists()
        ui.onNodeWithContentDescription("Back").performClick()
        ui.onNodeWithText("What are you looking for?").assertExists()
        ui.onNodeWithText("Outfit ideas").performClick()
        ui.onNodeWithText("1 locked · 0 excluded").assertExists()
        ui.onNodeWithContentDescription("Back").performClick()
        ui.onNodeWithText("Outfit calendar").performClick()
        shot("06-english-calendar")
        ui.onNodeWithText("Plan an outfit").performClick()
        ui.onNodeWithText("Also save to favorites").assertIsOff()
        assertEnglishScreen()
        ui.onNodeWithContentDescription("Back").performClick()
        ui.onNodeWithText("Care records").performClick()
        shot("07-english-care")
        ui.onNodeWithText("My space", substring = false).performClick()
        ui.onNodeWithText("English").assertExists()
        shot("04-english-profile")
        ui.onNodeWithTag("profile.metrics").performClick()
        ui.onNodeWithText("All time").performScrollTo().performClick()
        assertEnglishScreen()
        ui.onNodeWithTag("profile.list").performScrollToKey("metrics")
        ui.onNodeWithTag("profile.metrics").performClick()
        ui.onNodeWithText("Travel light").assertDoesNotExist()
        ui.onNodeWithText("Outfit calendar").performClick()
        ui.onNodeWithText("Trips").performScrollTo().performClick()
        ui.waitForIdle()
        shot("05-english-travel")
        ui.runOnUiThread { ui.activity.onBackPressedDispatcher.onBackPressed() }
        ui.onNodeWithText("My space").performClick()
        ui.onNodeWithText("Simplified Chinese").performScrollTo().performClick()
        val after = com.wardrobe.atelier.data.LocalStore(ui.activity).use { it.snapshot() }
        assertEquals(before, after)
        ui.onNodeWithText("我的", substring = false).assertExists()
        assertFalse(ui.activity.getSharedPreferences("appearance", 0).getBoolean("english", true))
        ui.runOnIdle { assertFalse(LanguagePreferences.english) }
    }
}
