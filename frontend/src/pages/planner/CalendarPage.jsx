import { useState } from 'react'
import './CalendarPage.css'

const mealTypes = [
    'Breakfast',
    'Second breakfast',
    'Lunch',
    'Afternoon snack',
    'Dinner'
]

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

// Formatowanie daty
function formatDate(date) {
    return date.toLocaleDateString('en-GB', {
        day: 'numeric',
        month: 'short',
        year: 'numeric'
    })
}

// Sprawdzenie, czy data jest dzisiejsza
function isToday(date) {
    const today = new Date()

    return date.getDate() === today.getDate()
        && date.getMonth() === today.getMonth()
        && date.getFullYear() === today.getFullYear()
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
                            <tr key={mealType}>

                                <th scope="row">
                                    {mealType}
                                </th>

                                {weekDays.map(day => (
                                    <td
                                        key={day.getTime()}
                                        className={isToday(day) ? 'current-day' : ''}
                                    >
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