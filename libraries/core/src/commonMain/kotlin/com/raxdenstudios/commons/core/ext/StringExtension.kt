@file:JvmMultifileClass
@file:JvmName("StringExtensionKt")

package com.raxdenstudios.commons.core.ext

import kotlin.jvm.JvmMultifileClass
import kotlin.jvm.JvmName

// Compiled into the StringExtensionKt class together with StringExtension.android.kt, so code built against the
// Android-only versions of this library still links.

fun String?.orDefault(
    default: String = String.EMPTY,
) = this ?: default

val String.Companion.EMPTY: String
    get() = ""

/**
 * Keeps only the ASCII letters (`A-Z`, `a-z`) and digits of this string, e.g. "Rock & Roll 80's" becomes
 * "RockRoll80s". Non-ASCII letters are removed too: on Android, call `removeDiacritics` first to keep "Canción" as
 * "Cancion".
 */
fun String.alphanumericOnly(): String = replace(NON_ALPHANUMERIC, String.EMPTY)

/**
 * Trims this string and replaces every run of whitespace (spaces, tabs, line breaks) with a single space,
 * e.g. " Hello \n  world " becomes "Hello world".
 *
 * Unicode spaces count as whitespace too, such as the no-break space (U+00A0). The result is the same on every
 * platform.
 */
fun String.collapseWhitespace(): String = buildString(length) {
    for (char in this@collapseWhitespace) {
        when {
            !char.isUnicodeWhitespace() -> append(char)
            lastOrNull() != ' ' -> append(' ')
        }
    }
}.trim { char -> char.isUnicodeWhitespace() || char.isTrimmedOnAndroid() }

private val NON_ALPHANUMERIC = Regex("""[^A-Za-z0-9]""")

// The Unicode White_Space characters, which are what the regex \s matches on Android. They are listed here because
// \s matches fewer characters on the JVM, and Char.isWhitespace() leaves out U+0085.
private fun Char.isUnicodeWhitespace(): Boolean = when (this) {
    in '\u0009'..'\u000D',
    '\u0020',
    '\u0085',
    '\u00A0',
    '\u1680',
    in '\u2000'..'\u200A',
    '\u2028',
    '\u2029',
    '\u202F',
    '\u205F',
    '\u3000',
    -> true

    else -> false
}

// Characters that trim() also removes from both ends on Android, although \s does not match them.
private fun Char.isTrimmedOnAndroid(): Boolean = this in '\u001C'..'\u001F' || this == '\u180E'
