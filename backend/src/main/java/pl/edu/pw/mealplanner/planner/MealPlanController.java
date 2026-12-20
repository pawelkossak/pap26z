package pl.edu.pw.mealplanner.planner;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import pl.edu.pw.mealplanner.planner.dto.WeeklyPlanResponse;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/planner")
@RequiredArgsConstructor
public class MealPlanController {

    private final MealPlanService mealPlanService;

    // F07 - pobieranie tygodniowego planu posiłków
    @GetMapping("/week")
    public WeeklyPlanResponse getWeeklyPlan(
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        return mealPlanService.getWeeklyPlan(date);
    }
}