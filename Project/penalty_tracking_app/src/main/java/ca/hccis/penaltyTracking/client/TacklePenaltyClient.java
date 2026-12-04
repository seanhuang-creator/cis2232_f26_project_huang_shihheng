package ca.hccis.penaltyTracking.client;

import ca.hccis.penaltyTracking.jpa.entity.TacklePenalty;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

/**
 * Client to call the REST service and print all penalties.
 * First logs in to get a JWT token, then calls the secured API with Bearer token.
 *
 * @author Huang Shihheng
 * @since 20260925
 */
public class TacklePenaltyClient {

    public record LoginRequest(String username, String password) {
    }

    public record LoginResponse(String token, String username) {
    }

    public static void main(String[] args) {
        RestClient restClient = RestClient.create();
        String loginUrl = "http://localhost:8080/api/auth/login";
        String url = "http://localhost:8080/api/TacklePenaltyService/v1/penalties";

        // 1. Demo fail case: no token, should get 401
        try {
            restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(TacklePenalty[].class);
            System.out.println("Without token: unexpected success, should be 401.");
        } catch (HttpClientErrorException.Unauthorized e) {
            System.out.println("Without token: 401 Unauthorized as expected.");
        }

        // 2. Login to get JWT token
        LoginResponse loginResponse = restClient.post()
                .uri(loginUrl)
                .body(new LoginRequest("admin", "password123"))
                .retrieve()
                .body(LoginResponse.class);

        if (loginResponse == null || loginResponse.token() == null) {
            System.out.println("Login failed, no token returned.");
            return;
        }

        System.out.println("Login success, user: " + loginResponse.username());

        // 3. Call secured API with Bearer token
        TacklePenalty[] penalties = restClient.get()
                .uri(url)
                .header("Authorization", "Bearer " + loginResponse.token())
                .retrieve()
                .body(TacklePenalty[].class);

        if (penalties == null || penalties.length == 0) {
            System.out.println("No penalties found.");
            return;
        }

        System.out.println("Found " + penalties.length + " penalties:");
        for (TacklePenalty penalty : penalties) {
            System.out.println(penalty.getId() + " | "
                    + penalty.getHomeTeam() + " vs " + penalty.getAwayTeam() + " | "
                    + penalty.getDate() + " | "
                    + penalty.getPenalty() + " | Quarter: "
                    + penalty.getQuarter() + " | Penalized: "
                    + penalty.getPenalizedTeam() + " | Player: "
                    + penalty.getOffendingPlayer() + " | Division: "
                    + penalty.getAgeDivision() + " | Referee: "
                    + penalty.getReferee() + " | Impact: "
                    + penalty.getImpactScore());
        }
    }
}