// Pobieranie tygodniowego planu posiłków

export async function getWeeklyPlan(date, signal) {

    const response = await fetch(
        `/api/planner/week?date=${encodeURIComponent(date)}`,
        {
            method: 'GET',
            headers: {
                'Accept': 'application/json'
            },
            signal
        }
    )

    if (response.status === 401) {
        throw new Error('You must be logged in.')
    }

    if (response.status === 403) {
        throw new Error('Access denied. Please sign in.')
    }

    if (!response.ok) {
        throw new Error(
            `Failed to load the weekly plan (${response.status}).`
        )
    }

    return response.json()
}