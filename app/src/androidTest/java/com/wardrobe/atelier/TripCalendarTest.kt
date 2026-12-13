package com.wardrobe.atelier

import android.graphics.Bitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.wardrobe.atelier.data.LocalLanguageSettings
import com.wardrobe.atelier.data.LocalStore
import com.wardrobe.atelier.domain.*
import com.wardrobe.atelier.presentation.LanguagePreferences
import java.io.File
import java.time.YearMonth
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.rules.TestRule

class TripCalendarTest {
    private val ui = createAndroidComposeRule<MainActivity>()
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val month = YearMonth.now()
    private var shirt = 0L
    private var coat = 0L
    private fun snapshot() = LocalStore(context).use { it.snapshot() }
    @get:Rule val rules: TestRule = RuleChain.outerRule(object : ExternalResource() {
        override fun before() {
            check(context.packageName.endsWith(".preview"))
            LanguagePreferences.initialize(LocalLanguageSettings(context))
            LanguagePreferences.select(false)
            LocalStore(context).use { store ->
                store.register("trip_${System.nanoTime()}", "Test12345", "旅行测试")
                shirt = store.saveGarment(Garment(name = "旅行衬衫"))
                val pants = store.saveGarment(Garment(name = "雾蓝长裤", category = "下装", color = "蓝色"))
                coat = store.saveGarment(Garment(name = "通勤外套", category = "外套", color = "棕色"))
                val capsule = store.saveCapsule(Capsule(name = "周末行李", looks = listOf(listOf(shirt, pants))))
                store.saveTrip(Trip(capsuleId = capsule, name = "杭州旅行", start = month.atDay(1).toString(), end = month.atDay(10).toString()))
            }
        }
        override fun after() { LocalStore(context).use { it.logout() } }
    }).around(ui)

    private fun click(label: String) {
        val node = ui.onNode(hasText(label) and hasClickAction())
        if (runCatching { node.assertIsDisplayed() }.isFailure) {
            runCatching { ui.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(label)) }
            runCatching { node.performScrollTo() }
        }
        node.assertIsDisplayed().performSemanticsAction(SemanticsActions.OnClick) { it() }
        ui.waitForIdle()
    }
    private fun shot(name: String) {
        ui.waitForIdle()
        val bitmap = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        val dir = File(context.getExternalFilesDir(null), "trip-qa").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
    private fun calendar() {
        ui.waitUntil(10000) { ui.onAllNodesWithText("穿搭日历").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithText("穿搭日历").performClick()
    }

    @Test fun tripDatesScopeOutfitsAndAllowOneExtraPiece() {
        calendar()
        val traveling = SemanticsMatcher.expectValue(androidx.compose.ui.semantics.SemanticsProperties.StateDescription, "旅行中")
        ui.onNode(hasText("1") and traveling).assertExists()
        ui.onNode(hasText("10") and traveling).assertExists()
        ui.onNode(hasText("11") and traveling).assertDoesNotExist()
        click("5")
        shot("calendar")
        click("安排计划")
        ui.onNodeWithText("行李 · 周末行李").assertIsSelected()
        ui.onNodeWithText("通勤外套").assertDoesNotExist()
        click("旅行衬衫")
        shot("picker")
        click("整个衣橱")
        click("通勤外套")
        click("行李 · 周末行李")
        ui.onNodeWithText("通勤外套").assertIsOn()
        ui.activityRule.scenario.recreate()
        ui.onNodeWithText("旅行衬衫").assertIsOn()
        click("保存")
        ui.waitUntil(10000) { snapshot().plans.size == 1 }
        assertEquals(listOf(shirt, coat), snapshot().plans.single().items)
        assertFalse(coat in snapshot().capsules.single().items)
        assertTrue(snapshot().wears.isEmpty())
        click("11")
        click("安排计划")
        ui.onNodeWithText("衣物范围").assertDoesNotExist()
        ui.onNodeWithText("通勤外套").assertExists()
    }

    @Test fun scheduleCustomLuggageFromCalendarAndReuseAnExistingLook() {
        calendar()
        val plan = ui.onNodeWithText("安排计划").assertIsDisplayed().getUnclippedBoundsInRoot()
        val trips = ui.onNodeWithText("旅行日程").assertIsDisplayed().assertHasClickAction().getUnclippedBoundsInRoot()
        assertTrue(trips.left > plan.right)
        assertEquals(plan.top, trips.top)
        assertEquals(plan.bottom, trips.bottom)
        assertTrue(trips.bottom - trips.top >= 52.dp)
        click("旅行日程")
        click("添加旅行")
        click("通勤外套")
        click("保存")
        ui.waitUntil(10000) { snapshot().trips.size == 2 }
        ui.onNodeWithText("安排计划").assertExists()
        assertEquals(listOf(coat), snapshot().capsules.single { it.systemName }.items)
        click("5")
        ui.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("杭州旅行"))
        click("杭州旅行")
        click("穿搭组合")
        click("安排到日历")
        ui.onNodeWithText("旅行衬衫").assertIsOn()
        click("保存")
        ui.waitUntil(10000) { snapshot().plans.size == 1 }
        assertEquals(month.atDay(5).toString(), snapshot().plans.single().date)
        ui.onNodeWithText("安排计划").assertExists()
    }
}
