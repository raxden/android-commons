# Pagination

`commons-pagination` is the base of the pagination framework. `Pagination<T>` keeps the loaded pages and the state, and maps each request to a `PageResult`. It does not load anything itself. Use [Pagination Coroutines](../pagination-co/README.md) to run requests.

Back to the [root README](../../README.md).

## Add it

```kotlin
dependencies {
    implementation(platform("com.raxdenstudios:commons-bom:<latest-version>"))
    implementation("com.raxdenstudios:commons-pagination")
    implementation("com.raxdenstudios:commons-pagination-co") // the class you create
}
```

## Config

`Pagination.Config` has three values.

| Value | Meaning | Default |
|---|---|---|
| `initialPage` | The first `Page`. | `Page(0)` |
| `pageSize` | A `PageSize`. It must be greater than 0. | `PageSize(10)` |
| `prefetchDistance` | How many items before the end of the list a new page loads. | `2` |

`Pagination.Config.default` uses these defaults. `Pagination` also has an optional `logger` that receives the prefetch decisions.

```kotlin
val config = Pagination.Config(
    initialPage = Page(0),
    pageSize = PageSize(20),
    prefetchDistance = 5,
)
```

## Models

They are in `com.raxdenstudios.commons.pagination.model`.

| Model | What it is |
|---|---|
| `Page(value)` | A page number. |
| `PageSize(value)` | The number of items per page. |
| `PageIndex(value)` | The index of an item in the list. `PageIndex.first` is index 0. |
| `PageList(items, page)` | The items of one page. It has `totalItems` and `map { }`. |
| `PageResult` | The result sent to your callback. See below. |

## PageResult

| Case | Meaning |
|---|---|
| `Loading` | A request started. |
| `Content(items)` | All items loaded so far, ordered by page. |
| `Error(throwable)` | The request failed. The next `requestPage` can try again. |
| `NoResults` | The first page has no items. |
| `NoMoreResults` | The last page had fewer items than `PageSize`. |

## Shared methods

These methods are on `Pagination<T>`.

| Method | What it does |
|---|---|
| `getCurrentPage()` | The current `Page`. |
| `getItemsByPage(page)` | The items loaded for a page. |
| `clear()` | Clears the loaded pages and the state. Use it on pull-to-refresh. It does not cancel a running request. |

## Removed in 6.0.0

`LinearLayoutManager.toPageIndex()`, `LazyListState.toPageIndex()` and `LazyGridState.toPageIndex()` were removed. Compute the last visible item index and wrap it in `PageIndex`. See the examples in [Pagination Coroutines](../pagination-co/README.md).

## See also

- [Pagination Coroutines](../pagination-co/README.md)
- [Coroutines](../coroutines/README.md)
