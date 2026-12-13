package com.wardrobe.atelier

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.wardrobe.atelier.data.LocalLanguageSettings
import com.wardrobe.atelier.data.LocalStore
import com.wardrobe.atelier.domain.Care
import com.wardrobe.atelier.domain.Garment
import com.wardrobe.atelier.presentation.LanguagePreferences
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.rules.TestRule

class MainNavigationTest {
    private val ui = createAndroidComposeRule<MainActivity>()
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val isTab = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)
    private fun tab(text: String) = ui.onNode(isTab and hasText(text))

    @get:Rule val rules: TestRule = RuleChain.outerRule(object : ExternalResource() {
        override fun before() {
            check(context.packageName.endsWith(".preview"))
            LanguagePreferences.initialize(LocalLanguageSettings(context))
            LanguagePreferences.select(false)
            LocalStore(context).use {
                it.register("nav_${System.nanoTime()}", "Navigation123", "导航测试")
                it.saveGarment(Garment(name = "测试衬衣"))
            }
        }
        override fun after() { LocalStore(context).use { it.logout() } }
    }).around(ui)

    @Test fun profileActionsAreAvailableWithoutOpeningSettingsOrInsights() {
        ui.waitUntil(10000) { ui.onAllNodes(isTab).fetchSemanticsNodes().size == 4 }
        tab("我的").performClick()
        val profile = ui.onNodeWithTag("profile.list")
        ui.onNodeWithTag("profile.metrics").assertHasClickAction()
        ui.onNodeWithContentDescription("修改昵称").assertHasClickAction()

        listOf("收藏的搭配", "穿着历史", "洗护历史", "收纳位置", "修改密码",
            "导出加密备份", "从备份恢复", "退出当前账号").forEach { label ->
            profile.performScrollToNode(hasText(label))
            ui.onNodeWithText(label).assertIsDisplayed().assertHasClickAction()
            tab("我的").assertIsSelected()
        }
        profile.performScrollToNode(hasText("导出加密备份"))
        ui.onNodeWithText("导出加密备份").performClick()
        ui.onNodeWithText("设置备份口令").assertIsDisplayed()
        ui.onNodeWithText("取消").performClick()
        profile.performScrollToNode(hasText("穿着历史"))
        ui.onNodeWithText("穿着历史").performClick()
        ui.onNodeWithText("记录实际穿着").assertExists()
        ui.onNodeWithContentDescription("返回").performClick()
        tab("我的").assertIsSelected()
    }

    @Test fun calendarAndCareRetainTheirStateAcrossTabsAndDetails() {
        ui.waitUntil(10000) { ui.onAllNodes(isTab).fetchSemanticsNodes().size == 4 }
        tab("衣橱").assertIsSelected()
        tab("穿搭日历").performClick()
        ui.onNodeWithContentDescription("下个月").performClick()
        ui.onNodeWithText("15").performScrollTo().performClick()

        tab("洗护记录").performClick()
        tab("洗护记录").assertIsSelected()
        ui.onNodeWithText("可穿 1").performScrollTo().performClick()
        ui.onNodeWithText("标记为待洗 →").performScrollTo().performClick()
        ui.waitUntil(10000) { LocalStore(context).use { it.snapshot().garments.single().care == Care.DIRTY } }
        ui.onNodeWithText("待洗 1").performScrollTo().performClick()
        ui.onNodeWithText("洗护历史").performScrollTo().performClick()
        ui.onAllNodes(isTab).assertCountEquals(0)
        ui.onNodeWithText("可穿 → 待洗").assertExists()
        ui.onNodeWithContentDescription("返回").performClick()

        ui.onNodeWithContentDescription("我的").performClick()
        tab("我的").assertIsSelected()
        tab("洗护记录").performClick()
        ui.onNodeWithText("开始清洗 →").performScrollTo().assertIsDisplayed()
        tab("穿搭日历").performClick()
        ui.activityRule.scenario.recreate()
        tab("穿搭日历").assertIsSelected()
        ui.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("安排计划"))
        ui.onNodeWithText("安排计划").performClick()
        ui.onNodeWithText(YearMonth.now().plusMonths(1).atDay(15).toString()).assertExists()
        ui.onNodeWithContentDescription("返回").performClick()
        tab("穿搭日历").assertIsSelected()
        ui.runOnUiThread { ui.activity.onBackPressedDispatcher.onBackPressed() }
        tab("衣橱").assertIsSelected()
        ui.onNodeWithText("1 件").assertDoesNotExist()
        val ideas = ui.onNodeWithText("穿搭灵感").assertHasClickAction().assertIsDisplayed().getUnclippedBoundsInRoot()
        val batch = ui.onNodeWithText("批量录入").assertHasClickAction().assertIsDisplayed().getUnclippedBoundsInRoot()
        assertTrue(ideas.right < batch.left)
        assertEquals(ideas.top, batch.top)
        assertEquals(ideas.bottom, batch.bottom)
        assertTrue(ideas.bottom - ideas.top >= 59.5.dp)
        LocalStore(context).use { assertEquals(0, it.snapshot().wears.size) }
    }
}
