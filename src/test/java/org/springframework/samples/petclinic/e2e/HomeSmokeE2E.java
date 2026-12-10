package org.springframework.samples.petclinic.e2e;

import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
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
 * Smoke E2E test verifying Chrome opens the PetClinic home page at
 * {@code http://localhost:8080}.
 */
class HomeSmokeE2E {

	private static final String BASE_URL = System.getProperty("petclinic.baseUrl", "http://localhost:8080");

	private WebDriver driver;

	@BeforeEach
	void setUp() {
		ChromeOptions options = new ChromeOptions();
		options.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--window-size=1280,800");
		if (Boolean.getBoolean("headless")) {
			options.addArguments("--headless=new");
		}
		driver = new ChromeDriver(options);
		driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(20));
	}

	@AfterEach
	void tearDown() {
		if (driver != null) {
			driver.quit();
		}
	}

	@Test
	void shouldOpenHomePageInChrome() {
		driver.get(BASE_URL);

		WebElement heading = new WebDriverWait(driver, Duration.ofSeconds(10))
			.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("h2")));

		assertThat(driver.getTitle()).contains("PetClinic");
		assertThat(heading.getText()).isEqualTo("Welcome");
	}

}
