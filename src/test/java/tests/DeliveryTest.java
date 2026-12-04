package tests;

import com.codeborne.selenide.SelenideElement;
import data.DataGenerator;
import data.DeliveryInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Condition.appear;
import static com.codeborne.selenide.Configuration.timeout;
import static com.codeborne.selenide.Selenide.*;

public class DeliveryTest {

    @BeforeEach
    void setup() {
        timeout = 10000;
        open("http://localhost:9999");
    }

    private void fillForm(DeliveryInfo info) {
        // Город — это dropdown, нужно кликнуть, ввести и выбрать
        $("[data-test-id=city] input").click();
        $("[data-test-id=city] input").setValue(info.getCity());
        // Ждём появления списка и кликаем по первому совпадению
        $$(".menu-item").first().click();

        $("[data-test-id=date] input").click();
        $("[data-test-id=date] input").setValue(info.getDate());

        $("[data-test-id=name] input").setValue(info.getName());
        $("[data-test-id=phone] input").setValue(info.getPhone());
        $("[data-test-id=agreement]").click();
        $("button[type='button']").shouldBe(visible).click();
    }

    @Test
    void shouldOfferToReplanWhenDateChanged() {
        DeliveryInfo info = DataGenerator.getDeliveryInfo();
        fillForm(info);

        // Ждём появления уведомления
        $("[data-test-id=success-notification]").should(appear);
        $("[data-test-id=success-notification] .notification__content").click();

        String newDate = DataGenerator.getNewDate();
        $("[data-test-id=date] input").click();
        $("[data-test-id=date] input").doubleClick().setValue(newDate);
        $("button[type='button']").shouldBe(visible).click();

        SelenideElement replanButton = $("[data-test-id=replan-notification] .button__text");
        replanButton.shouldBe(visible).click();

        $("[data-test-id=success-notification]").should(appear);
    }
}