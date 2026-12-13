package me.rerere.rikkahub.ui.theme

import androidx.compose.ui.graphics.Color
import me.rerere.bettertext.highlight.HighlightTextColorPalette

// 代码高亮配色，基于 Atom One。
// 代码块底色是 surfaceContainer，低对比的几个颜色在同一色相里调深/调亮，
// 保证在 surfaceContainer 和更深一档的 surfaceContainerHigh(est) 上都不低于 4.5:1。

// Atom One Dark Theme Colors
val AtomOneDarkPalette = HighlightTextColorPalette(
    keyword = Color(0xFFc678dd), // 紫色
    string = Color(0xFF98c379), // 绿色
    number = Color(0xFFd19a66), // 橙色
    comment = Color(0xFF8c93a1), // 灰色（原 #5c6370，对比度不足 4.5:1）
    function = Color(0xFF61afef), // 蓝色
    operator = Color(0xFF56b6c2), // 青色
    punctuation = Color(0xFFabb2bf), // 浅灰色
    className = Color(0xFFe5c07b), // 黄色
    property = Color(0xFFe17079), // 红色
    boolean = Color(0xFFd19a66), // 橙色
    variable = Color(0xFFe17079), // 红色
    tag = Color(0xFFe17079), // 红色
    attrName = Color(0xFFd19a66), // 橙色
    attrValue = Color(0xFF98c379), // 绿色
    fallback = Color(0xFFabb2bf) // 浅灰色
)

// Atom One Light Theme Colors
val AtomOneLightPalette = HighlightTextColorPalette(
    keyword = Color(0xFFa626a4), // 紫色
    string = Color(0xFF397338), // 绿色
    number = Color(0xFF895e01), // 橙色
    comment = Color(0xFF62676b), // 灰色
    function = Color(0xFF1358ef), // 蓝色
    operator = Color(0xFF016d9b), // 青色
    punctuation = Color(0xFF383a42), // 深灰色
    className = Color(0xFF895e01), // 黄色
    property = Color(0xFFc32b1d), // 红色
    boolean = Color(0xFF895e01), // 橙色
    variable = Color(0xFFc32b1d), // 红色
    tag = Color(0xFFc32b1d), // 红色
    attrName = Color(0xFF895e01), // 橙色
    attrValue = Color(0xFF397338), // 绿色
    fallback = Color(0xFF383a42) // 深灰色
)
