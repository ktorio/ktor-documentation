# Client Logging - Body filter

A sample Ktor project showing how to use a custom body filter to control which request and response bodies the
client [Logging](https://ktor.io/docs/client-logging.html) plugin writes to the log.
> This sample is a part of the [codeSnippets](../../README.md) Gradle project.

## Running

To run this sample, execute the following command in a repository's root directory:

```bash
./gradlew :client-logging-body-filter:run
```

In the output, you'll see that the `text/plain` response body is logged, while the `image/png` response body is
omitted:
```
HttpClient: <-- 200 OK https://ktor.io/robots.txt (141ms)
...
User-agent: *
Allow: /
...
<-- END HTTP (141ms, 82-byte body)
...
HttpClient: <-- 200 OK https://resources.jetbrains.com/storage/products/company/brand/logos/Ktor_icon.png (41ms)
...
<-- END HTTP (68ms, unsupported body omitted)
```
