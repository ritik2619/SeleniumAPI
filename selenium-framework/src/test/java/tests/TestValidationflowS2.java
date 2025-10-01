package tests;

import java.io.IOException;

import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.Test;

import BuyNow.SophiaPorespage2;
import SophiaAjoWithLogin.SophiaAjoPoresValidation;
import allIn1Excel.SophiaPorespage3;
import base.BaseTest;
import pages.SophiaPorespage;




public class TestValidationflowS2 extends BaseTest {

	@Test
	public void ValidateABMFlow() throws InterruptedException {
		
	 
		SophiaPorespage SophiaPorespage = new SophiaPorespage();
		SophiaAjoPoresValidation SophiaAjoPoresValidation = new SophiaAjoPoresValidation();
		SophiaPorespage SophiaPorespage1 = new SophiaPorespage();
		SophiaPorespage2 SophiaPorespage2 = new SophiaPorespage2();
		
		SophiaPorespage3 SophiaPorespage3 = new SophiaPorespage3();

	
	 
	//SophiaAjoPoresValidation.runCombinedFlow();
	
	//SophiaPorespage.runTest(); 
	SophiaPorespage2.runCombinedFlow();
		
	//	SophiaPorespage3.runCombinedFlow();
	
	
	
	
		
	}
	
	
}





