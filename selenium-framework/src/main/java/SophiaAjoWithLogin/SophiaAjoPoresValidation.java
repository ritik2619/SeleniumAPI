package SophiaAjoWithLogin;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.annotations.Test;

import java.io.File;
import java.io.IOException;
import java.net.URLDecoder;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Test
public class SophiaAjoPoresValidation {
	private WebDriver driver;
	String extractedValue;
	String productName;
	String price;
	String BulletPoint; 
	String SelectedcommitmentType;

	public void loginWithUserInput(String emailID) {

		try {

			WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

			driver.get("https://www.stage.adobe.com/");
			WebElement closeButton = wait
					.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[@class='dialog-close']")));
			closeButton.click();

			WebElement signInButton = wait
					.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(text(),'Sign in')]")));
			signInButton.click();

			Thread.sleep(3000);
			WebElement emailInput = driver.findElement(By.xpath("//input[@name=\"username\"]"));
			emailInput.sendKeys(emailID);

			WebElement continueButton = wait
					.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[@type='submit']")));
			continueButton.click();

			Thread.sleep(2000);
			WebElement passwordField = wait
					.until(ExpectedConditions.elementToBeClickable(By.xpath("//input[@type='password']")));
			passwordField.sendKeys("P@ssw0rd1");

			WebElement submitButton = wait
					.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[@type='submit']")));
			submitButton.click();

			Thread.sleep(9000);
			driver.switchTo().newWindow(WindowType.TAB);

			System.out.println("Login successful for: " + emailID);

		} catch (Exception e) {
			System.out.println("Login failed for: " + emailID + " - " + e.getMessage());
		}
	}
 
////////////////////////////////////////////
	@Test
	public void runCombinedFlow() {
		String inputFilePath = "results/InputSheet_SophiaAjoPoresValidation.xlsx";
		try {
			List<Map<String, String>> testCases = ExcelUtilsPage.getTestCasesFromExcel(inputFilePath);
			int row = 1;

			for (Map<String, String> testCase : testCases) {
				String emailID = testCase.get("EmailID");
				String executeFlag = testCase.get("Execute");

				// if (!"Y".equalsIgnoreCase(executeFlag)) continue;

				try {
					// Initialize WebDriver
					System.setProperty("webdriver.chrome.driver", "drivers\\chromedriver.exe");
					driver = new ChromeDriver();
					driver.manage().window().maximize();

					// Login
					loginWithUserInput(emailID);

					// Run paywall test
					 runTestForSingleCase(testCase, row++);

				} catch (Exception e) {
					System.out.println("Error in test case: " + e.getMessage());
				} finally {
					if (driver != null) {
						driver.quit();
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
///////////////////////////////////////////////////

	public void runTestForSingleCase(Map<String, String> testCase, int row) {
		try {
			String Country = testCase.get("Country");
			String family = testCase.get("Family Name");
			String pcid = testCase.get("Paywall_ID");
			String cli = testCase.get("Client_ID");

			String userChoice = "Sophia_Ajo"; // or "Sophia", "Ajo", "Sophia_Ajo"
			String sophiaEnv = "stage"; // stage/prod
			String ajoEnv = "stage"; // stage/prod

			WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
			JavascriptExecutor js = (JavascriptExecutor) driver;

			String sophiaBaseDomain = sophiaEnv.equalsIgnoreCase("prod") ? "https://commerce.adobe.com"
					: "https://commerce-stg.adobe.com";
			String ajoBaseDomain = ajoEnv.equalsIgnoreCase("prod") ? "https://commerce.adobe.com"
					: "https://commerce-stg.adobe.com";

			String sophiaUrl = sophiaBaseDomain + "/mini-apps/paywall?co=" + Country + "&lang=en&of=" + family
					+ "&pcid=" + pcid + "&cli=" + cli + "&ctx=if";
			String ajoUrl = ajoBaseDomain + "/mini-apps/paywall?co=" + Country + "&lang=en&of=" + family + "&pcid="
					+ pcid + "&cli=" + cli
					+ "&ctx=if&svar=use_ajo&af=uc_sophia_debug,gql_disable_sophia_personalized_content";

			ExcelUtilsPage excel = new ExcelUtilsPage("Paywall Data");

			driver.get(userChoice.contains("Sophia") ? sophiaUrl : ajoUrl);
			wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input[type='radio']")));
			List<WebElement> radioButtons = driver.findElements(By.cssSelector("input[type='radio']"));

			for (int i = 0; i < radioButtons.size(); i++) {
				try {
					// Sophia block
					String SophiaPaywall_SS = "", SophiaOfferID = "", SophiaProductName = "", SophiaPrice = "",
							SophiaChkOut_SS = "", SophiaBulletPoint = "", SophiaCommitmentType = "",
							SophiaSelectedcommitmentType = "";
					String AjoPaywall_SS = "", AjoOfferID = "", AjoProductName = "", AjoPrice = "", AjoChkOut_SS = "",
							AjoBulletPoint = "", AjoCommitmentType = "", AjoSelectedcommitmentType = "";

					if (userChoice.contains("Sophia")) {
						driver.get(sophiaUrl);
						wait.until(
								ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input[type='radio']")));
						radioButtons = driver.findElements(By.cssSelector("input[type='radio']"));
						WebElement radio = radioButtons.get(i);
						js.executeScript("arguments[0].scrollIntoView(true);", radio);
						radio.click();

						SophiaCommitmentType = getRadioLabel(radio);
						SophiaPaywall_SS = "results/screen2_" + row + "_sophia.png";
						takeScreenshot(SophiaPaywall_SS);

						FetchBulletPoint();
						SophiaBulletPoint = BulletPoint;

						subscribeBtn();
						Thread.sleep(1000);
						getOfferIDfromUrl();
						SophiaOfferID = extractedValue;

						SelectedcommitmentType();
						SophiaSelectedcommitmentType = SelectedcommitmentType;

						ProductPriceName();
						SophiaProductName = productName;
						SophiaPrice = price;

						SophiaChkOut_SS = "results/screen_" + row + "_sophia.png";
						takeScreenshot(SophiaChkOut_SS);
					}

					// Ajo block
					if (userChoice.contains("Ajo")) {
						driver.get(ajoUrl);
						wait.until(
								ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input[type='radio']")));
						List<WebElement> ajoRadioButtons = driver.findElements(By.cssSelector("input[type='radio']"));
						WebElement ajoRadio = ajoRadioButtons.get(i);
						js.executeScript("arguments[0].scrollIntoView(true);", ajoRadio);
						ajoRadio.click();

						AjoCommitmentType = getRadioLabel(ajoRadio);
						AjoPaywall_SS = "results/screen2_" + row + "_ajo.png";
						takeScreenshot(AjoPaywall_SS);

						FetchBulletPoint();
						AjoBulletPoint = BulletPoint;

						subscribeBtn();
						Thread.sleep(1000);
						getOfferIDfromUrl();
						AjoOfferID = extractedValue;

						SelectedcommitmentType();
						AjoSelectedcommitmentType = SelectedcommitmentType;

						ProductPriceName();
						AjoProductName = productName;
						AjoPrice = price;

						AjoChkOut_SS = "results/screen_" + row + "_ajo.png";
						takeScreenshot(AjoChkOut_SS);
					}

					String finalSophiaUrl = userChoice.contains("Sophia") ? sophiaUrl + " (Radio " + (i + 1) + ")" : "";
					String finalAjoUrl = userChoice.contains("Ajo") ? ajoUrl + " (Radio " + (i + 1) + ")" : "";

					excel.writeRowWithImageSophiaAjo(row++, finalSophiaUrl, finalAjoUrl, SophiaPaywall_SS,
							AjoPaywall_SS, SophiaOfferID, AjoOfferID, SophiaProductName, AjoProductName, SophiaPrice,
							AjoPrice, SophiaChkOut_SS, AjoChkOut_SS, SophiaBulletPoint, AjoBulletPoint,
							SophiaCommitmentType, AjoCommitmentType, SophiaSelectedcommitmentType,
							AjoSelectedcommitmentType);

					System.out.println("Saved data for radio button " + (i + 1));
					driver.navigate().back();
					Thread.sleep(1000);

				} catch (Exception e) {
					System.out.println("Error for radio " + (i + 1) + ": " + e.getMessage());
				}
			}

			excel.saveFile();

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

//////////////////////////////////////
	public void takeScreenshot(String path) throws IOException {
		File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
		File dest = new File(path);
		org.openqa.selenium.io.FileHandler.copy(src, dest);
	}
////////////////////////////////////////

	public String getRadioLabel(WebElement radio) {
		try {
			WebElement parent = radio.findElement(By.xpath(".."));
			if (parent.getTagName().equalsIgnoreCase("label")) {
				return parent.getText();
			} else {
				String radioId = radio.getAttribute("id");
				if (radioId != null && !radioId.isEmpty()) {
					WebElement label = driver.findElement(By.xpath("//label[@for='" + radioId + "']"));
					return label.getText();
				} else {
					return radio.getAttribute("value");
				}
			}
		} catch (Exception e) {
			return "Unknown";
		}
	}

	////////////////////////////////////////
	public void getOfferIDfromUrl() {
		try {
			String url = driver.getCurrentUrl();
			String decodedUrl = URLDecoder.decode(url, "UTF-8");
			Pattern pattern = Pattern.compile("items\\[0\\]\\[id\\]=([A-Z0-9]+)");
			Matcher matcher = pattern.matcher(decodedUrl);
			if (matcher.find()) {
				extractedValue = matcher.group(1);
				System.out.println("Offer ID " + extractedValue);
			} else {
				System.out.println("Value not found.");
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void ProductPriceName() {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
		try {
			productName = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.xpath("//span[@data-testid='product-name']")))
					.getText();
			System.out.println("Product Name : " + productName);
		} catch (Exception ignored) {
		}
		try {
			price = wait
					.until(ExpectedConditions.visibilityOfElementLocated(
							By.xpath("//div[contains(text(), 'TOTAL')]/following-sibling::div[contains(text(), '')]")))
					.getText();
			System.out.println("Price of " + productName + ": " + price);
		} catch (Exception ignored) {
		}
	}

	public void subscribeBtn() {
		try {
			if (driver == null) {
				System.out.println("WebDriver is not initialized.");
				return;
			}
			if (((RemoteWebDriver) driver).getSessionId() == null) {
				System.out.println("WebDriver session is already closed.");
				return;
			}
			WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
			//WebElement subscribeBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[@id='react-aria-1-9']")));
			WebElement subscribeBtn = wait
					.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[@id='react-aria-1-5']")));
			
			
			
			subscribeBtn.click();
			System.out.println("Clicked Subscribe button successfully.");
		} catch (Exception e) {
			System.out.println("Error in subscribeBtn(): " + e.getMessage());
		}
	}

	public void FetchBulletPoint() {

		try {

			Thread.sleep(5000);
			// Find all
			List<WebElement> listItems = driver
					.findElements(By.xpath("//span[contains(@data-testid, 'paywall-list')]"));
			// Store text content in a single String

			StringBuilder paywallText = new StringBuilder();
			for (WebElement item : listItems) {
				String text = item.getText().trim();
				if (!text.isEmpty()) {
					paywallText.append(text).append("\n");
				}
			}
			// Output the result
			BulletPoint = paywallText.toString();

			System.out.println("Paywall List Items:\n" + BulletPoint);
		} catch (Exception e) {
			e.printStackTrace();
		} finally {

		}

	}

	public void SelectedcommitmentType1() {

		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
		try {

			SelectedcommitmentType = wait
					.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
							"//span[contains(text(), 'Subscription')]/following-sibling::div[contains(text(), '')]")))
					.getText();
			System.out.println("Selected Commitment Type " + SelectedcommitmentType);
			System.out.println("***************************************************");
		} catch (Exception ignored) {
		}

	}

	public void SelectedcommitmentType() {

		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

		try {
			// First XPath
			By xpath1 = By.xpath(
					"//span[contains(text(), 'Subscription')]/following-sibling::div[normalize-space(text()) = '']");
			// Second XPath
			By xpath2 = By.xpath("((//span[contains(text(), 'Subscription')])[2]/following::*)[7]");

			if (driver.findElements(xpath1).size() > 0) {
				SelectedcommitmentType = wait.until(ExpectedConditions.visibilityOfElementLocated(xpath1)).getText();
				System.out.println("Found using XPath 1");
			} else if (driver.findElements(xpath2).size() > 0) {
				SelectedcommitmentType = wait.until(ExpectedConditions.visibilityOfElementLocated(xpath2)).getText();
				System.out.println("Found using XPath 2");
			} else {
				System.out.println("Neither XPath matched any element.");
			}

			System.out.println("Selected Commitment Type: " + SelectedcommitmentType);
			System.out.println("***************************************************");

		} catch (Exception e) {
			System.out.println("Error while fetching commitment type: " + e.getMessage());
		}

	}

}
