package pl.edu.pw.mealplanner.ingredient.dto;

import pl.edu.pw.mealplanner.ingredient.Unit;

public record UnitResponse(Long id, String name, String abbreviation) {
    public static UnitResponse from(Unit unit) {
        return new UnitResponse(unit.getId(), unit.getName(), unit.getAbbreviation());
    }
}