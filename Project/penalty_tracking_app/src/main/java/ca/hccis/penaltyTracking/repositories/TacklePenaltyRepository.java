package ca.hccis.penaltyTracking.repositories;

import ca.hccis.penaltyTracking.jpa.entity.TacklePenalty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for TacklePenalty entity database operations.
 *
 * @author Huang Shihheng
 * @since 20260925
 */
@Repository
public interface TacklePenaltyRepository extends JpaRepository<TacklePenalty, Integer> {

    List<TacklePenalty> findByHomeTeamContaining(String name);
    List<TacklePenalty> findByAwayTeamContaining(String name);
    List<TacklePenalty> findByPenalizedTeamContaining(String name);
    List<TacklePenalty> findByRefereeContaining(String name);
    List<TacklePenalty> findByPenaltyContaining(String penalty);

    @Query("SELECT DISTINCT t.homeTeam FROM TacklePenalty t UNION " +
            "SELECT DISTINCT t.awayTeam FROM TacklePenalty t UNION " +
            "SELECT DISTINCT t.penalizedTeam FROM TacklePenalty t ORDER BY 1 ASC")
    List<String> findAllDistinctTeamNames();

    @Query("SELECT DISTINCT t.referee FROM TacklePenalty t WHERE t.referee IS NOT NULL AND t.referee != '' ORDER BY t.referee ASC")
    List<String> findDistinctReferees();

    @Query("SELECT DISTINCT t.penalizedTeam FROM TacklePenalty t WHERE t.penalizedTeam IS NOT NULL AND t.penalizedTeam != '' ORDER BY t.penalizedTeam ASC")
    List<String> findDistinctPenalizedTeams();

    /**
     * Find all penalties with date greater than or equal to the specified date.
     *
     * @param startDate The start date in 'yyyy-MM-dd' format
     * @return List of penalties on or after the start date
     * @author Huang Shihheng
     * @since 20260927
     */
    List<TacklePenalty> findByDateGreaterThanEqual(String startDate);

    /**
     * Combined filter for the list page Search / Filter.
     * Each parameter is optional. Blank means ignore that filter.
     * Team matches homeTeam OR awayTeam.
     * Other filters use exact match because they come from dropdowns.
     *
     * @param penaltyType Penalty type selected, blank means ignore
     * @param team Team selected, blank means ignore
     * @param referee Referee selected, blank means ignore
     * @param penalizedTeam Penalized team selected, blank means ignore
     * @return List of penalties matching all selected filters, ordered by id
     * @author Huang Shihheng
     * @since 20261204
     */
    @Query("SELECT t FROM TacklePenalty t " +
            "WHERE (:penaltyType IS NULL OR :penaltyType = '' OR t.penalty = :penaltyType) " +
            "AND (:team IS NULL OR :team = '' OR t.homeTeam = :team OR t.awayTeam = :team) " +
            "AND (:referee IS NULL OR :referee = '' OR t.referee = :referee) " +
            "AND (:penalizedTeam IS NULL OR :penalizedTeam = '' OR t.penalizedTeam = :penalizedTeam) " +
            "ORDER BY t.id ASC")
    List<TacklePenalty> findByFilter(@Param("penaltyType") String penaltyType,
                                     @Param("team") String team,
                                     @Param("referee") String referee,
                                     @Param("penalizedTeam") String penalizedTeam);
}