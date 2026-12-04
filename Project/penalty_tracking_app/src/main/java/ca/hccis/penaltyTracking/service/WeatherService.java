package ca.hccis.penaltyTracking.service;

import ca.hccis.penaltyTracking.entity.HourlyWeather;
import ca.hccis.penaltyTracking.entity.WeatherResult;
import ca.hccis.penaltyTracking.util.CisUtilityNetwork;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Service to get Game Day Weather from Open-Meteo API.
 *
 * @author Sean Huang
 * @since 20261203
 */
@Service
public class WeatherService {

    private static final Logger logger = LoggerFactory.getLogger(WeatherService.class);

    /**
     * Get weather for a city on a game date.
     *
     * @param city City name from dropdown: Charlottetown, Summerside, Stratford
     * @param gameDate Game date in yyyy-MM-dd format
     * @return WeatherResult with weather data or error message
     */
    public WeatherResult getWeather(String city, String gameDate) {
        WeatherResult result = new WeatherResult();
        result.setGameDate(gameDate);

        // Fail Fast - missing inputs
        if (city == null || city.trim().isEmpty()) {
            result.setErrorMessage("City is required.");
            return result;
        }
        if (gameDate == null || gameDate.trim().isEmpty()) {
            result.setErrorMessage("Game date is required.");
            return result;
        }

        String cityTrimmed = city.trim();

        String cityName = null;
        String country = null;
        double latitude = 0;
        double longitude = 0;

        // Stratford is hardcoded because Geocoding is wrong for it.
        // Geocoding search for "Stratford" always returns Stratford, United States
        // (36.33, -102.07), even with "Stratford, Prince Edward Island" + countryCode=CA.
        // Charlottetown and Summerside still use Geocoding below, so Geocoding API is still used.
        if (cityTrimmed.equalsIgnoreCase("Stratford")) {
            cityName = "Stratford";
            country = "Canada";
            latitude = 46.21667;
            longitude = -63.08944;
        } else {
            // Step 1 - Geocoding API: city name -> latitude / longitude
            // Only for Charlottetown and Summerside, both work correctly with Geocoding.
            String encodedCity = URLEncoder.encode(cityTrimmed, StandardCharsets.UTF_8);
            String geoUrl = "https://geocoding-api.open-meteo.com/v1/search?name=" + encodedCity + "&count=1&language=en&format=json";
            String geoJson = CisUtilityNetwork.connectToApi(geoUrl);
            logger.info("Geocoding response: " + geoJson);

            // Fail Fast - geocoding failed
            if (geoJson == null || geoJson.trim().isEmpty()) {
                result.setErrorMessage("Could not connect to Geocoding API.");
                return result;
            }

            JSONObject geoObject = new JSONObject(geoJson);
            if (!geoObject.has("results")) {
                result.setErrorMessage("City not found. Please try another city.");
                return result;
            }

            JSONArray geoResults = geoObject.getJSONArray("results");
            if (geoResults.length() == 0) {
                result.setErrorMessage("City not found. Please try another city.");
                return result;
            }

            JSONObject firstResult = geoResults.getJSONObject(0);
            cityName = firstResult.getString("name");
            country = firstResult.optString("country", "");
            latitude = firstResult.getDouble("latitude");
            longitude = firstResult.getDouble("longitude");
        }

        result.setCityName(cityName);
        result.setCountry(country);
        result.setLatitude(latitude);
        result.setLongitude(longitude);

        LocalDate gameLocalDate = LocalDate.parse(gameDate);
        LocalDate today = LocalDate.now();
        boolean pastGame = gameLocalDate.isBefore(today);
        result.setPastGame(pastGame);

        // Step 2 - Forecast API (future) or Archive API (past)
        // Both use latitude / longitude from Step 1
        String weatherUrl;
        if (pastGame) {
            weatherUrl = "https://archive-api.open-meteo.com/v1/archive?latitude=" + latitude
                    + "&longitude=" + longitude
                    + "&start_date=" + gameDate
                    + "&end_date=" + gameDate
                    + "&hourly=temperature_2m,precipitation,wind_speed_10m"
                    + "&daily=temperature_2m_max,temperature_2m_min,precipitation_sum,wind_speed_10m_max,weather_code"
                    + "&timezone=America%2FHalifax";
        } else {
            weatherUrl = "https://api.open-meteo.com/v1/forecast?latitude=" + latitude
                    + "&longitude=" + longitude
                    + "&current=temperature_2m,precipitation,wind_speed_10m"
                    + "&hourly=temperature_2m,precipitation,wind_speed_10m"
                    + "&daily=temperature_2m_max,temperature_2m_min,precipitation_sum,precipitation_probability_max,wind_speed_10m_max,weather_code"
                    + "&timezone=America%2FHalifax"
                    + "&start_date=" + gameDate
                    + "&end_date=" + gameDate;
        }

        String weatherJson = CisUtilityNetwork.connectToApi(weatherUrl);
        logger.info("Weather response: " + weatherJson);

        // Fail Fast - weather API failed
        if (weatherJson == null || weatherJson.trim().isEmpty()) {
            result.setErrorMessage("Could not connect to Weather API.");
            return result;
        }

        JSONObject weatherObject = new JSONObject(weatherJson);
        if (!weatherObject.has("daily")) {
            result.setErrorMessage("Weather data not available for this date.");
            return result;
        }

        // Daily - same as before
        JSONObject daily = weatherObject.getJSONObject("daily");
        JSONArray tempMaxArray = daily.getJSONArray("temperature_2m_max");
        JSONArray tempMinArray = daily.getJSONArray("temperature_2m_min");
        JSONArray precipArray = daily.getJSONArray("precipitation_sum");
        JSONArray windArray = daily.getJSONArray("wind_speed_10m_max");
        JSONArray codeArray = daily.getJSONArray("weather_code");

        // Fail Fast - no daily data for this date
        if (tempMaxArray.length() == 0) {
            result.setErrorMessage("Weather data not available for this date.");
            return result;
        }

        result.setTempMax(tempMaxArray.getDouble(0));
        result.setTempMin(tempMinArray.getDouble(0));
        result.setPrecipitationSum(precipArray.getDouble(0));
        result.setWindSpeedMax(windArray.getDouble(0));
        int weatherCode = codeArray.getInt(0);
        result.setWeatherCode(weatherCode);
        result.setWeatherDescription(mapWeatherCode(weatherCode));
        if (daily.has("precipitation_probability_max")) {
            JSONArray probArray = daily.getJSONArray("precipitation_probability_max");
            if (probArray.length() > 0 && !probArray.isNull(0)) {
                result.setPrecipitationProbability(probArray.getDouble(0));
            }
        }

        // Current - only for forecast, archive has no current
        if (weatherObject.has("current")) {
            JSONObject current = weatherObject.getJSONObject("current");
            result.setCurrentTemp(current.getDouble("temperature_2m"));
            result.setCurrentPrecipitation(current.getDouble("precipitation"));
            result.setCurrentWindSpeed(current.getDouble("wind_speed_10m"));
        }

        // Hourly - advanced processing: 4 parallel arrays, same index = same hour
        if (weatherObject.has("hourly")) {
            JSONObject hourly = weatherObject.getJSONObject("hourly");
            JSONArray timeArray = hourly.getJSONArray("time");
            JSONArray hourlyTempArray = hourly.getJSONArray("temperature_2m");
            JSONArray hourlyPrecipArray = hourly.getJSONArray("precipitation");
            JSONArray hourlyWindArray = hourly.getJSONArray("wind_speed_10m");

            List<HourlyWeather> hourlyList = new ArrayList<>();
            for (int i = 0; i < timeArray.length(); i++) {
                HourlyWeather hourlyWeather = new HourlyWeather();
                hourlyWeather.setTime(timeArray.getString(i));
                hourlyWeather.setTemperature(hourlyTempArray.getDouble(i));
                hourlyWeather.setPrecipitation(hourlyPrecipArray.getDouble(i));
                hourlyWeather.setWindSpeed(hourlyWindArray.getDouble(i));
                hourlyList.add(hourlyWeather);
            }
            result.setHourlyList(hourlyList);
        }

        return result;
    }

    /**
     * Map WMO weather code to description.
     *
     * @param code WMO weather code from Open-Meteo
     * @return Description in English
     */
    private String mapWeatherCode(int code) {
        if (code == 0) {
            return "Clear sky";
        }
        if (code == 1) {
            return "Mainly clear";
        }
        if (code == 2) {
            return "Partly cloudy";
        }
        if (code == 3) {
            return "Overcast";
        }
        if (code == 45 || code == 48) {
            return "Fog";
        }
        if (code == 51 || code == 53 || code == 55) {
            return "Drizzle";
        }
        if (code == 56 || code == 57) {
            return "Freezing drizzle";
        }
        if (code == 61 || code == 63 || code == 65) {
            return "Rain";
        }
        if (code == 66 || code == 67) {
            return "Freezing rain";
        }
        if (code == 71 || code == 73 || code == 75) {
            return "Snow";
        }
        if (code == 77) {
            return "Snow grains";
        }
        if (code == 80 || code == 81 || code == 82) {
            return "Rain showers";
        }
        if (code == 85 || code == 86) {
            return "Snow showers";
        }
        if (code == 95) {
            return "Thunderstorm";
        }
        if (code == 96 || code == 99) {
            return "Thunderstorm with hail";
        }
        return "Unknown";
    }
}