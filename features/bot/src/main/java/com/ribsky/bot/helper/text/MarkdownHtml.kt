package com.ribsky.bot.helper.text

private val heading = Regex("""^#{1,6}\s+(.+?)\s*#*$""")
private val bullet = Regex("""^(\s*)[-*+]\s+""")
private val code = Regex("""`{1,3}([^`\n]+)`{1,3}""")
private val bold = Regex("""(\*\*|__)(?=\S)(.+?)(?<=\S)\1""")
private val italic = Regex("""(?<![\w*])([*_])(?=[^\s*_])([^\n]+?)(?<=[^\s*_])\1(?![\w*])""")

/**
 * The model answers in Markdown while the chat shows HTML: without this the markers stay
 * visible, line breaks disappear and a "<" in the answer hides the text after it.
 */
fun String.markdownToHtml(): String = trim().lines().joinToString("<br>") { line ->
    val escaped = line.trimEnd().escapeHtml()
    val title = heading.find(escaped)?.groupValues?.get(1)
    val text = title?.let { "**${it.replace("**", "")}**" } ?: escaped.replace(bullet, "$1• ")
    text.replace(code, "$1")
        .replace(bold, "<b>$2</b>")
        .replace(italic, "<i>$2</i>")
}

fun String.escapeHtml(): String = replace("&", "&amp;")
    .replace("<", "&lt;")
    .replace(">", "&gt;")
    .replace("\n", "<br>")
