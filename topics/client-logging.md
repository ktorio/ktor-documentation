[//]: # (title: Logging in Ktor Client)

<show-structure for="chapter" depth="2"/>
<primary-label ref="client-plugin"/>

<tldr>
<p>
<b>Required dependencies</b>: <code>io.ktor:ktor-client-logging</code>
</p>
<p>
    <b>Code examples</b>:
    <a href="https://github.com/ktorio/ktor-documentation/tree/main/codeSnippets/snippets/client-logging">client-logging</a>,
    <a href="https://github.com/ktorio/ktor-documentation/tree/main/codeSnippets/snippets/client-logging-body-filter">client-logging-body-filter</a>
    <a href="https://github.com/ktorio/ktor-documentation/tree/main/codeSnippets/snippets/client-logging-kermit">client-logging-kermit</a>
</p>
</tldr>

Logging is a way to keep track of what your program is doing and diagnose problems by recording important events,
errors, or informational messages.

Ktor provides the capability to log HTTP calls using
the [Logging](https://api.ktor.io/ktor-client-logging/io.ktor.client.plugins.logging/-logging)
plugin. The plugin writes its output to a [logger](#choose_logger), which you can choose depending on your target
platform or replace with your own implementation.

> On the server, Ktor provides the [Logging](server-logging.md) plugin for application logging and
> the [CallLogging](server-call-logging.md) plugin for logging client requests.

## Add dependencies {id="add_dependencies"}

To use the `Logging` plugin, include the following artifact in your build script:

  <var name="artifact_name" value="ktor-client-logging"/>
  <var name="ktor_version_catalog_name" value="ktorLibs.client.logging"/>
  <include from="lib.topic" element-id="add_ktor_artifact"/>
  <include from="lib.topic" element-id="add_ktor_client_artifact_tip"/>

Depending on your target platform and the [logger](#choose_logger) you use, you might also need a logging
implementation, as described below.

### JVM {id="jvm"}

<snippet id="jvm-logging">
  <p>
    On <a href="client-engines.md" anchor="jvm">JVM</a>, Ktor uses the Simple Logging Facade for Java
    (<a href="https://www.slf4j.org/">SLF4J</a>) as an
    abstraction layer for logging. SLF4J decouples the logging API from the underlying logging implementation,
    allowing you to integrate the logging framework that best suits your application's requirements.
    Common choices include <a href="https://logback.qos.ch/">Logback</a> or
    <a href="https://logging.apache.org/log4j">Log4j</a>. If no framework is provided, SLF4J will default to a
    no-operation (NOP) implementation, which essentially disables
    logging.
  </p>

  <p>
    If you use the default logger, include an artifact with an SLF4J implementation, such
    as <a href="https://logback.qos.ch/">Logback</a>, to see the log output:
  </p>
  <var name="group_id" value="ch.qos.logback"/>
  <var name="artifact_name" value="logback-classic"/>
  <var name="version" value="logback_version"/>
  <include from="lib.topic" element-id="add_artifact"/>
</snippet>

### Android, Native, JavaScript, and Wasm {id="other_platforms"}

No additional dependencies are required. On Android, use the [`Logger.ANDROID`](#choose_logger) logger to write
messages to Logcat. On Native, JavaScript, and Wasm targets, the default logger prints messages to the standard output.

## Install Logging {id="install_plugin"}

To install `Logging`, pass it to the `install` function inside
a [client configuration block](client-create-and-configure.md#configure-client):

```kotlin
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.logging.*
//...
val client = HttpClient(CIO) {
    install(Logging)
}
```

## Configure Logging {id="configure_plugin"}

The `Logging` plugin configuration is provided by
the [`LoggingConfig`](https://api.ktor.io/ktor-client-logging/io.ktor.client.plugins.logging/-logging-config) class,
which includes the following properties and functions:

`logger`
: Specifies the [`Logger`](#choose_logger) instance that receives log messages. Defaults to `Logger.DEFAULT`.

`level`
: Specifies how much information is logged. Defaults to `LogLevel.HEADERS`. The available levels are:
  *  `LogLevel.NONE` disables logging.
  * `LogLevel.INFO` logs the request method and URL, and the response status.
  * `LogLevel.HEADERS` logs `INFO` data and request and response headers.
  * `LogLevel.BODY` logs `INFO` data and request and response bodies.
  * `LogLevel.ALL` logs everything above.

`format`
: Specifies the output format. `LoggingFormat.Default` uses the Ktor format, and `LoggingFormat.OkHttp` uses
the format of the [OkHttp logging interceptor](https://github.com/square/okhttp/tree/master/okhttp-logging-interceptor), which might be
more familiar if you are migrating from OkHttp. The OkHttp format is required for `bodyFilter` to take effect.

`filter()`
: Logs only requests that match the specified predicate. In the example
below, only requests made to `ktor.io` get into the log.

`sanitizeHeader()`
: Replaces the values of sensitive headers with a placeholder to avoid exposing them in the logs. The default
placeholder is `***`. In the example below, the `Authorization` header value is sanitized.

`bodyFilter`
: Specifies a [`LogBodyFilter`](https://api.ktor.io/ktor-client-logging/io.ktor.client.plugins.logging/-log-body-filter/)
that decides how request and response bodies appear in the log when body logging is enabled. You can use it, for
example, to truncate large bodies or hide sensitive data. The filter is applied only when `format` is set to
`LoggingFormat.OkHttp`. For more details, see [](#body_filter).

The example below shows a sample configuration:

```kotlin
```
{src="snippets/client-logging/src/main/kotlin/com/example/Application.kt"}

> For the full example,
> see [client-logging](https://github.com/ktorio/ktor-documentation/tree/main/codeSnippets/snippets/client-logging).
>
{style="tip"}

### Choose a logger {id="choose_logger"}

Ktor provides the following built-in loggers:

| Logger           | Description                                                                                                                                                                                  |
|------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `Logger.DEFAULT` | The default logger. On JVM, it delegates to [SLF4J](#jvm) and logs messages at the `INFO` level. On other platforms, it behaves like `Logger.SIMPLE`.                                         |
| `Logger.SIMPLE`  | Prints messages to the standard output using `println()`.                                                                                                                                    |
| `Logger.ANDROID` | Available on JVM. On Android, it writes messages to Logcat if no SLF4J implementation is found, and to SLF4J otherwise. It also splits messages that exceed Android's maximum log entry length. |
| `Logger.EMPTY`   | Discards all messages. This is useful in tests.                                                                                                                                              |

For example, to log HTTP calls to Logcat on Android, set the `logger` property as follows:

```kotlin
install(Logging) {
    logger = Logger.ANDROID
}
```

### Use a custom logger {id="custom_logger"}

To route Ktor's log messages to another logging library, create a `Logger` instance and override the `log()`
function. This is useful in [multiplatform projects](client-create-multiplatform-application.md), where you can use a
single multiplatform logging library across all targets.

The example below shows how to use the [Kermit](https://github.com/touchlab/Kermit) multiplatform logging library to
log HTTP calls. Because both Ktor and Kermit define a `Logger` type, the Kermit logger is imported with an alias:

```kotlin
```

{src="snippets/client-logging-kermit/src/main/kotlin/com/example/Application.kt" include-lines="3,10-27"}

> For the full example,
> see [client-logging-kermit](https://github.com/ktorio/ktor-documentation/tree/main/codeSnippets/snippets/client-logging-kermit).
>
{style="tip"}

### Filter logged bodies {id="body_filter"}

When body logging is enabled, you can control which request and response bodies are logged and how they appear in
the log by providing a custom `bodyFilter`. This is useful, for example, to skip binary content, truncate large
payloads, or redact sensitive data.

> The `bodyFilter` property takes effect only when `format` is set to
> `LoggingFormat.OkHttp`. With the default `LoggingFormat.Default` format, the filter is ignored and bodies are
> logged as text without filtering, including binary content.
>
{style="note"}

To create a filter, implement one of the following interfaces:

* [`LogBodyFilter`](https://api.ktor.io/ktor-client-logging/io.ktor.client.plugins.logging/-log-body-filter/), to
  handle request and response bodies separately in the `filterRequest()` and `filterResponse()` functions. Both
  functions also receive the request URL.
* [`CommonLogBodyFilter`](https://api.ktor.io/ktor-client-logging/io.ktor.client.plugins.logging/-common-log-body-filter/),
  to apply the same logic to both requests and responses. This is a functional interface, so you can create it with
  a lambda that receives the content length, content type, headers, and the body as a `ByteReadChannel`.

The filter returns a [`BodyFilterResult`](https://api.ktor.io/ktor-client-logging/io.ktor.client.plugins.logging/-body-filter-result/)
that defines what is written to the log:

`BodyFilterResult.BufferContent`
: Logs the content of the provided buffer, decoded with the specified charset. To log a modified version of
the body, such as a truncated or redacted one, pass a buffer with the modified content.

`BodyFilterResult.Skip`
: Omits the body from the log. The optional reason and byte size are included in the log line, for example,
`<-- END HTTP (68ms, unsupported body omitted)`.

`BodyFilterResult.Empty`
: Logs the body as empty, for example, `<-- END HTTP (68ms, 0-byte body)`.

The example below logs only bodies with the `text/*` content type and omits all other bodies:

```kotlin
```
{src="snippets/client-logging-body-filter/src/main/kotlin/com/example/Application.kt" include-lines="13-23"}

> For the full example,
> see [client-logging-body-filter](https://github.com/ktorio/ktor-documentation/tree/main/codeSnippets/snippets/client-logging-body-filter).
>
{style="tip"}