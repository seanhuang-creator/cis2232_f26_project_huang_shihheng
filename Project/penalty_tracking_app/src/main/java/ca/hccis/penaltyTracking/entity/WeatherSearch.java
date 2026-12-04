package ca.hccis.penaltyTracking.entity;

/**
 * Form backing object for Game Day Weather search.
 *
 * @author Sean Huang
 * @since 20261203
 */
public class WeatherSearch {

    private String city;
    private String gameDate;

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getGameDate() {
        return gameDate;
    }

    public void setGameDate(String gameDate) {
        this.gameDate = gameDate;
    }
}