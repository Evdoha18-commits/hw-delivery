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

        // Чистим поле 
        $("[data-test-id=date] input").sendKeys(Keys.chord(Keys.CONTROL, "a"), "");
        $("[data-test-id=date] input").setValue(info.getDate());

        $("[data-test-id=name] input").setValue(info.getName());
        $("[data-test-id=phone] input").setValue(info.getPhone());
        $("[data-test-id=agreement]").click();
        $("button[type='button']").click();
    }

    @Test
    void shouldOfferToReplanWhenDateChanged() {
        DeliveryInfo info = DataGenerator.getDeliveryInfo();
        fillForm(info);

        // Проверяем ПОЛНОЕ сообщение с датой, а не просто дату
        $("[data-test-id=success-notification]").shouldBe(visible)
                .shouldHave(text("Встреча успешно запланирована на " + info.getDate()));
        $("[data-test-id=success-notification] .notification__content").click();

        String newDate = DataGenerator.getNewDate();

        // Чистим поле даты так же — клавиатурой
        $("[data-test-id=date] input").sendKeys(Keys.chord(Keys.CONTROL, "a"), "");
        $("[data-test-id=date] input").setValue(newDate);
        $("button[type='button']").click();

        SelenideElement replanButton = $("[data-test-id=replan-notification] .button__text");
        replanButton.shouldBe(visible).click();

        // И здесь — полное сообщение с НОВОЙ датой
        $("[data-test-id=success-notification]").shouldBe(visible)
                .shouldHave(text("Встреча успешно запланирована на " + newDate));
    }
}