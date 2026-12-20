export const demoPlan = {

    startDate: '2026-12-14',
    endDate: '2026-12-20',

    mealTypes: [
        { id: 1, name: 'Breakfast', displayOrder: 1 },
        { id: 2, name: 'Second breakfast', displayOrder: 2 },
        { id: 3, name: 'Lunch', displayOrder: 3 },
        { id: 4, name: 'Afternoon snack', displayOrder: 4 },
        { id: 5, name: 'Dinner', displayOrder: 5 }
    ],

    entries: [
        {
            id: 1,
            recipeId: 1,
            recipeName: 'Scrambled eggs',
            mealTypeId: 1,
            planDate: '2026-12-14',
            portions: 2
        },
        {
            id: 2,
            recipeId: 2,
            recipeName: 'Chicken with rice',
            mealTypeId: 3,
            planDate: '2026-12-14',
            portions: 3
        },
        {
            id: 3,
            recipeId: 3,
            recipeName: 'Pancakes',
            mealTypeId: 1,
            planDate: '2026-12-15',
            portions: 2
        },
        {
            id: 4,
            recipeId: 4,
            recipeName: 'Tomato soup',
            mealTypeId: 3,
            planDate: '2026-12-16',
            portions: 1
        },
        {
            id: 5,
            recipeId: 5,
            recipeName: 'Caesar salad',
            mealTypeId: 5,
            planDate: '2026-12-17',
            portions: 2
        },
        {
            id: 6,
            recipeId: 6,
            recipeName: 'Greek yogurt',
            mealTypeId: 2,
            planDate: '2026-12-18',
            portions: 1
        },
        {
            id: 7,
            recipeId: 7,
            recipeName: 'Oatmeal',
            mealTypeId: 1,
            planDate: '2026-12-19',
            portions: 1
        },
        {
            id: 8,
            recipeId: 8,
            recipeName: 'Protein shake',
            mealTypeId: 1,
            planDate: '2026-12-19',
            portions: 1
        },
        {
            id: 9,
            recipeId: 9,
            recipeName: 'Spaghetti',
            mealTypeId: 3,
            planDate: '2026-12-19',
            portions: 4
        },
        {
            id: 10,
            recipeId: 10,
            recipeName: 'Fruit salad',
            mealTypeId: 4,
            planDate: '2026-12-20',
            portions: 2
        }
    ]
}