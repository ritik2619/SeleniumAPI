package pages;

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
public class SophiaPorespage {
    private WebDriver driver; 
    String extractedValue;
    String productName;
    String price;
    String BulletPoint;
    String SelectedcommitmentType;
   
    
    public void runTest() {
    	
        String inputFilePath = "results/InputSheet_SophiaAjoPoresValidation.xlsx";
        try {
            List<Map<String, String>> testCases = ExcelUtils.getTestCasesFromExcel(inputFilePath);
            for (Map<String, String> testCase : testCases)
            {
                String Country = testCase.get("Country");
                String family = testCase.get("Family Name");
                String pcid = testCase.get("Paywall_ID");
                String cli = testCase.get("Client_ID");

                String userChoice = "Sophia_Ajo"; // "Sophia", "Ajo", or "Sophia_Ajo"
                String sophiaEnv = "stage"; // "stage", "prod"
                String ajoEnv = "stage";  // "stage", "prod"

                System.setProperty("webdriver.chrome.driver",
                        "drivers\\chromedriver.exe");
                driver = new ChromeDriver();
                driver.manage().window().maximize();
               
                
              
                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
                JavascriptExecutor js = (JavascriptExecutor) driver;

                String sophiaBaseDomain = sophiaEnv.equalsIgnoreCase("prod") ? "https://commerce.adobe.com" : "https://commerce-stg.adobe.com";
                String ajoBaseDomain = ajoEnv.equalsIgnoreCase("prod") ? "https://commerce.adobe.com" : "https://commerce-stg.adobe.com";

                String sophiaUrl = sophiaBaseDomain + "/mini-apps/paywall?co=" + Country + "&lang=en&of=" + family
                        + "&pcid=" + pcid + "&cli=" + cli + "&ctx=if";
                String ajoUrl = ajoBaseDomain + "/mini-apps/paywall?co=" + Country + "&lang=en&of=" + family
                        + "&pcid=" + pcid + "&cli=" + cli
                        + "&ctx=if&svar=use_ajo&af=uc_sophia_debug,gql_disable_sophia_personalized_content";

                ExcelUtils excel = new ExcelUtils("Paywall Data");
                int row = 1;

                if (userChoice.equalsIgnoreCase("Sophia") || userChoice.equalsIgnoreCase("Sophia_Ajo")) {
                    driver.get(sophiaUrl);
                } else {
                    driver.get(ajoUrl);
                }

                wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input[type='radio']")));
                List<WebElement> radioButtons = driver.findElements(By.cssSelector("input[type='radio']"));
                System.out.println("Found " + radioButtons.size() + " radio buttons.");

                for (int i = 0; i < radioButtons.size(); i++) {
                    try {
                        String SophiaPaywall_SS = "", SophiaOfferID = "", SophiaProductName = "", SophiaPrice = "", SophiaChkOut_SS = "",SophiaBulletPoint = "",SophiaCommitmentType= "",SophiaSelectedcommitmentType="";
                        String AjoPaywall_SS = "", AjoOfferID = "", AjoProductName = "", AjoPrice = "", AjoChkOut_SS = "",AjoBulletPoint = "", AjoCommitmentType = "",AjoSelectedcommitmentType="";

                        if (userChoice.equalsIgnoreCase("Sophia") || userChoice.equalsIgnoreCase("Sophia_Ajo")) {
                            driver.get(sophiaUrl);
                            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input[type='radio']")));
                            radioButtons = driver.findElements(By.cssSelector("input[type='radio']"));
                            WebElement radio = radioButtons.get(i);
                            js.executeScript("arguments[0].scrollIntoView(true);", radio);
                            
                            
                            
                            radio.click();
                            
                            //Fetch selected Radio button text
                            try {
                                //String SophiaCommitmentType = "";

                                // Case 1: Label wraps the input
                                WebElement parent = radio.findElement(By.xpath(".."));
                                if (parent.getTagName().equalsIgnoreCase("label")) {
                                	SophiaCommitmentType = parent.getText();
                                } else {
                                    // Case 2: Label is adjacent and uses 'for' attribute
                                    String radioId = radio.getAttribute("id");
                                    if (radioId != null && !radioId.isEmpty()) {
                                        WebElement label = driver.findElement(By.xpath("//label[@for='" + radioId + "']"));
                                        SophiaCommitmentType = label.getText();
                                    } else {
                                    	SophiaCommitmentType = radio.getAttribute("value"); // fallback
                                    }
                                }

                                System.out.println("Selected radio button label: " + SophiaCommitmentType);
                                System.out.println("**************************");
                            } catch (Exception e) {
                                System.out.println("Error fetching label for radio " + (i + 1) + ": " + e.getMessage());
                            }


                           


                            
                            Thread.sleep(1000);
                            SophiaPaywall_SS = "results/screen2_" + row + "_sophia.png";
                            File src1 = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
                            File dest1 = new File(SophiaPaywall_SS);
                            org.openqa.selenium.io.FileHandler.copy(src1, dest1);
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
                            File src2 = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
                            File dest2 = new File(SophiaChkOut_SS);
                            org.openqa.selenium.io.FileHandler.copy(src2, dest2);
                        }

                        if (userChoice.equalsIgnoreCase("Ajo") || userChoice.equalsIgnoreCase("Sophia_Ajo")) {
                            driver.get(ajoUrl);
                            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input[type='radio']")));
                            List<WebElement> ajoRadioButtons = driver.findElements(By.cssSelector("input[type='radio']"));
                            WebElement ajoRadio = ajoRadioButtons.get(i);
                            js.executeScript("arguments[0].scrollIntoView(true);", ajoRadio);
                            String radioText = ajoRadio.getText();
                            System.out.println(radioText+" Selected");
                            ajoRadio.click();
                            
                            
                            
                            
                            //Fetch selected Radio button text
                            try {
                              //  String AjoCommitmentType = ""; 

                                // Case 1: Label wraps the input
                                WebElement parent = ajoRadio.findElement(By.xpath(".."));
                                if (parent.getTagName().equalsIgnoreCase("label")) {
                                	AjoCommitmentType = parent.getText();
                                } else {
                                    // Case 2: Label is adjacent and uses 'for' attribute
                                    String radioId = ajoRadio.getAttribute("id");
                                    if (radioId != null && !radioId.isEmpty()) {
                                        WebElement label = driver.findElement(By.xpath("//label[@for='" + radioId + "']"));
                                        AjoCommitmentType = label.getText();
                                    } else {
                                    	AjoCommitmentType = ajoRadio.getAttribute("value"); // fallback
                                    }
                                }

                                System.out.println("Selected radio button label: " + AjoCommitmentType);
                                System.out.println("**************************");
                                
                            } catch (Exception e) {
                                System.out.println("Error fetching label for radio " + (i + 1) + ": " + e.getMessage());
                            }
                            
                            
                            
                            
                            
                            Thread.sleep(1000);
                            AjoPaywall_SS = "results/screen2_" + row + "_ajo.png";
                            File src3 = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
                            File dest3 = new File(AjoPaywall_SS);
                            org.openqa.selenium.io.FileHandler.copy(src3, dest3);
                            FetchBulletPoint();
                            AjoBulletPoint = BulletPoint;
                            subscribeBtn();
                            Thread.sleep(1000);
                            getOfferIDfromUrl();
                            AjoOfferID = extractedValue;
                            Thread.sleep(5000);
                            SelectedcommitmentType();
                            AjoSelectedcommitmentType =SelectedcommitmentType;
                            ProductPriceName();
                            AjoProductName = productName;
                            AjoPrice = price;
                            AjoChkOut_SS = "results/screen_" + row + "_ajo.png";
                            File src4 = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
                            File dest4 = new File(AjoChkOut_SS);
                            org.openqa.selenium.io.FileHandler.copy(src4, dest4);
                        }

                        String finalSophiaUrl = (userChoice.equalsIgnoreCase("Sophia") || userChoice.equalsIgnoreCase("Sophia_Ajo"))
                                ? sophiaUrl + " (Radio " + (i + 1) + ")" : "";
                        String finalAjoUrl = (userChoice.equalsIgnoreCase("Ajo") || userChoice.equalsIgnoreCase("Sophia_Ajo"))
                                ? ajoUrl + " (Radio " + (i + 1) + ")" : "";

                        if (userChoice.equalsIgnoreCase("Sophia_Ajo")) {
                            excel.writeRowWithImageSophiaAjo(row++, finalSophiaUrl, finalAjoUrl,
                                    SophiaPaywall_SS, AjoPaywall_SS,
                                    SophiaOfferID, AjoOfferID,
                                    SophiaProductName, AjoProductName,
                                    SophiaPrice, AjoPrice,
                                    SophiaChkOut_SS, AjoChkOut_SS,
                                    SophiaBulletPoint,AjoBulletPoint,
                                    SophiaCommitmentType,AjoCommitmentType,
                                    SophiaSelectedcommitmentType, AjoSelectedcommitmentType);   //SophiaSelectedcommitmentType AjoSelectedcommitmentType
                        } else if (userChoice.equalsIgnoreCase("Sophia")) {
                            excel.writeRowWithImageSophiaAjo(row++, finalSophiaUrl, "",
                                    SophiaPaywall_SS, "",
                                    SophiaOfferID, "",
                                    SophiaProductName, "",
                                    SophiaPrice, "",
                                    SophiaChkOut_SS, "",
                                    SophiaBulletPoint,"",
                                    SophiaCommitmentType,"",
                                    SophiaSelectedcommitmentType,"");
                        } else if (userChoice.equalsIgnoreCase("Ajo")) {
                            excel.writeRowWithImageSophiaAjo(row++, "", finalAjoUrl,
                                    "", AjoPaywall_SS,
                                    "", AjoOfferID,
                                    "", AjoProductName,
                                    "", AjoPrice,
                                    "", AjoChkOut_SS,
                                   "", AjoBulletPoint,
                                   "",AjoCommitmentType,
                                   "",AjoSelectedcommitmentType );
                                  
                        }

                        System.out.println("Saved data for radio button " + (i + 1));
                        driver.navigate().back();
                        Thread.sleep(1000);
                    } catch (Exception e) {
                        System.out.println("Error for radio " + (i + 1) + ": " + e.getMessage());
                    }
                }

                try {
                    excel.saveFile();
                } catch (IOException e) {
                    e.printStackTrace();
                }

                driver.quit();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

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
                    ExpectedConditions.visibilityOfElementLocated(By.xpath("//span[@data-testid='product-name']"))
            ).getText();
            System.out.println("Product Name : " + productName);
        } catch (Exception ignored) {
        }
        try {
            price = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[contains(text(), 'TOTAL')]/following-sibling::div[contains(text(), '')]"))
            ).getText();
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
//            WebElement subscribeBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[@id='react-aria-1-9']"))
             
            WebElement subscribeBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[@id='react-aria-1-5']"))
            	             
                    
                    
            );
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
            List<WebElement> listItems = driver.findElements(By.xpath("//span[contains(@data-testid, 'paywall-list')]"));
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
    
    
    public void SelectedcommitmentType() {
    	
    	
    	
    	WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    	try {
    		
//    		SelectedcommitmentType = wait.until(
//                    ExpectedConditions.visibilityOfElementLocated(By.xpath("/html/body/div[1]/div/div/div/div/div/div[3]/main/div/div/div/div[1]/div[2]/div/div/div/div[2]/div/div[2]/div[1]/div/div/div/div/button/span[1]"))).getText();
    		
    		SelectedcommitmentType = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[@id=\"wizard-layout\"]/div[1]/div[2]/div/div/div/div[3]/div/div[2]/div[1]/div/div[2]/span"))).getText();
    		
    		
    		
    		
            System.out.println("Selected Commitment Type " + SelectedcommitmentType );
            System.out.println("******************* ////////////  ********************************" );
        } catch (Exception ignored) {
        }
    	
    	
    }
    
public void SelectedcommitmentType1(){
	
	WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
	

	try {
	    // First XPath
	    By xpath1 = By.xpath("//span[contains(text(), 'Subscription')]/following-sibling::div[normalize-space(text()) = '']");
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
    
    
    
    
    
    
    
    
    
    //((//span[contains(text(), 'Subscription')])[2]/following::*)[7]
    
    
    
    public void LoginWithUSerInput() throws IOException {

		String inputFilePath = "results/InputSheet_SophiaAjoPoresValidation.xlsx";

		List<Map<String, String>> testCases = ExcelUtils.getTestCasesFromExcel(inputFilePath);
		for (Map<String, String> testCase : testCases) {
			String EmailID = testCase.get("EmailID");

			try {
				System.setProperty("webdriver.chrome.driver", "drivers\\chromedriver.exe");
				driver = new ChromeDriver();
				driver.manage().window().maximize();

				// Step 1: Launch the URL
				driver.get("https://www.stage.adobe.com/");
				driver.manage().window().maximize();

				WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

				WebElement closeButtons = wait
						.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[@class='dialog-close']")));

				closeButtons.click();

				WebElement signInButton = wait.until(
						ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(text(),'Sign in')]")));

				signInButton.click();

				Thread.sleep(3000);

				WebElement emailInput = driver.findElement(By.xpath("//input[@name=\"username\"]"));
				emailInput.sendKeys(EmailID); // ritikr+GB_I_STKM_COM_1753423247029@adobetest.com

				WebElement continueButton = wait
						.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[@type='submit']")));

				continueButton.click();

				Thread.sleep(2000);

				WebElement passwordField = wait
						.until(ExpectedConditions.elementToBeClickable(By.xpath("//input[@type='password']")));
				passwordField.sendKeys("P@ssw0rd1");

				WebElement SubmitButton = wait
						.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[@type='submit']")));

				SubmitButton.click();

				Thread.sleep(9000);
				driver.switchTo().newWindow(WindowType.TAB);
				
				System.out.println("********Login to" +EmailID+" User Successfully ***********");
				
				
				

				Thread.sleep(3000);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

	}
    
   
    

    
    
    
    	
    }

