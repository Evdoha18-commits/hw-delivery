package tests;

import com.codeborne.selenide.SelenideElement;
import data.DataGenerator;
import data.DeliveryInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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

        // Чистим поле даты отдельно, потом вводим значение
        $("[data-test-id=date] input").clear();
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

        // Проверяем, что в уведомлении есть ПЕРВАЯ дата
        $("[data-test-id=success-notification]").shouldHave(text(info.getDate()));
        $("[data-test-id=success-notification] .notification__content").click();

        String newDate = DataGenerator.getNewDate();

        // Чистим поле даты отдельно, потом вводим новую
        $("[data-test-id=date] input").clear();
        $("[data-test-id=date] input").setValue(newDate);

        $("button[type='button']").click();

        SelenideElement replanButton = $("[data-test-id=replan-notification] .button__text");
        replanButton.shouldBe(visible).click();

        // Проверяем, что в уведомлении есть ВТОРАЯ (новая) дата
        $("[data-test-id=success-notification]").shouldHave(text(newDate));
    }
}