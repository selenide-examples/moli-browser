package org.selenide.examples;

import com.codeborne.selenide.ex.ElementShould;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.net.URI;
import java.nio.file.Path;

import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Selenide.$;
import static java.nio.charset.StandardCharsets.UTF_8;
import static java.time.Duration.ofMillis;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

@ExtendWith(MoliTestSetup.class)
class ReservationTest {
  private static final String BOOK_TITLE = "Moon Atlas";
  private static final String RESERVED_STATUS = "Reserved: " + BOOK_TITLE;

  @Test
  void reservesBook() {
    $("#status").shouldHave(exactText("No reservations"));
    $("#book").setValue(BOOK_TITLE);
    $("#reserve").click();
    $("#status").shouldHave(exactText(RESERVED_STATUS));
  }

  @Test
  void reportsTitleMismatch() {
    $("#book").setValue(BOOK_TITLE);
    $("#reserve").click();
    var status = $("#status").shouldHave(exactText(RESERVED_STATUS));

    String wrongStatus = "Reserved: Sea Atlas";
    ElementShould failure = catchThrowableOfType(ElementShould.class,
      () -> status.shouldHave(exactText(wrongStatus), ofMillis(400)));

    assertThat(failure)
      .hasMessageContaining(wrongStatus)
      .hasMessageContaining("Actual value: text=\"" + RESERVED_STATUS + "\"");

    var screenshot = failure.getScreenshot();
    String image = screenshot.getImage();
    String source = screenshot.getSource();
    assertThat(image).as("failure screenshot").isNotBlank();
    assertThat(source).as("failure page source").isNotBlank();
    assertThat(Path.of(URI.create(image))).isRegularFile().isNotEmptyFile();
    assertThat(Path.of(URI.create(source))).isRegularFile().content(UTF_8).contains(RESERVED_STATUS);
  }
}
