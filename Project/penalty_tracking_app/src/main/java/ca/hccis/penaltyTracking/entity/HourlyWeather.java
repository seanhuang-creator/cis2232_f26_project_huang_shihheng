package ca.hccis.penaltyTracking.entity;

/**
 * One hour of weather data from Open-Meteo hourly arrays.
 * time[i], temperature_2m[i], precipitation[i], wind_speed_10m[i]
 * all share the same index i.
 *
 * @author Sean Huang
 * @since 20261203
 */
public class HourlyWeather {

    private String time;
    private double temperature;
    private double precipitation;
    private double windSpeed;

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }

    public double getPrecipitation() {
        return precipitation;
    }

    public void setPrecipitation(double precipitation) {
        this.precipitation = precipitation;
    }

    public double getWindSpeed() {
        return windSpeed;
    }

    public void setWindSpeed(double windSpeed) {
        this.windSpeed = windSpeed;
    }
}