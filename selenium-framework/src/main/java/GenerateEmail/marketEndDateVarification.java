package GenerateEmail;

import org.testng.annotations.Test;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONObject;

public class marketEndDateVarification {

    @Test
    public void verifyMarketEndDatesForMultipleOffers() {
        String[] offerIds = {
            "9F7516543241D9A299765DECDFBDC19E",
            "7C9180FE54F6AC1DE2F0181026E587FF",
            "FD69ED6F2E7B655E7D426AB603126543",
            "24DD9A56A93E735935C869FF39A0650A",
            "56C083837ED22BB70D115103F77BB10F",
            "82CFDAA14007527BE3AEDC882734B2D3",
            "0BAA6D4E29B9B4A7FC81FD8163066587",
            "924CCA76818B258F86D4C229D30265BC",
            "2D781F1E167C31C21AC67B8A139827E5",
            "137DB751F9CCD95220E384CAA099B945",
            "43A5BC99B0BD943383323F45C315F7FF",
            "BC0DDC7B10692DDB55D08345A7C7F2A9",
            "710FCEF15E57BBE7A589F4AC0CDA437B",
            "8E537A128FBCC225AA54EEF3CD06E4B3",
            "0F221D0D70378F9E32EF0BD117DCBE40",
            "9044A357F3E67D011F59FEC0622A597D",
            "9723F72BF774FFF6E29248D2AABCF74C"
        };

        for (String offerId : offerIds) {
            try {
                String urlString = "https://currahee.adobe.io/api/v1/offers/" + offerId + "?api_key=caos_onb&dataLandscape=published";
                URL url = new URL(urlString);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String inputLine;

                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }
                    in.close();

                    JSONObject jsonResponse = new JSONObject(response.toString());
                    String marketEndDate = jsonResponse.optString("marketEndDate", "Not Found");

                    System.out.println("Offer ID: " + offerId + " | marketEndDate: " + marketEndDate);
                } else {
                    System.out.println("Offer ID: " + offerId + " | Failed to fetch data. Response Code: " + responseCode);
                }
            } catch (Exception e) {
                System.out.println("Offer ID: " + offerId + " | Exception occurred: " + e.getMessage());
            }
        }
    }
}
