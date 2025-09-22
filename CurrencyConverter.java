import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;

public class CurrencyConverter {

    // Method to fetch exchange rate using simple string parsing
    public static double getExchangeRate(String baseCurrency, String targetCurrency) {
        try {
            String apiURL = "https://api.exchangerate.host/latest?base=" + baseCurrency + "&symbols=" + targetCurrency;
            URL url = new URL(apiURL);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");

            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();

            // Simple parsing: look for "targetCurrency":<rate>
            String responseStr = response.toString();
            String searchKey = "\"" + targetCurrency + "\":";
            int index = responseStr.indexOf(searchKey);
            if (index != -1) {
                int start = index + searchKey.length();
                int end = responseStr.indexOf("}", start);
                if (end == -1) end = responseStr.length();
                String rateStr = responseStr.substring(start, end).trim();
                return Double.parseDouble(rateStr);
            } else {
                System.out.println("Target currency not found in API response.");
                return -1;
            }

        } catch (Exception e) {
            System.out.println("Error fetching exchange rate: " + e.getMessage());
            return -1;
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter base currency (e.g., USD): ");
        String baseCurrency = sc.next().toUpperCase();

        System.out.print("Enter target currency (e.g., INR): ");
        String targetCurrency = sc.next().toUpperCase();

        System.out.print("Enter amount in " + baseCurrency + ": ");
        double amount = sc.nextDouble();

        double rate = getExchangeRate(baseCurrency, targetCurrency);
        if (rate != -1) {
            double convertedAmount = amount * rate;
            System.out.println(amount + " " + baseCurrency + " = " + convertedAmount + " " + targetCurrency);
        } else {
            System.out.println("Conversion failed. Please try again later.");
        }

        sc.close();
    }
}
