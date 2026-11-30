# Client Logging - Kermit

A sample Ktor project showing how to [log](https://ktor.io/docs/client-logging.html) HTTP calls using
[Kermit](https://github.com/touchlab/Kermit).
> This sample is a part of the [codeSnippets](../../README.md) Gradle project.

## Run

To run this sample, execute the following command from the `codeSnippets` directory:

```bash
./gradlew :client-logging-kermit:run
```

In the output, you'll see the request and response data:
```
Verbose: (HTTP Client) REQUEST: https://ktor.io/
METHOD: GET
COMMON HEADERS
-> Accept: */*
...
```
