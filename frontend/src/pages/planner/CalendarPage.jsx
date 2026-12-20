import { useState, useEffect } from 'react'
import { useSearchParams } from 'react-router-dom'
import { getWeeklyPlan } from '../../api/plannerApi'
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

// Tabela tygodniowego kalendarza
function CalendarTable({ weekDays, mealTypes, entries }) {

  function getMealsForCell(date, mealTypeId) {
    const formattedDate = formatApiDate(date)

    return entries.filter(entry =>
      entry.planDate === formattedDate &&
      entry.mealTypeId === mealTypeId
    )
  }

  return (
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
  )
}

// Pobieranie danych z backendu
function WeeklyPlan({ date, weekDays }) {

  const [plan, setPlan] = useState(null)
  const [error, setError] = useState(null)

  useEffect(() => {

    const controller = new AbortController()

    async function loadPlan() {
      try {
        const data = await getWeeklyPlan(
          date,
          controller.signal
        )

        if (!controller.signal.aborted) {
          setPlan(data)
        }

      } catch (err) {
        if (!controller.signal.aborted) {
          setError(err.message)
        }
      }
    }

    loadPlan()

    return () => controller.abort()

  }, [date])

  if (error) {
    return (
      <div className="calendar-error" role="alert">
        {error}
      </div>
    )
  }

  if (!plan) {
    return (
      <div className="calendar-loading" role="status">
        Loading weekly plan...
      </div>
    )
  }

  return (
    <CalendarTable
      weekDays={weekDays}
      mealTypes={plan.mealTypes}
      entries={plan.entries}
    />
  )
}

// Główny komponent kalendarza
export default function CalendarPage() {

  const [searchParams] = useSearchParams()

  const demoMode =
    import.meta.env.DEV && searchParams.get('demo') === '1'

  const [weekStart, setWeekStart] = useState(
    () => demoMode
      ? new Date(`${demoPlan.startDate}T12:00:00`)
      : getMonday(new Date())
  )

  const weekEnd = addDays(weekStart, 6)

  const weekDays = Array.from(
    { length: 7 },
    (_, index) => addDays(weekStart, index)
  )

  const date = formatApiDate(weekStart)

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

      <h1>
        Calendar
        {demoMode && (
          <span className="calendar-demo">
            Demo
          </span>
        )}
      </h1>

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

      {demoMode ? (
        <CalendarTable
          weekDays={weekDays}
          mealTypes={demoPlan.mealTypes}
          entries={demoPlan.entries}
        />
      ) : (
        <WeeklyPlan
          key={date}
          date={date}
          weekDays={weekDays}
        />
      )}

    </div>
  )
}