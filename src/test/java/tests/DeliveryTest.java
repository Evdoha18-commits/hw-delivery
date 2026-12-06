package tests;

import com.codeborne.selenide.SelenideElement;
import data.DataGenerator;
import data.DeliveryInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Keys;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.*;

public class DeliveryTest {

    @BeforeEach
    void setup() {
        open("http://localhost:9999");
    }

    private void fillForm(DeliveryInfo info) {
        $("[data-test-id=city] input").setValue(info.getCity());

        $("[data-test-id=date] input")
                .press(Keys.chord(Keys.SHIFT, Keys.HOME), Keys.BACK_SPACE)
                .setValue(info.getDate());

        $("[data-test-id=name] input").setValue(info.getName());
        $("[data-test-id=phone] input").setValue(info.getPhone());
        $("[data-test-id=agreement]").click();

        // Кнопка "Запланировать" — селектор спроектирован в DevTools:
        // у кнопки нет data-test-id, поэтому матчим по уникальному тексту
        $("button").filter(text("Запланировать")).click();
    }

    @Test
    void shouldOfferToReplanWhenDateChanged() {
        DeliveryInfo info = DataGenerator.getDeliveryInfo();
        fillForm(info);

        $("[data-test-id=success-notification]").shouldBe(visible)
                .shouldHave(text("Встреча успешно запланирована на " + info.getDate()));
        $("[data-test-id=success-notification] .notification__content").click();

        String newDate = DataGenerator.getNewDate();

        $("[data-test-id=date] input")
                .press(Keys.chord(Keys.SHIFT, Keys.HOME), Keys.BACK_SPACE)
                .setValue(newDate);

        // Тот же селектор кнопки
        $("button").filter(text("Запланировать")).click();

        SelenideElement replanButton = $("[data-test-id=replan-notification] .button__text");
        replanButton.shouldBe(visible).click();

        $("[data-test-id=success-notification]").shouldBe(visible)
                .shouldHave(text("Встреча успешно запланирована на " + newDate));
    }
}