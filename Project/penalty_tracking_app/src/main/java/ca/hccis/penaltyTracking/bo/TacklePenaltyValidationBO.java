package ca.hccis.penaltyTracking.bo;

import ca.hccis.penaltyTracking.jpa.entity.TacklePenalty;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Business validation for the Tackle Penalty entity.
 */
public class TacklePenaltyValidationBO {

    /**
     * Validate the business rules for a penalty record.
     * Business rules (not Spring validation):
     * - Game Date cannot be in the future
     * - Quarter must be between 1 and 4
     * - Offending Player # cannot be negative
     * - Home Team cannot be the same as Away Team
     * - Penalized Team must be Home Team or Away Team
     *
     * @param tacklePenalty the penalty to validate
     * @return list of validation error messages (empty if valid)
     * @author Huang Shihheng
     * @since 20260925
     */
    public static ArrayList<String> validateTacklePenalty(TacklePenalty tacklePenalty) {

        ArrayList<String> errors = new ArrayList<>();

        //Failure case first: no record to validate
        if (tacklePenalty == null) {
            errors.add("Penalty record is required");
            return errors;
        }

        String date = tacklePenalty.getDate();
        if (date == null || date.length() != 10) {
            errors.add("Game date must be 10 length");
        } else {
            try {
                LocalDate localDateGameDate = LocalDate.parse(date);
                LocalDate currentDate = LocalDate.now();
                int compareValue = localDateGameDate.compareTo(currentDate);

                if (compareValue > 0) { //current date is less than game date
                    errors.add("Game date can not be in the future");
                }
            } catch (Exception e) {
                errors.add("Could not parse game date");
            }
        }

        Integer quarter = tacklePenalty.getQuarter();
        if (quarter == null || quarter < 1 || quarter > 4) {
            errors.add("Quarter must be between 1 and 4");
        }

        //Failure case: Offending Player # cannot be negative
        Integer offendingPlayer = tacklePenalty.getOffendingPlayer();
        if (offendingPlayer != null && offendingPlayer < 0) {
            errors.add("Offending Player # cannot be negative");
        }

        //Failure case: Home Team cannot be the same as Away Team
        String homeTeam = tacklePenalty.getHomeTeam();
        String awayTeam = tacklePenalty.getAwayTeam();
        if (homeTeam != null && awayTeam != null && !homeTeam.isBlank() && !awayTeam.isBlank() && homeTeam.equalsIgnoreCase(awayTeam)) {
            errors.add("Away Team cannot be the same as Home Team");
        }

        //Failure case: Penalized Team must be Home Team or Away Team
        String penalizedTeam = tacklePenalty.getPenalizedTeam();
        if (penalizedTeam != null && !penalizedTeam.isBlank() && homeTeam != null && awayTeam != null && !homeTeam.isBlank() && !awayTeam.isBlank() && !penalizedTeam.equalsIgnoreCase(homeTeam) && !penalizedTeam.equalsIgnoreCase(awayTeam)) {
            errors.add("Penalized Team must be Home Team or Away Team");
        }

        return errors;
    }

}