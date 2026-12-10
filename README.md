# moli-browser

Selenide tests for a book reservation page in Moli.

## How to run tests

Use JDK 17+ and Moli 1.1.31. [Download Moli](https://github.com/lexmount/moli/releases/tag/v1.1.31)

Start Moli with screenshots enabled.

```sh
moli serve --lazy
```

Run the tests in a second terminal.

```sh
./gradlew test
```

Moli listens on `127.0.0.1:9222` by default. If you start it with `--port 19222`, pass its URL to Gradle.

```sh
MOLI_WEBDRIVER_URL=http://127.0.0.1:19222 ./gradlew test
```

The tests serve the page locally. One test expects the wrong title and checks the screenshot and page source saved in `build/reports/tests/`. [ReservationTest.java](src/test/java/org/selenide/examples/ReservationTest.java)
