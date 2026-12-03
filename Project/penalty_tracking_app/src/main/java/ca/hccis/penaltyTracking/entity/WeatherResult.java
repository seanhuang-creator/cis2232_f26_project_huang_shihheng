package ca.hccis.penaltyTracking.entity;

import java.util.List;

/**
 * Result object for Game Day Weather.
 *
 * @author Sean Huang
 * @since 20261203
 */
public class WeatherResult {

    private String cityName;
    private String country;
    private double latitude;
    private double longitude;
    private String gameDate;
    private double tempMax;
    private double tempMin;
    private double precipitationSum;
    private Double precipitationProbability;
    private double windSpeedMax;
    private int weatherCode;
    private String weatherDescription;
    private boolean pastGame;
    private String errorMessage;

    private Double currentTemp;
    private Double currentPrecipitation;
    private Double currentWindSpeed;
    private List<HourlyWeather> hourlyList;

    public String getCityName() {
        return cityName;
    }

    public void setCityName(String cityName) {
        this.cityName = cityName;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getGameDate() {
        return gameDate;
    }

    public void setGameDate(String gameDate) {
        this.gameDate = gameDate;
    }

    public double getTempMax() {
        return tempMax;
    }

    public void setTempMax(double tempMax) {
        this.tempMax = tempMax;
    }

    public double getTempMin() {
        return tempMin;
    }

    public void setTempMin(double tempMin) {
        this.tempMin = tempMin;
    }

    public double getPrecipitationSum() {
        return precipitationSum;
    }

    public void setPrecipitationSum(double precipitationSum) {
        this.precipitationSum = precipitationSum;
    }

    public Double getPrecipitationProbability() {
        return precipitationProbability;
    }

    public void setPrecipitationProbability(Double precipitationProbability) {
        this.precipitationProbability = precipitationProbability;
    }

    public double getWindSpeedMax() {
        return windSpeedMax;
    }

    public void setWindSpeedMax(double windSpeedMax) {
        this.windSpeedMax = windSpeedMax;
    }

    public int getWeatherCode() {
        return weatherCode;
    }

    public void setWeatherCode(int weatherCode) {
        this.weatherCode = weatherCode;
    }

    public String getWeatherDescription() {
        return weatherDescription;
    }

    public void setWeatherDescription(String weatherDescription) {
        this.weatherDescription = weatherDescription;
    }

    public boolean isPastGame() {
        return pastGame;
    }

    public void setPastGame(boolean pastGame) {
        this.pastGame = pastGame;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public Double getCurrentTemp() {
        return currentTemp;
    }

    public void setCurrentTemp(Double currentTemp) {
        this.currentTemp = currentTemp;
    }

    public Double getCurrentPrecipitation() {
        return currentPrecipitation;
    }

    public void setCurrentPrecipitation(Double currentPrecipitation) {
        this.currentPrecipitation = currentPrecipitation;
    }

    public Double getCurrentWindSpeed() {
        return currentWindSpeed;
    }

    public void setCurrentWindSpeed(Double currentWindSpeed) {
        this.currentWindSpeed = currentWindSpeed;
    }

    public List<HourlyWeather> getHourlyList() {
        return hourlyList;
    }

    public void setHourlyList(List<HourlyWeather> hourlyList) {
        this.hourlyList = hourlyList;
    }
}