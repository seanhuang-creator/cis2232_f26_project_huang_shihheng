package ca.hccis.penaltyTracking.bo;

import ca.hccis.penaltyTracking.jpa.entity.TacklePenalty;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

class TacklePenaltyValidationBOTest {

    @Test
    void validateTacklePenalty_futureDateNegativePlayerWrongTeam() {
        TacklePenalty penalty = new TacklePenalty();
        penalty.setDate("2099-01-01");
        penalty.setQuarter(2);
        penalty.setOffendingPlayer(-5);
        penalty.setHomeTeam("Charlottetown");
        penalty.setAwayTeam("Summerside");
        penalty.setPenalizedTeam("OtherTeam");

        ArrayList<String> errors = TacklePenaltyValidationBO.validateTacklePenalty(penalty);

        Assertions.assertEquals(3, errors.size());
        Assertions.assertTrue(errors.contains("Game date can not be in the future"));
        Assertions.assertTrue(errors.contains("Offending Player # cannot be negative"));
        Assertions.assertTrue(errors.contains("Penalized Team must be Home Team or Away Team"));
    }

}