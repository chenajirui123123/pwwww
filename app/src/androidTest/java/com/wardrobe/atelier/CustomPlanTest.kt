package com.wardrobe.atelier

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.wardrobe.atelier.data.LocalLanguageSettings
import com.wardrobe.atelier.data.LocalStore
import com.wardrobe.atelier.domain.Garment
import com.wardrobe.atelier.presentation.LanguagePreferences
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.rules.TestRule

class CustomPlanTest {
    private val ui = createAndroidComposeRule<MainActivity>()
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private var shirt = 0L
    private var skirt = 0L

    @get:Rule val rules: TestRule = RuleChain.outerRule(object : ExternalResource() {
        override fun before() {
            check(context.packageName.endsWith(".preview"))
            LanguagePreferences.initialize(LocalLanguageSettings(context))
            LanguagePreferences.select(false)
            LocalStore(context).use { store ->
                store.register("plan_${System.nanoTime()}", "Plan12345", "行程测试")
                shirt = store.saveGarment(Garment(name = "我的白衬衫"))
                skirt = store.saveGarment(Garment(name = "我的蓝裙", category = "下装"))
            }
        }
        override fun after() { LocalStore(context).use { it.logout() } }
    }).around(ui)

    private fun openCalendar() {
        ui.waitUntil(10000) { ui.onAllNodesWithText("穿搭日历").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithText("穿搭日历").performClick()
        ui.onNodeWithText("安排计划").performClick()
    }

    private fun piece(name: String) = ui.onNode(hasText(name) and isToggleable()).performScrollTo()
    private fun snapshot() = LocalStore(context).use { it.snapshot() }

    @Test fun buildFromWardrobeWithoutAnySavedOutfits() {
        openCalendar()
        ui.onNodeWithText("保存").assertIsNotEnabled()
        ui.onNodeWithText("已有搭配").performClick()
        ui.onNodeWithText("还没有保存的搭配，可切换到自选衣物。").assertExists()
        ui.onNodeWithText("自选衣物").performClick()
        piece("我的白衬衫").performClick()
        ui.activityRule.scenario.recreate()
        piece("我的白衬衫").assertIsOn()
        ui.onNodeWithText("保存").performClick()
        ui.waitUntil(10000) { snapshot().plans.size == 1 }
        val data = snapshot()
        val plan = data.plans.single()
        assertEquals("自选搭配", plan.title)
        assertTrue(plan.systemTitle)
        assertEquals(listOf(shirt), plan.items)
        assertTrue(data.outfits.isEmpty())
        assertTrue(data.wears.isEmpty())
    }

    @Test fun savedCalendarPlanCanBeFavoritedLater() {
        openCalendar()
        piece("我的白衬衫").performClick()
        ui.onNodeWithText("同时收藏这套搭配").assertIsOff()
        ui.onNodeWithText("保存").performClick()
        ui.waitUntil(10000) { snapshot().plans.size == 1 }
        val before = snapshot()
        assertTrue(before.outfits.isEmpty())
        val thumbnail = hasClickAction() and hasText("我的白衬衫")
        ui.onNode(hasScrollToIndexAction()).performScrollToNode(thumbnail)
        ui.onNode(thumbnail).performScrollTo().assertIsDisplayed()
        ui.waitUntil(10000) { ui.onAllNodesWithText("计划已保存").fetchSemanticsNodes().isEmpty() }
        ui.onNode(thumbnail).performClick()
        ui.waitUntil(5000) { ui.onAllNodesWithText("衣物档案").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithContentDescription("返回").performClick()
        ui.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("收藏这套"))
        ui.onNodeWithText("收藏这套").performClick()
        ui.waitUntil(10000) { snapshot().outfits.size == 1 }
        ui.onNodeWithText("已收藏").assertIsNotEnabled()
        val after = snapshot()
        assertEquals(before.plans, after.plans)
        assertEquals(before.wears, after.wears)
        val saved = after.outfits.single()
        assertEquals(listOf(shirt), saved.items)
        assertTrue(saved.systemName)
        ui.onNodeWithText("我的").performClick()
        ui.onNodeWithText("收藏的搭配").performClick()
        ui.onNodeWithText("自选搭配").assertExists()
    }

    @Test fun adaptSavedOutfitAndReopenPlanWithoutChangingOriginal() {
        // The profile's create-outfit flow writes through the ViewModel and refreshes the UI.
        ui.waitUntil(10000) { ui.onAllNodesWithText("我的").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithText("我的").performClick()
        ui.onNodeWithText("收藏的搭配").performClick()
        ui.onNodeWithText("自己组合一套").performClick()
        ui.onNodeWithText("搭配名称 *").performScrollTo().performTextInput("周末原搭配")
        piece("我的白衬衫").performClick()
        ui.onNodeWithText("保存").performClick()
        ui.waitUntil(10000) { ui.onAllNodesWithText("周末原搭配").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithContentDescription("返回").performClick()
        ui.onNodeWithText("穿搭日历").performClick()
        ui.onNodeWithText("安排计划").performClick()
        ui.onNodeWithText("已有搭配").performClick()
        ui.onNodeWithText("周末原搭配").performClick()
        ui.onNodeWithText("自选衣物").performClick()
        piece("我的白衬衫").assertIsOn()
        piece("我的蓝裙").performClick()
        ui.onNodeWithText("搭配名称（选填）").performScrollTo().performTextReplacement("周一穿搭")
        ui.onNodeWithText("保存").performClick()
        ui.waitUntil(10000) { snapshot().plans.size == 1 }
        val original = snapshot().plans.single()
        assertEquals("周一穿搭", original.title)
        assertFalse(original.systemTitle)
        assertEquals(listOf(shirt, skirt), original.items)
        assertEquals(0L, original.outfitId)
        ui.onNode(hasScrollToIndexAction()).performScrollToNode(hasContentDescription("调整计划"))
        ui.onNodeWithContentDescription("调整计划").performClick()
        piece("我的蓝裙").assertIsOn()
        piece("我的白衬衫").performClick()
        ui.onNodeWithText("同时收藏这套搭配").assertIsOff().performClick()
        ui.activityRule.scenario.recreate()
        ui.onNodeWithText("同时收藏这套搭配").assertIsOn()
        ui.onNodeWithText("保存").performClick()
        ui.waitUntil(10000) { snapshot().plans.single().items == listOf(skirt) }
        val data = snapshot()
        assertEquals(original.id, data.plans.single().id)
        assertEquals(2, data.outfits.size)
        assertEquals(listOf(shirt), data.outfits.single { it.name == "周末原搭配" }.items)
        assertEquals(listOf(skirt), data.outfits.single { it.name == "周一穿搭" }.items)
        assertFalse(data.outfits.single { it.name == "周一穿搭" }.systemName)
        assertTrue(data.wears.isEmpty())
    }
}
