package util;

import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class WeatherUtil {

    private static final String API_KEY = "e831513275844d74bb7141355251510";
    private static final String CITY = "Seoul";

    //날씨 정보를 담는 DTO 클래스
    public static class WeatherInfo {
        public String text;
        public double temp;
        public String iconUrl;

        public WeatherInfo(String text, double temp, String iconUrl) {
            this.text = text;
            this.temp = temp;
            this.iconUrl = iconUrl;
        }
    }
    
    public static WeatherInfo getWeather(String city) {
        try {
            String apiUrl = String.format(
                    "https://api.weatherapi.com/v1/current.json?key=%s&q=%s&lang=ko",
                    API_KEY, city
            );

            URL url = new URL(apiUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) response.append(line);
            br.close();

            JSONObject json = new JSONObject(response.toString());
            JSONObject current = json.getJSONObject("current");
            JSONObject condition = current.getJSONObject("condition");

            double temp = current.getDouble("temp_c");
            String text = condition.getString("text");
            String iconUrl = "https:" + condition.getString("icon");

            return new WeatherInfo(text, temp, iconUrl);

        } catch (Exception e) {
            e.printStackTrace();
            return new WeatherInfo("불러오기 실패", 0.0, null);
        }
    }


//    public static WeatherInfo getWeather() {
//        try {
//            String apiUrl = String.format(
//                    "https://api.weatherapi.com/v1/current.json?key=%s&q=%s&lang=ko",
//                    API_KEY, CITY
//            );
//
//            URL url = new URL(apiUrl);
//            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
//            conn.setRequestMethod("GET");
//
//            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
//            StringBuilder response = new StringBuilder();
//            String line;
//            while ((line = br.readLine()) != null) response.append(line);
//            br.close();
//
//            JSONObject json = new JSONObject(response.toString());
//            JSONObject current = json.getJSONObject("current");
//            JSONObject condition = current.getJSONObject("condition");
//
//            double temp = current.getDouble("temp_c");
//            String text = condition.getString("text");
//            String iconUrl = "https:" + condition.getString("icon"); // ← 여기 중요
//
//            return new WeatherInfo(text, temp, iconUrl);
//
//        } catch (Exception e) {
//            e.printStackTrace();
//            return new WeatherInfo("날씨 불러오기 실패", 0.0, null);
//        }
//    }
}
