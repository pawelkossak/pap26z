package pl.edu.pw.mealplanner.planner;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import pl.edu.pw.mealplanner.planner.dto.MealPlanEntryResponse;
import pl.edu.pw.mealplanner.planner.dto.MealTypeResponse;
import pl.edu.pw.mealplanner.planner.dto.WeeklyPlanResponse;
import pl.edu.pw.mealplanner.user.User;
import pl.edu.pw.mealplanner.user.UserRepository;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MealPlanService {

    private final MealPlanEntryRepository mealPlanEntryRepository;
    private final MealTypeRepository mealTypeRepository;
    private final UserRepository userRepository;

    // F07 - pobieranie tygodniowego planu posiłków
    @Transactional(readOnly = true)
    public WeeklyPlanResponse getWeeklyPlan(LocalDate date) {

        User user = currentUser();

        LocalDate startDate = date.with(DayOfWeek.MONDAY);
        LocalDate endDate = startDate.plusDays(6);

        List<MealTypeResponse> mealTypes = mealTypeRepository.findAllByOrderByDisplayOrderAsc()
                .stream()
                .map(MealTypeResponse::from)
                .toList();

        List<MealPlanEntry> entries = mealPlanEntryRepository.findMealsInDateRange(
                user.getId(), startDate, endDate);

        Map<Long, String> recipeNames = getRecipeNames(user.getId(), entries);

        List<MealPlanEntryResponse> meals = entries.stream()
                .map(entry -> MealPlanEntryResponse.from(
                        entry,
                        recipeNames.get(entry.getRecipeId())))
                .toList();

        return new WeeklyPlanResponse(
                startDate, endDate, mealTypes, meals);
    }

    private Map<Long, String> getRecipeNames(
            Long userId, List<MealPlanEntry> entries) {

        if (entries.isEmpty()) {
            return Map.of();
        }

        List<Long> recipeIds = entries.stream()
                .map(MealPlanEntry::getRecipeId)
                .distinct()
                .toList();

        return mealPlanEntryRepository.findRecipeNames(userId, recipeIds)
                .stream()
                .collect(Collectors.toMap(
                        recipe -> recipe.getId(),
                        recipe -> recipe.getName()));
    }

    private User currentUser() {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Brak zalogowanego użytkownika");
        }

        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Nieznany użytkownik"));
    }
}