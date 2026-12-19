import { useState } from 'react'
import { demoPlan } from './demoPlan'
import './CalendarPage.css'

// Wyznaczenie poniedziałku danego tygodnia
function getMonday(date) {
    const monday = new Date(date)
    const day = monday.getDay()

    const difference = day === 0 ? -6 : 1 - day

    monday.setDate(monday.getDate() + difference)

    return monday
}

// Dodawanie określonej liczby dni
function addDays(date, days) {
    const result = new Date(date)

    result.setDate(result.getDate() + days)

    return result
}

// Formatowanie daty do wyświetlenia
function formatDate(date) {
    return date.toLocaleDateString('en-GB', {
        day: 'numeric',
        month: 'short',
        year: 'numeric'
    })
}

// Format daty zgodny z backendem
function formatApiDate(date) {
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')

    return `${year}-${month}-${day}`
}

// Sprawdzenie, czy data jest dzisiejsza
function isToday(date) {
    return formatApiDate(date) === formatApiDate(new Date())
}

// Karta pojedynczego posiłku
function MealCard({ meal }) {
    return (
        <div className="meal-card">

            <div className="meal-card-name">
                {meal.recipeName}
            </div>

            <div className="meal-card-portions">
                {meal.portions}
                {meal.portions === 1 ? ' portion' : ' portions'}
            </div>

        </div>
    )
}

export default function CalendarPage() {

    const [weekStart, setWeekStart] = useState(
        () => getMonday(new Date())
    )

    const weekEnd = addDays(weekStart, 6)

    const weekDays = Array.from(
        { length: 7 },
        (_, index) => addDays(weekStart, index)
    )

    // Tymczasowe dane testowe
    const mealTypes = demoPlan.mealTypes
    const entries = demoPlan.entries

    // Pobieranie posiłków dla konkretnej komórki
    function getMealsForCell(date, mealTypeId) {
        const formattedDate = formatApiDate(date)

        return entries.filter(entry =>
            entry.planDate === formattedDate &&
            entry.mealTypeId === mealTypeId
        )
    }

    function previousWeek() {
        setWeekStart(current => addDays(current, -7))
    }

    function nextWeek() {
        setWeekStart(current => addDays(current, 7))
    }

    function currentWeek() {
        setWeekStart(getMonday(new Date()))
    }

    return (
        <div className="calendar-page">

            <h1>Calendar</h1>

            <div className="calendar-navigation">

                <button
                    onClick={previousWeek}
                    aria-label="Previous week"
                >
                    ←
                </button>

                <h2>
                    {formatDate(weekStart)} – {formatDate(weekEnd)}
                </h2>

                <button
                    onClick={nextWeek}
                    aria-label="Next week"
                >
                    →
                </button>

                <button onClick={currentWeek}>
                    Today
                </button>

            </div>

            <div className="calendar-container">

                <table className="calendar-table">

                    <thead>
                        <tr>
                            <th scope="col">Meal</th>

                            {weekDays.map(day => (
                                <th
                                    key={day.getTime()}
                                    scope="col"
                                    className={isToday(day) ? 'current-day' : ''}
                                >
                                    <div>
                                        {day.toLocaleDateString('en-GB', {
                                            weekday: 'short'
                                        })}
                                    </div>

                                    <div>
                                        {day.getDate()}
                                    </div>
                                </th>
                            ))}
                        </tr>
                    </thead>

                    <tbody>
                        {mealTypes.map(mealType => (
                            <tr key={mealType.id}>

                                <th scope="row">
                                    {mealType.name}
                                </th>

                                {weekDays.map(day => (
                                    <td
                                        key={day.getTime()}
                                        className={isToday(day) ? 'current-day' : ''}
                                    >
                                        <div className="meal-list">

                                            {getMealsForCell(day, mealType.id)
                                                .map(meal => (
                                                    <MealCard
                                                        key={meal.id}
                                                        meal={meal}
                                                    />
                                                ))}

                                        </div>
                                    </td>
                                ))}

                            </tr>
                        ))}
                    </tbody>

                </table>

            </div>

        </div>
    )
}