# Time

`commons-time` has `java.time` extensions to convert epoch values, parse dates and format time. It needs no setup.

Back to the [root README](../../README.md).

## Add it

```kotlin
dependencies {
    implementation(platform("com.raxdenstudios:commons-bom:<latest-version>"))
    implementation("com.raxdenstudios:commons-time")
}
```

The functions are in `com.raxdenstudios.commons.time.ext`.

## Epoch conversion

| Function | Result |
|---|---|
| `LocalDate.toMilliseconds(timeZone)` | Start of the day, in epoch milliseconds. |
| `LocalDate.toSeconds(timeZone)` | Start of the day, in epoch seconds. |
| `LocalDateTime.toMilliseconds(timeZone)` | The date-time, in epoch milliseconds. |
| `LocalDateTime.toSeconds(timeZone)` | The date-time, in epoch seconds. |
| `Long.toLocalDate(timeZone)` | Epoch milliseconds to `LocalDate`. |
| `Long.toLocalDateTime(timeZone)` | Epoch milliseconds to `LocalDateTime`. |

The default time zone is `TimeZone.getDefault()`.

## Parsing

`String.toLocalDate(vararg patterns: String)` tries each pattern in order. It returns the first match, or `null`. It never throws. The parser is strict, so `"31/02/2024"` returns `null`.

`String.toLocalDate(vararg formatters: DateTimeFormatter)` does the same with ready-made formatters.

## Formatting

| Function | Example |
|---|---|
| `LocalDateTime.toHourMinutes()` | `"09:05"` |
| `LocalTime.toShortText(locale)` | `"9:05 AM"` in en-US |
| `DayOfWeek.shortName(locale)` | `"Mon"` |
| `DayOfWeek.narrowName(locale)` | `"M"` |
| `Duration.toClockText(padMinutes = true)` | `"01:35"` |

`Duration` here is `kotlin.time.Duration`. `toClockText` shows `mm:ss` below one hour and `h:mm:ss` from one hour. Negative values show as `00:00`. Digits are always ASCII.

```kotlin
LocalDateTime.of(2024, 3, 15, 9, 5).toHourMinutes()   // "09:05"
"15/03/2024".toLocalDate("dd/MM/yyyy")                // 2024-03-15
95.seconds.toClockText(padMinutes = false)            // "1:35"
(1.hours + 2.minutes + 3.seconds).toClockText()       // "1:02:03"
```

## Removed in 2.0.0

| Removed | Use instead |
|---|---|
| `LocalDate.isToday()` | Compare with `LocalDate.now()`. |
| `LocalDate.toFormat()`, `LocalDateTime.toFormat()` | `format` with `DateTimeFormatter.ofPattern`. |
| `LocalDate.toLocalizedString()` | `format` with `DateTimeFormatter.ofLocalizedDate`. |

## See also

- [Core](../core/README.md): string and number helpers.
- [Coroutines test](../coroutines-test/README.md): clocks for tests.
