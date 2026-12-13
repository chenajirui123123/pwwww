package com.wardrobe.atelier.domain

import java.time.LocalDate

data class Trip(
    val id: Long = 0,
    val capsuleId: Long,
    val start: String,
    val end: String,
    val name: String = "",
) {
    fun includes(date: String) = date in start..end

    fun validate() {
        require(name.trim().length <= 40) { "旅行名称最多 40 个字" }
        require(listOf(start, end).all { runCatching { LocalDate.parse(it).toString() == it && it.length == 10 }.getOrDefault(false) }) {
            "请选择有效日期"
        }
        require(start <= end) { "返程日期不能早于出发日期" }
    }
}
