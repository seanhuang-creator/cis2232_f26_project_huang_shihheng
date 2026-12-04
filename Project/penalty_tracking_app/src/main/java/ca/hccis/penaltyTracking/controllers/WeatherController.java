package ca.hccis.penaltyTracking.controllers;

import ca.hccis.penaltyTracking.entity.WeatherResult;
import ca.hccis.penaltyTracking.entity.WeatherSearch;
import ca.hccis.penaltyTracking.service.WeatherService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controller to show Game Day Weather from Open-Meteo API.
 *
 * @author Sean Huang
 * @since 20261203
 */
@Controller
@RequestMapping("/weather")
public class WeatherController {

    private static final Logger logger = LoggerFactory.getLogger(WeatherController.class);

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    /**
     * Send the user to the weather view.
     *
     * @param model Model for view
     * @return To the appropriate view
     */
    @RequestMapping("")
    public String home(Model model) {
        model.addAttribute("weatherSearch", new WeatherSearch());
        return "weather/weather";
    }

    /**
     * Process the weather search.
     *
     * @param model Model for view
     * @param weatherSearch Object containing city and game date
     * @return View to show result
     */
    @RequestMapping("/submit")
    public String submitSearch(Model model, @ModelAttribute("weatherSearch") WeatherSearch weatherSearch) {
        logger.info("Weather search: city=" + weatherSearch.getCity() + ", date=" + weatherSearch.getGameDate());

        WeatherResult weatherResult = weatherService.getWeather(weatherSearch.getCity(), weatherSearch.getGameDate());

        model.addAttribute("weatherSearch", weatherSearch);
        model.addAttribute("weatherResult", weatherResult);
        return "weather/weather";
    }
}