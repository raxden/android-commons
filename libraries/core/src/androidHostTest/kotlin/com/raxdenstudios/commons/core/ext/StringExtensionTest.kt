package com.raxdenstudios.commons.core.ext

import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

internal class StringExtensionTest {

    @Test
    fun `null orDefault should return default value`() {
        val nullValue: String? = null

        assertEquals(String.EMPTY, nullValue.orDefault())
        assertEquals("empty", nullValue.orDefault("empty"))
        assertEquals("empty", "empty".orDefault("empty2"))
    }

    @Test
    fun `Given a string with US decimal format, When toDouble is called with US locale, Then return correct Double`() {
        val value = "123.45"

        val result = value.toDouble(Locale.US)

        assertThat(result).isEqualTo(123.45)
    }

    @Test
    fun `Given a string with German decimal format, When toDouble is called, Then return correct Double`() {
        val value = "123,45"

        val result = value.toDouble(Locale.GERMANY)

        assertThat(result).isEqualTo(123.45)
    }

    @Test
    fun `Given a string with surrounding whitespace, When toDouble is called, Then trim and return correct Double`() {
        val value = "  123.45  "

        val result = value.toDouble(Locale.US)

        assertThat(result).isEqualTo(123.45)
    }

    @Test
    fun `Given an invalid string, When toDouble is called, Then return 0_0`() {
        val value = "not-a-number"

        val result = value.toDouble(Locale.US)

        assertThat(result).isEqualTo(0.0)
    }

    @Test
    fun `Given an empty string, When toDouble is called, Then return 0_0`() {
        val value = ""

        val result = value.toDouble(Locale.US)

        assertThat(result).isEqualTo(0.0)
    }

    @Test
    fun `Given a string in scientific notation, When toDouble is called, Then fallback and return correct Double`() {
        val value = "1.5e2"

        val result = value.toDouble(Locale.US)

        assertThat(result).isEqualTo(150.0)
    }

    @Test
    fun `Given a string with diacritics, When removeDiacritics is called, Then marks are removed`() {
        assertThat("Canción".removeDiacritics()).isEqualTo("Cancion")
        assertThat("Ñandú àéîöü".removeDiacritics()).isEqualTo("Nandu aeiou")
    }

    @Test
    fun `Given a string without diacritics, When removeDiacritics is called, Then it is unchanged`() {
        assertThat("Song".removeDiacritics()).isEqualTo("Song")
    }

    @Test
    fun `Given a string with symbols, When alphanumericOnly is called, Then only letters and digits remain`() {
        assertThat("Rock & Roll 80's".alphanumericOnly()).isEqualTo("RockRoll80s")
    }

    @Test
    fun `Given a string with no alphanumerics, When alphanumericOnly is called, Then return empty`() {
        assertThat("!? -_".alphanumericOnly()).isEmpty()
    }

    @Test
    fun `Given runs of whitespace, When collapseWhitespace is called, Then runs collapse and ends are trimmed`() {
        assertThat("  a \t b\n\nc  ".collapseWhitespace()).isEqualTo("a b c")
    }

    @Test
    fun `Given a blank string, When collapseWhitespace is called, Then return empty`() {
        assertThat("   ".collapseWhitespace()).isEmpty()
    }

    @Test
    fun `Given an empty string, When collapseWhitespace is called, Then return empty`() {
        assertThat("".collapseWhitespace()).isEmpty()
    }

    @Test
    fun `Given tabs and line breaks, When collapseWhitespace is called, Then each run becomes one space`() {
        assertThat("a\tb\nc\r\nd\t\n e".collapseWhitespace()).isEqualTo("a b c d e")
    }

    @Test
    fun `Given no-break spaces, When collapseWhitespace is called, Then they collapse and ends are trimmed`() {
        assertThat("\u00A0a\u00A0\u00A0b \u00A0 c\u00A0".collapseWhitespace()).isEqualTo("a b c")
    }

    @Test
    fun `Given leading and trailing whitespace, When collapseWhitespace is called, Then both ends are trimmed`() {
        assertThat("\n\t a b \t\n".collapseWhitespace()).isEqualTo("a b")
    }

    @Test
    fun `Given each Unicode whitespace, When collapseWhitespace is called, Then it becomes a space`() {
        val whitespaces = ('\u0009'..'\u000D') + ('\u2000'..'\u200A') +
            listOf(' ', '\u0085', '\u00A0', '\u1680', '\u2028', '\u2029', '\u202F', '\u205F', '\u3000')

        whitespaces.forEach { whitespace ->
            assertThat("a${whitespace}b".collapseWhitespace()).isEqualTo("a b")
        }
    }

    @Test
    fun `Given separators that are only trimmed, When collapseWhitespace is called, Then inner ones remain`() {
        listOf('\u001C', '\u001D', '\u001E', '\u001F', '\u180E').forEach { separator ->
            assertThat("${separator}a${separator}b$separator".collapseWhitespace()).isEqualTo("a${separator}b")
        }
    }

    @Test
    fun `Given a zero width space, When collapseWhitespace is called, Then it is not whitespace`() {
        assertThat("a\u200Bb".collapseWhitespace()).isEqualTo("a\u200Bb")
    }

    @Test
    fun `Given a lowercase country code, When toFlagEmoji is called, Then return the flag`() {
        assertThat("es".toFlagEmoji()).isEqualTo("🇪🇸")
    }

    @Test
    fun `Given a padded country code, When toFlagEmoji is called, Then it is trimmed and returns the flag`() {
        assertThat(" US ".toFlagEmoji()).isEqualTo("🇺🇸")
    }

    @Test
    fun `Given an invalid country code, When toFlagEmoji is called, Then return empty`() {
        assertThat("".toFlagEmoji()).isEmpty()
        assertThat("ESP".toFlagEmoji()).isEmpty()
        assertThat("1A".toFlagEmoji()).isEmpty()
    }

    @Test
    fun `Given a string with US grouping separator, When toDouble is called, Then return correct Double`() {
        val result = "1,234.5".toDouble(Locale.US)

        assertThat(result).isEqualTo(1234.5)
    }

    @Test
    fun `Given a decimal comma string, When toDouble is called with US locale, Then return 0_0`() {
        val result = "1,5".toDouble(Locale.US)

        assertThat(result).isEqualTo(0.0)
    }

    @Test
    fun `Given a string with trailing letters, When toDouble is called, Then return 0_0`() {
        val result = "12abc".toDouble(Locale.US)

        assertThat(result).isEqualTo(0.0)
    }

    @Test
    fun `Given a German grouped string, When toDouble is called with GERMANY locale, Then return correct Double`() {
        val result = "1.234,5".toDouble(Locale.GERMANY)

        assertThat(result).isEqualTo(1234.5)
    }

    @Test
    fun `Given a US decimal string, When toDouble is called with GERMANY locale, Then return correct Double`() {
        val result = "1.5".toDouble(Locale.GERMANY)

        assertThat(result).isEqualTo(1.5)
    }

    @Test
    fun `Given a lowercase word When capitalized Then first letter is uppercase`() {
        assertThat("españa".capitalized(Locale.ENGLISH)).isEqualTo("España")
    }

    @Test
    fun `Given an empty string When capitalized Then it stays empty`() {
        assertThat("".capitalized(Locale.ENGLISH)).isEmpty()
    }

    @Test
    fun `Given an already capitalized word When capitalized Then it is unchanged`() {
        assertThat("Madrid rocks".capitalized(Locale.ENGLISH)).isEqualTo("Madrid rocks")
    }

    @Test
    fun `Given a Turkish locale When capitalized istanbul Then uses dotted capital I`() {
        assertThat("istanbul".capitalized(Locale("tr"))).isEqualTo("İstanbul")
    }

    @Test
    fun `Given an ISO code When toDisplayCountry in English Then returns the country name`() {
        assertThat("ES".toDisplayCountry(Locale.ENGLISH)).isEqualTo("Spain")
    }

    @Test
    fun `Given a lowercase code When toDisplayCountry Then it still resolves`() {
        assertThat("es".toDisplayCountry(Locale.ENGLISH)).isEqualTo("Spain")
    }

    @Test
    fun `Given a code with spaces When toDisplayCountry Then input is trimmed`() {
        assertThat("  ES ".toDisplayCountry(Locale.ENGLISH)).isEqualTo("Spain")
    }

    @Test
    fun `Given a Spanish locale When toDisplayCountry GB Then returns the localized name`() {
        assertThat("GB".toDisplayCountry(Locale("es"))).isEqualTo("Reino Unido")
    }

    @Test
    fun `Given a blank string When toDisplayCountry Then returns null`() {
        assertThat("".toDisplayCountry(Locale.ENGLISH)).isNull()
        assertThat("   ".toDisplayCountry(Locale.ENGLISH)).isNull()
    }

    @Test
    fun `Given an invalid code When toDisplayCountry Then returns null`() {
        assertThat("ESPX".toDisplayCountry(Locale.ENGLISH)).isNull()
        assertThat("1A".toDisplayCountry(Locale.ENGLISH)).isNull()
    }

    @Test
    fun `Given a code without a platform name When toDisplayCountry Then returns null`() {
        assertThat("XZ".toDisplayCountry(Locale.ENGLISH)).isNull()
    }
}
