package ca.hccis.penaltyTracking.controllers;

import ca.hccis.penaltyTracking.bo.TacklePenaltyBO;
import ca.hccis.penaltyTracking.bo.TacklePenaltyValidationBO;
import ca.hccis.penaltyTracking.entity.TacklePenaltyDto;
import ca.hccis.penaltyTracking.jpa.entity.CodeValue;
import ca.hccis.penaltyTracking.jpa.entity.TacklePenalty;
import ca.hccis.penaltyTracking.repositories.CodeValueRepository;
import ca.hccis.penaltyTracking.repositories.TacklePenaltyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Controller to administer the TacklePenalty crud.
 *
 * @author Huang Shihheng
 * @since 20260925
 */
@Controller
@RequestMapping("/tacklepenalty")
public class TacklePenaltyController {

    private static final Logger LOGGER = LoggerFactory.getLogger(TacklePenaltyController.class);
    private static final int CODE_TYPE_ID_PENALTY_TYPES = 2;
    private static final int CODE_TYPE_ID_AGE_DIVISIONS = 3;

    private final TacklePenaltyRepository tacklePenaltyRepository;
    private final CodeValueRepository codeValueRepository;

    @Autowired
    public TacklePenaltyController(TacklePenaltyRepository tacklePenaltyRepository, CodeValueRepository codeValueRepository) {
        this.tacklePenaltyRepository = tacklePenaltyRepository;
        this.codeValueRepository = codeValueRepository;
    }

    /**
     * Home page, show the list of penalties.
     *
     * @param model Model to add penalties and filter values to
     * @param session HttpSession to store the dropdown data
     * @return view for list
     * @author Huang Shihheng
     * @since 20260925
     */
    @RequestMapping("")
    public String home(Model model, HttpSession session) {
        populateSessionDropdowns(session);

        Iterable<TacklePenalty> penalties = tacklePenaltyRepository.findAll();
        model.addAttribute("penalties", penalties);
        model.addAttribute("penalty", new TacklePenalty());
        populateFilterDropdowns(model, session);
        model.addAttribute("selectedPenaltyType", "");
        model.addAttribute("selectedTeam", "");
        model.addAttribute("selectedReferee", "");
        model.addAttribute("selectedPenalizedTeam", "");
        return "tacklepenalty/list";
    }

    /**
     * Page to delete an entity.
     *
     * @param model Model to add penalties and messages to
     * @param id ID
     * @param session HttpSession to ensure dropdown data exists
     * @return redirect to the list page
     * @author Huang Shihheng
     * @since 20260925
     */
    @RequestMapping("/delete/{id}")
    public String delete(Model model, @PathVariable int id, HttpSession session) {
        try {
            tacklePenaltyRepository.deleteById(id);
            model.addAttribute("messageSuccess", "Penalty deleted");
        } catch (Exception e) {
            model.addAttribute("messageError", "Exception deleting penalty");
        }
        Iterable<TacklePenalty> penalties = tacklePenaltyRepository.findAll();
        model.addAttribute("penalties", penalties);
        model.addAttribute("penalty", new TacklePenalty());
        populateFilterDropdowns(model, session);
        model.addAttribute("selectedPenaltyType", "");
        model.addAttribute("selectedTeam", "");
        model.addAttribute("selectedReferee", "");
        model.addAttribute("selectedPenalizedTeam", "");
        return "tacklepenalty/list";
    }

    /**
     * Page to add new entity.
     *
     * @param model Model to add dropdown lists and empty penalty to
     * @param session HttpSession to store the dropdown data
     * @return view for add
     * @author Huang Shihheng
     * @since 20260925
     */
    @RequestMapping("/add")
    public String add(Model model, HttpSession session) {
        List<String> referees = tacklePenaltyRepository.findDistinctReferees();
        model.addAttribute("referees", referees);

        TacklePenalty tacklePenalty = new TacklePenalty();
        model.addAttribute("tacklePenalty", tacklePenalty);

        // Ensure penaltyTypes and ageDivisions are in session
        if (session.getAttribute("penaltyTypes") == null || session.getAttribute("ageDivisions") == null) {
            populateSessionDropdowns(session);
        }

        // Get distinct team names for dropdown (sorted alphabetically)
        List<String> teamNames = tacklePenaltyRepository.findAllDistinctTeamNames();
        teamNames.sort(String.CASE_INSENSITIVE_ORDER);
        model.addAttribute("teamNames", teamNames);

        return "tacklepenalty/add";
    }

    /**
     * Helper method to populate session with penalty types and age divisions.
     *
     * @param session HttpSession to store the dropdown data
     * @author Huang Shihheng
     * @since 20260925
     */
    private void populateSessionDropdowns(HttpSession session) {
        Iterable<CodeValue> codeValues = codeValueRepository.findAll();
        ArrayList<CodeValue> penaltyTypes = new ArrayList<>();
        ArrayList<CodeValue> ageDivisions = new ArrayList<>();
        for (CodeValue codeValue : codeValues) {
            if (codeValue.getId().getCodeTypeId() == CODE_TYPE_ID_PENALTY_TYPES) {
                penaltyTypes.add(codeValue);
            }
            if (codeValue.getId().getCodeTypeId() == CODE_TYPE_ID_AGE_DIVISIONS) {
                ageDivisions.add(codeValue);
            }
        }
        penaltyTypes.sort((a, b) -> a.getId().getCodeValueSequence().compareTo(b.getId().getCodeValueSequence()));
        ageDivisions.sort((a, b) -> a.getId().getCodeValueSequence().compareTo(b.getId().getCodeValueSequence()));
        session.setAttribute("penaltyTypes", penaltyTypes);
        session.setAttribute("ageDivisions", ageDivisions);
    }

    /**
     * Page to edit.
     *
     * @param id ID
     * @param model Model to add penalty and dropdown lists to
     * @param session HttpSession to store the dropdown data
     * @return view for add or list if penalty not found
     * @author Huang Shihheng
     * @since 20260925
     */
    @RequestMapping("/edit/{id}")
    public String edit(@PathVariable int id, Model model, HttpSession session) {

        // Ensure penaltyTypes and ageDivisions are in session
        if (session.getAttribute("penaltyTypes") == null || session.getAttribute("ageDivisions") == null) {
            populateSessionDropdowns(session);
        }

        Optional<TacklePenalty> tacklePenalty = tacklePenaltyRepository.findById(id);
        if (tacklePenalty.isPresent()) {
            model.addAttribute("tacklePenalty", tacklePenalty.get());
            // Get distinct team names for dropdown (sorted alphabetically)
            List<String> teamNames = tacklePenaltyRepository.findAllDistinctTeamNames();
            teamNames.sort(String.CASE_INSENSITIVE_ORDER);
            model.addAttribute("teamNames", teamNames);

            List<String> referees = tacklePenaltyRepository.findDistinctReferees();
            model.addAttribute("referees", referees);

            return "tacklepenalty/add";
        }

        model.addAttribute("messageError", "Could not load the penalty");
        Iterable<TacklePenalty> penalties = tacklePenaltyRepository.findAll();
        model.addAttribute("penalties", penalties);
        model.addAttribute("penalty", new TacklePenalty());
        populateFilterDropdowns(model, session);
        model.addAttribute("selectedPenaltyType", "");
        model.addAttribute("selectedTeam", "");
        model.addAttribute("selectedReferee", "");
        model.addAttribute("selectedPenalizedTeam", "");
        return "tacklepenalty/list";
    }

    /**
     * Submit method that processes add and edit and any form submission.
     *
     * @param model Model to add errors and dropdown lists to
     * @param request HttpServletRequest to access the session
     * @param tacklePenalty what is being added or modified
     * @param bindingResult Result of validation
     * @return add with errors or tacklepenalty list
     * @author Huang Shihheng
     * @since 20260925
     */
    @RequestMapping("/submit")
    public String submit(Model model, HttpServletRequest request, @Valid @ModelAttribute("tacklePenalty") TacklePenalty tacklePenalty, BindingResult bindingResult) {
        boolean valid = true;

        //Business validation
        ArrayList<String> validationErrors = TacklePenaltyValidationBO.validateTacklePenalty(tacklePenalty);
        if (validationErrors.size() > 0) {
            valid = false;
        }

        if (!valid || bindingResult.hasErrors()) {
            LOGGER.debug("Validation error");
            for (ObjectError error : bindingResult.getAllErrors()) {
                LOGGER.debug("{}-{}-{}", error.getObjectName(), error.toString(), error.getDefaultMessage());
            }
            tacklePenalty.setImpactScore(0.0);
            if (tacklePenalty.getHomeTeam() != null && tacklePenalty.getHomeTeam().equalsIgnoreCase(tacklePenalty.getAwayTeam())) {
                tacklePenalty.setAwayTeam(null);
            }
            model.addAttribute("tacklePenalty", tacklePenalty);

            // Ensure penaltyTypes and ageDivisions are in session
            if (request.getSession().getAttribute("penaltyTypes") == null || request.getSession().getAttribute("ageDivisions") == null) {
                populateSessionDropdowns(request.getSession());
            }

            // Get distinct team names for dropdown (sorted alphabetically)
            List<String> teamNames = tacklePenaltyRepository.findAllDistinctTeamNames();
            teamNames.sort(String.CASE_INSENSITIVE_ORDER);
            model.addAttribute("teamNames", teamNames);

            List<String> referees = tacklePenaltyRepository.findDistinctReferees();
            model.addAttribute("referees", referees);

            model.addAttribute("businessValidationErrors", validationErrors);
            return "tacklepenalty/add";
        }

        //Calculate the impact score before saving.
        TacklePenaltyBO.calculateImpactScore(tacklePenalty);
        tacklePenaltyRepository.save(tacklePenalty);
        return "redirect:/tacklepenalty";
    }

    /**
     * Combined Search / Filter for the list page.
     * Four optional filters: Penalty Type, Team, Referee Name, Penalized Team.
     * Team means homeTeam OR awayTeam.
     *
     * @param model Model to add penalties and selected filter values to
     * @param session HttpSession to ensure dropdown data exists
     * @param penaltyType Penalty Type selected, blank means ignore
     * @param team Team selected, blank means ignore
     * @param referee Referee selected, blank means ignore
     * @param penalizedTeam Penalized Team selected, blank means ignore
     * @return view for list
     * @author Huang Shihheng
     * @since 20261204
     */
    @RequestMapping("/search")
    public String search(Model model, HttpSession session,
                         @RequestParam(value = "penaltyType", required = false) String penaltyType,
                         @RequestParam(value = "team", required = false) String team,
                         @RequestParam(value = "referee", required = false) String referee,
                         @RequestParam(value = "penalizedTeam", required = false) String penalizedTeam) {

        //Failure case first: no filter selected, show full list
        if (isBlank(penaltyType) && isBlank(team) && isBlank(referee) && isBlank(penalizedTeam)) {
            return "redirect:/tacklepenalty";
        }

        //Normalize null to empty string and trim
        if (penaltyType == null) {
            penaltyType = "";
        }
        if (team == null) {
            team = "";
        }
        if (referee == null) {
            referee = "";
        }
        if (penalizedTeam == null) {
            penalizedTeam = "";
        }
        penaltyType = penaltyType.trim();
        team = team.trim();
        referee = referee.trim();
        penalizedTeam = penalizedTeam.trim();

        //Success path: filter with all selected conditions (AND)
        List<TacklePenalty> penalties = tacklePenaltyRepository.findByFilter(penaltyType, team, referee, penalizedTeam);

        model.addAttribute("penalties", penalties);
        model.addAttribute("penalty", new TacklePenalty());
        populateFilterDropdowns(model, session);
        model.addAttribute("selectedPenaltyType", penaltyType);
        model.addAttribute("selectedTeam", team);
        model.addAttribute("selectedReferee", referee);
        model.addAttribute("selectedPenalizedTeam", penalizedTeam);
        LOGGER.debug("searched for penaltyType:{}, team:{}, referee:{}, penalizedTeam:{}", penaltyType, team, referee, penalizedTeam);
        return "tacklepenalty/list";
    }

    /**
     * Page to edit all records at once.
     *
     * @param model Model to add the list edit form to
     * @return view for list edit
     * @author Huang Shihheng
     * @since 20260925
     */
    @RequestMapping("/list/edit")
    public String showListEditForm(Model model) {
        TacklePenaltyDto tacklePenaltyForm = new TacklePenaltyDto();

        Iterable<TacklePenalty> penalties = tacklePenaltyRepository.findAll();
        ArrayList<TacklePenalty> tempList = new ArrayList<>();
        for (TacklePenalty current : penalties) {
            tempList.add(current);
        }
        tacklePenaltyForm.setPenalties(tempList);
        model.addAttribute("form", tacklePenaltyForm);
        return "tacklepenalty/listedit";
    }

    /**
     * Submit all the edited records.
     *
     * @param form Form with all edited penalties
     * @param bindingResult Result of validation
     * @param model Model to add the refreshed form to
     * @return view for list edit
     * @author Huang Shihheng
     * @since 20260925
     */
    @RequestMapping("/list/edit/submit")
    public String listEditSubmit(@Valid @ModelAttribute("form") TacklePenaltyDto form, BindingResult bindingResult, Model model) {

        // Same Entity validation as Add / Edit single submit - do not save if any row fails
        if (bindingResult.hasErrors()) {
            model.addAttribute("form", form);
            return "tacklepenalty/listedit";
        }

        //Recalculate all impact scores before saving
        form.getPenalties().forEach(TacklePenaltyBO::calculateImpactScore);

        tacklePenaltyRepository.saveAll(form.getPenalties());

        TacklePenaltyDto tacklePenaltyForm = new TacklePenaltyDto();

        Iterable<TacklePenalty> penalties = tacklePenaltyRepository.findAll();
        ArrayList<TacklePenalty> tempList = new ArrayList<>();
        for (TacklePenalty current : penalties) {
            tempList.add(current);
        }
        tacklePenaltyForm.setPenalties(tempList);
        model.addAttribute("form", tacklePenaltyForm);
        return "tacklepenalty/listedit";

    }

    /**
     * Populate the three dropdown lists for the Search / Filter box.
     * Penalty Type list stays in session from home().
     * Team list is UNION of homeTeam, awayTeam, penalizedTeam.
     * Referee list is DISTINCT referee.
     * Penalized Team list is DISTINCT penalizedTeam.
     *
     * @param model Model to add dropdown lists to
     * @param session HttpSession to ensure penaltyTypes exist
     * @author Huang Shihheng
     * @since 20261204
     */
    private void populateFilterDropdowns(Model model, HttpSession session) {
        if (session.getAttribute("penaltyTypes") == null || session.getAttribute("ageDivisions") == null) {
            populateSessionDropdowns(session);
        }

        List<String> teamNames = tacklePenaltyRepository.findAllDistinctTeamNames();
        if (teamNames == null) {
            teamNames = new ArrayList<>();
        }
        teamNames.sort(String.CASE_INSENSITIVE_ORDER);
        model.addAttribute("teamNames", teamNames);

        List<String> referees = tacklePenaltyRepository.findDistinctReferees();
        if (referees == null) {
            referees = new ArrayList<>();
        }
        referees.sort(String.CASE_INSENSITIVE_ORDER);
        model.addAttribute("referees", referees);

        List<String> penalizedTeams = tacklePenaltyRepository.findDistinctPenalizedTeams();
        if (penalizedTeams == null) {
            penalizedTeams = new ArrayList<>();
        }
        penalizedTeams.sort(String.CASE_INSENSITIVE_ORDER);
        model.addAttribute("penalizedTeams", penalizedTeams);
    }

    /**
     * Check if a filter value is blank.
     *
     * @param value Value to check
     * @return true if null or blank
     * @author Huang Shihheng
     * @since 20261204
     */
    private boolean isBlank(String value) {
        if (value == null) {
            return true;
        }
        return value.isBlank();
    }
}