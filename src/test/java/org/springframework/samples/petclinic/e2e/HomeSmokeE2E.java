package org.springframework.samples.petclinic.e2e;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test nhap kiem tra mo Chrome vao trang chu PetClinic.
 */
class HomeSmokeE2E {

	@Test
	void shouldOpenHomePageInChrome() {
		// --no-sandbox giup Chrome-for-Testing khong bi treo tren Windows
		ChromeOptions options = new ChromeOptions().addArguments("--no-sandbox");
		WebDriver driver = new ChromeDriver(options);
		try {
			driver.get("http://localhost:8080");
			WebElement heading = new WebDriverWait(driver, Duration.ofSeconds(10))
				.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("h2")));
			assertThat(driver.getTitle()).contains("PetClinic");
			assertThat(heading.getText()).isEqualTo("Welcome");
		}
		finally {
			driver.quit();
		}
	}

}
