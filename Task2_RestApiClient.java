import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class RestApiClient {

    public static String sendGetRequest(String urlString) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(10000);
        int responseCode = conn.getResponseCode();
        System.out.println("[HTTP] Response Code: " + responseCode);
        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            response.append(line);
        }
        reader.close();
        conn.disconnect();
        return response.toString();
    }

    public static String extractJsonValue(String json, String key) {
        String search = "\"" + key + "\":";
        int start = json.indexOf(search);
        if (start == -1) return "N/A";
        start += search.length();
        while (start < json.length() && json.charAt(start) == ' ') start++;
        if (json.charAt(start) == '"') {
            int end = json.indexOf('"', start + 1);
            return json.substring(start + 1, end);
        } else {
            int end = start;
            while (end < json.length() && json.charAt(end) != ',' && json.charAt(end) != '}') end++;
            return json.substring(start, end).trim();
        }
    }

    public static void displayWeather(String json) {
        System.out.println("\n====== CURRENT WEATHER - HYDERABAD ======");
        System.out.println("Time              : " + extractJsonValue(json, "time"));
        System.out.println("Temperature       : " + extractJsonValue(json, "temperature_2m") + " C");
        System.out.println("Feels Like        : " + extractJsonValue(json, "apparent_temperature") + " C");
        System.out.println("Relative Humidity : " + extractJsonValue(json, "relative_humidity_2m") + " %");
        System.out.println("Wind Speed        : " + extractJsonValue(json, "wind_speed_10m") + " km/h");
        System.out.println("Wind Direction    : " + extractJsonValue(json, "wind_direction_10m") + " deg");
        System.out.println("Precipitation     : " + extractJsonValue(json, "precipitation") + " mm");
        System.out.println("==========================================");
    }

    public static void main(String[] args) {
        String apiUrl = "https://api.open-meteo.com/v1/forecast"
            + "?latitude=17.385&longitude=78.4867"
            + "&current=temperature_2m,relative_humidity_2m,apparent_temperature,"
            + "precipitation,wind_speed_10m,wind_direction_10m"
            + "&timezone=Asia%2FKolkata";

        System.out.println("[INFO] Fetching weather data...");
        try {
            String response = sendGetRequest(apiUrl);
            int currentStart = response.indexOf("\"current\":{");
            if (currentStart != -1) {
                int currentEnd = response.indexOf("}", currentStart) + 1;
                String currentJson = response.substring(currentStart, currentEnd);
                displayWeather(currentJson);
            } else {
                System.out.println(response);
            }
        } catch (Exception e) {
            System.err.println("[ERROR] " + e.getMessage());
        }
    }
}
