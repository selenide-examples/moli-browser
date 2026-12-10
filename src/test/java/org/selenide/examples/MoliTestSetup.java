package org.selenide.examples;

import com.codeborne.selenide.SelenideConfig;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.openqa.selenium.HasCapabilities;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.Map;

import static com.codeborne.selenide.Selenide.closeWebDriver;
import static com.codeborne.selenide.Selenide.open;
import static com.codeborne.selenide.WebDriverRunner.getWebDriver;
import static java.util.Objects.requireNonNull;
import static org.assertj.core.api.Assertions.assertThat;

class MoliTestSetup implements BeforeAllCallback, BeforeEachCallback, AfterEachCallback, AfterAllCallback {
  private static final String WEBDRIVER_URL = System.getenv().getOrDefault("MOLI_WEBDRIVER_URL", "http://127.0.0.1:9222");
  private HttpServer pages;

  @Override
  public void beforeAll(ExtensionContext context) throws IOException {
    byte[] page;
    try (var resource = requireNonNull(MoliTestSetup.class.getResourceAsStream("/reservation.html"), "Missing reservation.html")) {
      page = resource.readAllBytes();
    }

    pages = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    pages.createContext("/", exchange -> {
      try (exchange) {
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(200, page.length);
        exchange.getResponseBody().write(page);
      }
    });
    pages.start();
  }

  @Override
  public void beforeEach(ExtensionContext context) {
    SelenideConfig config = new SelenideConfig()
      .remote(WEBDRIVER_URL)
      .browser(RemoteWebDriver.class.getName())
      .browserCapabilities(new MutableCapabilities(Map.of("browserName", "moli", "webSocketUrl", true)))
      .baseUrl("http://127.0.0.1:" + pages.getAddress().getPort());

    open("/", config);
    assertThat(((HasCapabilities) getWebDriver()).getCapabilities().getBrowserName()).isEqualTo("moli");
  }

  @Override
  public void afterEach(ExtensionContext context) {
    closeWebDriver();
  }

  @Override
  public void afterAll(ExtensionContext context) {
    if (pages != null) {
      pages.stop(0);
    }
  }
}
