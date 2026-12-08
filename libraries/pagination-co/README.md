# Pagination Coroutines

`commons-pagination-co` has `CoPagination<T>`. It is the class you create to paginate a list. It runs each page request in a `CoroutineScope` and reports progress as `PageResult` values.

Back to the [root README](../../README.md).

## Add it

```kotlin
dependencies {
    implementation(platform("com.raxdenstudios:commons-bom:<latest-version>"))
    implementation("com.raxdenstudios:commons-pagination-co")
}
```

The library exposes `commons-pagination` and `commons-coroutines` as `api` dependencies.

## Create it

```kotlin
val pagination = CoPagination<Item>(
    config = Pagination.Config.default,
    coroutineScope = viewModelScope,
)
```

## Use it

`pageRequest` loads one page. `pageResponse` receives each `PageResult`.

```kotlin
class ItemsViewModel(private val repository: ItemsRepository) : ViewModel() {

    private val pagination = CoPagination<Item>(coroutineScope = viewModelScope)

    fun onFirstLoad() {
        pagination.requestFirstPage(pageRequest = ::loadPage, pageResponse = ::onPageResult)
    }

    fun onScrolled(lastVisibleIndex: Int) {
        pagination.requestPage(
            pageIndex = PageIndex(lastVisibleIndex),
            pageRequest = ::loadPage,
            pageResponse = ::onPageResult,
        )
    }

    fun onRefresh() {
        pagination.cancelCurrentRequest()
        pagination.clear()
        onFirstLoad()
    }

    private suspend fun loadPage(page: Page, pageSize: PageSize): PageList<Item> =
        PageList(items = repository.getItems(page.value, pageSize.value), page = page)

    private fun onPageResult(result: PageResult<Item>) {
        when (result) {
            PageResult.Loading -> showLoading()
            is PageResult.Content -> showItems(result.items)
            is PageResult.Error -> showError(result.throwable)
            PageResult.NoResults -> showEmpty()
            PageResult.NoMoreResults -> Unit
        }
    }
}
```

## Methods

| Method | What it does |
|---|---|
| `requestFirstPage(pageRequest, pageResponse)` | Same as `requestPage(PageIndex.first, ...)`. |
| `requestPage(pageIndex, pageRequest, pageResponse)` | Takes the index of the last visible item. It loads a page only when the end of the loaded list is within `prefetchDistance`. It does nothing while a request is loading. |
| `requestPreviousPage(pageRequest, pageResponse)` | Loads the page before the current one. It cancels the running request. It does nothing on the initial page. |
| `cancelCurrentRequest()` | Cancels the running request, so the next request is not ignored. |
| `clear()` | Clears loaded pages and state. Call `cancelCurrentRequest()` first. |

There is no `requestNextPage`. Call `requestPage` on every scroll change with the index of the last visible item. `CoPagination` decides when a new page is needed.

## Index of the last visible item

Compose `LazyColumn`:

```kotlin
val lazyListState = rememberLazyListState()

LaunchedEffect(lazyListState) {
    snapshotFlow {
        (lazyListState.firstVisibleItemIndex + lazyListState.layoutInfo.visibleItemsInfo.size - 1)
            .coerceAtLeast(0)
    }.collect { lastVisibleIndex -> viewModel.onScrolled(lastVisibleIndex) }
}
```

`RecyclerView`:

```kotlin
recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
    override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
        val manager = recyclerView.layoutManager as LinearLayoutManager
        val lastVisibleIndex = (manager.findFirstVisibleItemPosition() + manager.childCount - 1)
            .coerceAtLeast(0)
        viewModel.onScrolled(lastVisibleIndex)
    }
})
```

## See also

- [Pagination](../pagination/README.md): config, models and `PageResult`.
- [Coroutines](../coroutines/README.md)
