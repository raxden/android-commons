# Network

`commons-network` has OkHttp interceptors, a factory that builds an `OkHttpClient`, and helpers that turn Retrofit responses into `Answer`.

Back to the [root README](../../README.md).

## Add it

```kotlin
dependencies {
    implementation(platform("com.raxdenstudios:commons-bom:<latest-version>"))
    implementation("com.raxdenstudios:commons-network")
}
```

The library exposes `commons-core`, OkHttp, the OkHttp logging interceptor, Retrofit, Retrofit Gson, Gson and the network response adapter as `api` dependencies.

## HttpClientFactory

`HttpClientFactory.create()` builds an `OkHttpClient`. `DefaultHttpClientFactory` takes optional interceptors, a cache and timeouts. A second `create(sslSocketFactory, x509TrustManager)` sets custom TLS, for example certificate pinning.

```kotlin
val factory: HttpClientFactory = DefaultHttpClientFactory(
    retryInterceptor = RetryInterceptor(maxRetries = 3),
    httpLoggingInterceptor = HttpLoggingInterceptor(),
    interceptors = listOf(AuthTokenInterceptor { tokenProvider.getToken() }),
    readTimeout = 20.seconds,
)
val client: OkHttpClient = factory.create()
```

Each call to `create()` builds a new client. Create it once and reuse it.

Application interceptors run in this order: `interceptors`, `retryInterceptor`, `httpLoggingInterceptor`, `cacheOfflineInterceptor`. Network interceptors run after them: `cacheNetworkInterceptor`, `cacheLoggerInterceptor`, then `networkInterceptors`. A `null` parameter is skipped.

Default timeouts: 35 seconds for read and write, 15 seconds for connect.

## Interceptors

They are in `com.raxdenstudios.commons.network.interceptor`.

| Interceptor | What it does |
|---|---|
| `AuthTokenInterceptor(tokenProvider)` | Adds `Authorization: Bearer <token>`. It adds nothing if the token is `null`. |
| `RetryInterceptor(...)` | Retries failed calls with a growing delay. |
| `CacheOfflineInterceptor(cacheControl, isNetworkAvailable)` | Uses stale cache when there is no network. |
| `CacheNetworkInterceptor(cacheControl)` | Sets `Cache-Control` on network responses. |
| `CacheLoggerInterceptor(printMessage)` | Prints if a response came from the network or the cache. |

### RetryInterceptor

```kotlin
RetryInterceptor(
    maxRetries = 3,          // total attempts, at least one
    initialDelayMs = 1000L,  // doubled after each failed attempt
    shouldRetry = { response -> response.code == 503 },
    retryNonIdempotent = false,
)
```

- By default it retries `408`, `429` and `5xx` responses, and `IOException`.
- By default it retries only `GET`, `HEAD`, `OPTIONS`, `PUT` and `DELETE`.
- The delay is capped at 60 seconds. A `Retry-After` header (in seconds) on `429` or `503` sets the delay.
- It stops when the call is cancelled.
- Shortcuts: `RetryInterceptor.default`, `withMaxRetries(n)` and `withDelay(ms)`.

### Cache interceptors

- `CacheOfflineInterceptor.default(isNetworkAvailable)` allows stale cache for 7 days. `withMaxStale(days, isNetworkAvailable)` sets the days.
- `CacheNetworkInterceptor.default` caches for 5 seconds. `withMaxAge(seconds)` sets the time.

## Retrofit responses to Answer

In `com.raxdenstudios.commons.network.ext`, `toAnswer(errorMessage)` returns `Answer<S, NetworkError<E>>`.

| Source | Result |
|---|---|
| `Response<S>`, 2xx or 3xx with a body | `Answer.Success(body)` |
| `Response<S>`, 4xx | `Failure(NetworkError.Client)` |
| `Response<S>`, 5xx | `Failure(NetworkError.Server)` |
| Success code with no body | `Failure(NetworkError.Unknown)` |
| `Response<Unit>` with 204 or 205 | `Answer.Success(Unit)` |
| `NetworkResponse<S, E>` | `Success`, `Server`, `Network` or `Unknown` as matches |

```kotlin
val answer: Answer<User, NetworkError<User>> = api.getUser(id).toAnswer(errorMessage = "Cannot load user")
```

## Removed in 2.0.0

These classes were removed. Write your own OkHttp `Interceptor` instead.

- `HeadersInterceptor`
- `ErrorResponseInterceptor`, `HttpException`, `UnauthorizedException`, `ForbiddenException`, `NotFoundException`, `ServerException`
- `NetworkMonitorInterceptor`, `NoNetworkException`
- `RequestTimingInterceptor`

## See also

- [Core](../core/README.md): `Answer` and `NetworkError`.
- [Android test](../android-test/README.md): `OkHttp3IdlingResource`.
