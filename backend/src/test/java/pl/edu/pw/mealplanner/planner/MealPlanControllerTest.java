package pl.edu.pw.mealplanner.planner;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import pl.edu.pw.mealplanner.auth.AppUserDetailsService;
import pl.edu.pw.mealplanner.config.SecurityConfig;
import pl.edu.pw.mealplanner.user.User;
import pl.edu.pw.mealplanner.user.UserRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MealPlanController.class)
@Import({
        MealPlanService.class,
        SecurityConfig.class,
        AppUserDetailsService.class
})
class MealPlanControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MealPlanEntryRepository mealPlanEntryRepository;

    @MockitoBean
    private MealTypeRepository mealTypeRepository;

    @MockitoBean
    private UserRepository userRepository;

    private User mockUser() {
        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        return user;
    }

    // Test 1 - brak zalogowanego użytkownika
    @Test
    void shouldRejectUnauthenticatedUser() throws Exception {

        mockMvc.perform(get("/api/planner/week")
                .param("date", "2026-12-23"))
                .andExpect(status().isForbidden());
    }

    // Test 2 - pusty kalendarz
    @Test
    @WithMockUser(username = "test@example.com")
    void shouldReturnEmptyWeeklyPlan() throws Exception {

        mockUser();

        when(mealTypeRepository.findAllByOrderByDisplayOrderAsc())
                .thenReturn(List.of());

        when(mealPlanEntryRepository.findMealsInDateRange(
                1L,
                LocalDate.of(2026, 12, 21),
                LocalDate.of(2026, 12, 27)))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/planner/week")
                .param("date", "2026-12-23"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.startDate").value("2026-12-21"))
                .andExpect(jsonPath("$.endDate").value("2026-12-27"))
                .andExpect(jsonPath("$.entries").isEmpty());

        verify(mealPlanEntryRepository).findMealsInDateRange(
                1L,
                LocalDate.of(2026, 12, 21),
                LocalDate.of(2026, 12, 27));

        verify(mealPlanEntryRepository, never())
                .findRecipeNames(anyLong(), anyList());
    }

    // Test 3 - zaplanowane posiłki z tym samym przepisem
    @Test
    @WithMockUser(username = "test@example.com")
    void shouldReturnPlannedMeals() throws Exception {

        User user = mockUser();

        MealType breakfast = new MealType();
        breakfast.setId(1L);
        breakfast.setName("Śniadanie");
        breakfast.setDisplayOrder(1);

        MealPlanEntry firstEntry = new MealPlanEntry();
        firstEntry.setId(10L);
        firstEntry.setUser(user);
        firstEntry.setRecipeId(7L);
        firstEntry.setMealType(breakfast);
        firstEntry.setPlanDate(LocalDate.of(2026, 12, 21));
        firstEntry.setPortions(2);

        MealPlanEntry secondEntry = new MealPlanEntry();
        secondEntry.setId(11L);
        secondEntry.setUser(user);
        secondEntry.setRecipeId(7L);
        secondEntry.setMealType(breakfast);
        secondEntry.setPlanDate(LocalDate.of(2026, 12, 22));
        secondEntry.setPortions(4);

        MealPlanEntryRepository.RecipeNameView recipe =
                mock(MealPlanEntryRepository.RecipeNameView.class);

        when(recipe.getId()).thenReturn(7L);
        when(recipe.getName()).thenReturn("Naleśniki");

        when(mealTypeRepository.findAllByOrderByDisplayOrderAsc())
                .thenReturn(List.of(breakfast));

        when(mealPlanEntryRepository.findMealsInDateRange(
                1L,
                LocalDate.of(2026, 12, 21),
                LocalDate.of(2026, 12, 27)))
                .thenReturn(List.of(firstEntry, secondEntry));

        when(mealPlanEntryRepository.findRecipeNames(1L, List.of(7L)))
                .thenReturn(List.of(recipe));

        mockMvc.perform(get("/api/planner/week")
                .param("date", "2026-12-23"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mealTypes[0].name").value("Śniadanie"))
                .andExpect(jsonPath("$.entries.length()").value(2))
                .andExpect(jsonPath("$.entries[0].recipeName").value("Naleśniki"))
                .andExpect(jsonPath("$.entries[0].portions").value(2))
                .andExpect(jsonPath("$.entries[0].planDate").value("2026-12-21"))
                .andExpect(jsonPath("$.entries[1].recipeName").value("Naleśniki"))
                .andExpect(jsonPath("$.entries[1].portions").value(4))
                .andExpect(jsonPath("$.entries[1].planDate").value("2026-12-22"));

        verify(mealPlanEntryRepository)
                .findRecipeNames(1L, List.of(7L));
    }

    // Test 4 - tydzień na przełomie roku
    @Test
    @WithMockUser(username = "test@example.com")
    void shouldReturnWeekAcrossYears() throws Exception {

        mockUser();

        when(mealTypeRepository.findAllByOrderByDisplayOrderAsc())
                .thenReturn(List.of());

        when(mealPlanEntryRepository.findMealsInDateRange(
                1L,
                LocalDate.of(2026, 12, 28),
                LocalDate.of(2027, 1, 3)))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/planner/week")
                .param("date", "2027-01-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.startDate").value("2026-12-28"))
                .andExpect(jsonPath("$.endDate").value("2027-01-03"));

        verify(mealPlanEntryRepository).findMealsInDateRange(
                1L,
                LocalDate.of(2026, 12, 28),
                LocalDate.of(2027, 1, 3));
    }
}