package com.example.data.content

enum class ChallengeCategory(val displayName: String, val shortHint: String) {
    HYDRATION_KNOWLEDGE(
        displayName = "Hydration Knowledge",
        shortHint = "Learn how water supports your body"
    ),
    HEALTHY_HABITS(
        displayName = "Healthy Habits",
        shortHint = "Practical everyday wellness routines"
    ),
    CONSISTENCY(
        displayName = "Consistency",
        shortHint = "Build steady, sustainable tracking"
    ),
    WEEKLY_PROGRESS(
        displayName = "Weekly Progress",
        shortHint = "Understand your trends and goals"
    )
}

data class DailyChallengeQuestion(
    val id: String,
    val title: String,
    val shortDescription: String,
    val category: ChallengeCategory,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class WeeklyChallengeDefinition(
    val id: String,
    val title: String,
    val description: String,
    val targetCount: Int,
    val unitLabel: String
)

data class AchievementDefinition(
    val id: String,
    val title: String,
    val description: String,
    val requirementLabel: String
)

object DailyChallengeContent {

    const val WEEKLY_TRACK_5_DAYS = "weekly_track_5_days"
    const val WEEKLY_3_CHALLENGES = "weekly_3_challenges"
    const val WEEKLY_REVIEW_HISTORY = "weekly_review_history"
    const val WEEKLY_GOAL_ROUTINE = "weekly_goal_routine"

    const val ACH_FIRST_DROP = "first_drop"
    const val ACH_GROWING_HABIT = "growing_habit"
    const val ACH_SEVEN_DAY_TRACKER = "seven_day_tracker"
    const val ACH_KNOWLEDGE_EXPLORER = "knowledge_explorer"
    const val ACH_QUIZ_MASTER = "quiz_master"
    const val ACH_PROGRESS_CHAMPION = "progress_champion"

    val weeklyChallenges: List<WeeklyChallengeDefinition> = listOf(
        WeeklyChallengeDefinition(
            id = WEEKLY_TRACK_5_DAYS,
            title = "Five-Day Check-In",
            description = "Track your water intake on 5 days this week.",
            targetCount = 5,
            unitLabel = "days"
        ),
        WeeklyChallengeDefinition(
            id = WEEKLY_3_CHALLENGES,
            title = "Curious Learner",
            description = "Complete 3 daily educational challenges this week.",
            targetCount = 3,
            unitLabel = "challenges"
        ),
        WeeklyChallengeDefinition(
            id = WEEKLY_REVIEW_HISTORY,
            title = "Weekly Reflection",
            description = "Review your weekly hydration history in My Progress.",
            targetCount = 1,
            unitLabel = "visit"
        ),
        WeeklyChallengeDefinition(
            id = WEEKLY_GOAL_ROUTINE,
            title = "Steady Routine",
            description = "Meet your personal daily tracking goal on 4 days this week.",
            targetCount = 4,
            unitLabel = "goals"
        )
    )

    val achievements: List<AchievementDefinition> = listOf(
        AchievementDefinition(
            id = ACH_FIRST_DROP,
            title = "First Drop",
            description = "You logged your very first water entry in AquaDaily.",
            requirementLabel = "Log 1 water entry"
        ),
        AchievementDefinition(
            id = ACH_GROWING_HABIT,
            title = "Growing Habit",
            description = "Your healthy routine took root with 3 consecutive goal days.",
            requirementLabel = "Reach a 3-day growing streak"
        ),
        AchievementDefinition(
            id = ACH_SEVEN_DAY_TRACKER,
            title = "Seven-Day Tracker",
            description = "A full week of meeting your personal hydration goal.",
            requirementLabel = "Reach a 7-day growing streak"
        ),
        AchievementDefinition(
            id = ACH_KNOWLEDGE_EXPLORER,
            title = "Knowledge Explorer",
            description = "Completed 3 daily hydration challenges to build your know-how.",
            requirementLabel = "Complete 3 Daily Challenges"
        ),
        AchievementDefinition(
            id = ACH_QUIZ_MASTER,
            title = "Quiz Master",
            description = "Scored 80% or higher on the 10-question Health Quiz.",
            requirementLabel = "Score 80%+ on Health Quiz"
        ),
        AchievementDefinition(
            id = ACH_PROGRESS_CHAMPION,
            title = "Progress Champion",
            description = "Completed 10 daily goals or finished all weekly challenges.",
            requirementLabel = "10 goal days or all 4 weekly activities"
        )
    )

    // 32 original, evidence-based offline educational questions across all 4 categories
    val questionBank: List<DailyChallengeQuestion> = listOf(
        // --- HYDRATION KNOWLEDGE (10) ---
        DailyChallengeQuestion(
            id = "hk_01",
            title = "Body Water Balance",
            shortDescription = "Explore how much of the adult human body is made of water.",
            category = ChallengeCategory.HYDRATION_KNOWLEDGE,
            prompt = "Approximately what percentage of an average adult human body is made up of water?",
            options = listOf("About 25%", "About 40%", "About 60%", "About 85%"),
            correctIndex = 2,
            explanation = "Water makes up roughly 55% to 60% of an average adult's body weight, supporting circulation, temperature control, and nutrient transport."
        ),
        DailyChallengeQuestion(
            id = "hk_02",
            title = "Early Thirst Signals",
            shortDescription = "Recognize subtle signs that your body wants more fluids.",
            category = ChallengeCategory.HYDRATION_KNOWLEDGE,
            prompt = "Which of the following is one of the earliest gentle signs of mild dehydration?",
            options = listOf(
                "Pale straw-colored urine",
                "Dry mouth and mild fatigue",
                "Suddenly improved sprint speed",
                "Lower resting heart rate"
            ),
            correctIndex = 1,
            explanation = "Dry mouth, slight tiredness, or darker yellow urine are common early cues to sip water steadily."
        ),
        DailyChallengeQuestion(
            id = "hk_03",
            title = "Focus & Cognition",
            shortDescription = "Understand the link between hydration and mental clarity.",
            category = ChallengeCategory.HYDRATION_KNOWLEDGE,
            prompt = "How can even mild dehydration (1–2% body fluid loss) affect daily work or study?",
            options = listOf(
                "It has no measurable effect on mood",
                "It can lower attention, mood, and short-term memory",
                "It doubles reading speed",
                "It eliminates the need for sleep"
            ),
            correctIndex = 1,
            explanation = "Even mild fluid loss can make tasks feel harder by reducing alertness, concentration, and overall mood."
        ),
        DailyChallengeQuestion(
            id = "hk_04",
            title = "Hydrating Foods",
            shortDescription = "Not all daily fluid comes from a glass.",
            category = ChallengeCategory.HYDRATION_KNOWLEDGE,
            prompt = "Roughly what share of daily fluid intake typically comes from water-rich foods like fruits and vegetables?",
            options = listOf("0%", "About 20%", "About 70%", "About 95%"),
            correctIndex = 1,
            explanation = "For most people, around 20% of daily fluid intake comes from foods such as cucumber, watermelon, oranges, tomatoes, and soups."
        ),
        DailyChallengeQuestion(
            id = "hk_05",
            title = "Urine Color Check",
            shortDescription = "A simple, practical check for hydration status.",
            category = ChallengeCategory.HYDRATION_KNOWLEDGE,
            prompt = "Which urine color generally indicates comfortable, healthy hydration for most adults?",
            options = listOf(
                "Dark amber or brown",
                "Deep bright orange",
                "Pale straw or light yellow",
                "Neon green"
            ),
            correctIndex = 2,
            explanation = "Pale straw-yellow typically signals good fluid balance. Consistently dark urine may mean you need more fluids."
        ),
        DailyChallengeQuestion(
            id = "hk_06",
            title = "Safe Hydration Limits",
            shortDescription = "Why balanced intake matters more than overdrinking.",
            category = ChallengeCategory.HYDRATION_KNOWLEDGE,
            prompt = "Why is drinking extreme amounts of water in a very short time NOT recommended?",
            options = listOf(
                "Water loses oxygen in the stomach",
                "It can dilute blood sodium levels dangerously",
                "It stops digestion permanently",
                "It causes instant muscle growth"
            ),
            correctIndex = 1,
            explanation = "Overdrinking rapidly can dilute sodium in the bloodstream (hyponatremia). Steady, moderate sipping toward your personal goal is safest."
        ),
        DailyChallengeQuestion(
            id = "hk_07",
            title = "Temperature Regulation",
            shortDescription = "Learn how water keeps your body cool.",
            category = ChallengeCategory.HYDRATION_KNOWLEDGE,
            prompt = "What is the primary way water helps cool your body on a warm day?",
            options = listOf(
                "Evaporation of sweat from the skin",
                "Slowing down breathing to zero",
                "Freezing inside the bloodstream",
                "Blocking all sunlight automatically"
            ),
            correctIndex = 0,
            explanation = "When sweat evaporates from your skin, it carries away excess heat. Replacing that lost fluid keeps cooling efficient."
        ),
        DailyChallengeQuestion(
            id = "hk_08",
            title = "Joint Comfort",
            shortDescription = "How hydration supports everyday movement.",
            category = ChallengeCategory.HYDRATION_KNOWLEDGE,
            prompt = "How does staying hydrated help support healthy joints?",
            options = listOf(
                "It turns cartilage into bone",
                "It helps maintain joint cartilage and lubricating synovial fluid",
                "It replaces the need for stretching",
                "It shortens tendons"
            ),
            correctIndex = 1,
            explanation = "Joint cartilage and synovial fluid contain a high proportion of water, helping cushion and lubricate everyday motion."
        ),
        DailyChallengeQuestion(
            id = "hk_09",
            title = "Electrolyte Basics",
            shortDescription = "What helps water move where cells need it?",
            category = ChallengeCategory.HYDRATION_KNOWLEDGE,
            prompt = "What role do electrolytes like sodium and potassium play alongside water?",
            options = listOf(
                "They replace all dietary protein",
                "They help regulate fluid balance and nerve/muscle signaling",
                "They prevent water absorption",
                "They are only found in candy"
            ),
            correctIndex = 1,
            explanation = "Electrolytes help balance fluids inside and outside cells and support normal nerve and muscle function, usually met through normal meals."
        ),
        DailyChallengeQuestion(
            id = "hk_10",
            title = "Coffee & Tea Myth",
            shortDescription = "Do everyday caffeinated drinks count toward hydration?",
            category = ChallengeCategory.HYDRATION_KNOWLEDGE,
            prompt = "For regular drinkers, how do moderate amounts of plain coffee or unsweetened tea affect hydration?",
            options = listOf(
                "They cause severe fluid loss every cup",
                "They still contribute positively to daily fluid intake",
                "They cancel out two full glasses of water",
                "They contain zero water"
            ),
            correctIndex = 1,
            explanation = "Coffee and tea are mostly water, and moderate intake still counts toward hydration, though plain water remains the simplest choice."
        ),

        // --- HEALTHY HABITS (8) ---
        DailyChallengeQuestion(
            id = "hh_01",
            title = "Morning Reset",
            shortDescription = "Start the day hydrated after overnight rest.",
            category = ChallengeCategory.HEALTHY_HABITS,
            prompt = "Why is drinking a glass of water shortly after waking up a helpful habit?",
            options = listOf(
                "It replaces breakfast completely",
                "It gently replenishes overnight fluid loss from breathing",
                "It lowers body temperature below normal",
                "It prevents you from needing water until dinner"
            ),
            correctIndex = 1,
            explanation = "You naturally lose moisture overnight through breathing and skin evaporation. A morning glass starts your day gently refreshed."
        ),
        DailyChallengeQuestion(
            id = "hh_02",
            title = "Steady Pacing",
            shortDescription = "Compare sipping steadily vs. chugging at night.",
            category = ChallengeCategory.HEALTHY_HABITS,
            prompt = "Which drinking pattern best supports comfort, absorption, and restful sleep?",
            options = listOf(
                "Saving the entire daily goal for right before bed",
                "Sipping small amounts steadily throughout the day",
                "Skipping water during work hours",
                "Drinking only once at noon"
            ),
            correctIndex = 1,
            explanation = "Spreading fluids evenly across waking hours helps your body maintain balance without waking you frequently at night."
        ),
        DailyChallengeQuestion(
            id = "hh_03",
            title = "Natural Flavor Boost",
            shortDescription = "Make plain water more enjoyable without added sugar.",
            category = ChallengeCategory.HEALTHY_HABITS,
            prompt = "What is a simple, sugar-free way to add refreshing flavor to plain water?",
            options = listOf(
                "Mixing in three tablespoons of syrup",
                "Infusing with slices of lemon, cucumber, or mint leaves",
                "Adding table salt to every glass",
                "Boiling it with caramel"
            ),
            correctIndex = 1,
            explanation = "Fresh citrus, cucumber, berries, or mint give water a crisp aroma and taste without extra sugars or calories."
        ),
        DailyChallengeQuestion(
            id = "hh_04",
            title = "Water With Meals",
            shortDescription = "Separate fact from myth about drinking while eating.",
            category = ChallengeCategory.HEALTHY_HABITS,
            prompt = "What does evidence say about sipping water during meals for most healthy people?",
            options = listOf(
                "It dangerously stops stomach acid from working",
                "It is safe and can actually aid swallowing and digestion",
                "It prevents vitamins from entering the body",
                "It doubles calorie content of food"
            ),
            correctIndex = 1,
            explanation = "Moderate water with meals supports swallowing, helps break down food, and keeps digestion moving smoothly."
        ),
        DailyChallengeQuestion(
            id = "hh_05",
            title = "Active Day Hydration",
            shortDescription = "Adjust gently when exercising or outdoors.",
            category = ChallengeCategory.HEALTHY_HABITS,
            prompt = "When you plan a brisk walk or workout in warm weather, what is a smart habit?",
            options = listOf(
                "Avoid all water until the next morning",
                "Drink a little before, during if needed, and after activity",
                "Double your entire daily goal in five minutes",
                "Only drink sugary energy drinks"
            ),
            correctIndex = 1,
            explanation = "Gradually drinking before and after exercise—and sipping to thirst during longer sessions—helps replace sweat safely."
        ),
        DailyChallengeQuestion(
            id = "hh_06",
            title = "Reusable Bottle Care",
            shortDescription = "Keep your everyday water bottle fresh and clean.",
            category = ChallengeCategory.HEALTHY_HABITS,
            prompt = "How often should you wash a reusable water bottle used daily?",
            options = listOf(
                "Once a month is enough",
                "Daily with warm soapy water, including the lid and spout",
                "Only when it changes color",
                "Never, if it only holds water"
            ),
            correctIndex = 1,
            explanation = "Moisture around lids and spouts can collect bacteria quickly. A quick daily wash with warm soapy water keeps it hygienic."
        ),
        DailyChallengeQuestion(
            id = "hh_07",
            title = "Cold Weather Fluids",
            shortDescription = "Winter air can be surprisingly drying.",
            category = ChallengeCategory.HEALTHY_HABITS,
            prompt = "Why do people sometimes forget to hydrate in cold weather?",
            options = listOf(
                "The body stops using water in winter",
                "Thirst cues can feel blunted even though dry heated air increases moisture loss",
                "Cold air adds water to your lungs",
                "Winter clothes absorb drinking water"
            ),
            correctIndex = 1,
            explanation = "Indoor heating and crisp winter air dry out your airways, and cool temperatures can dampen thirst signals."
        ),
        DailyChallengeQuestion(
            id = "hh_08",
            title = "Travel & Airplanes",
            shortDescription = "Stay comfortable during long trips.",
            category = ChallengeCategory.HEALTHY_HABITS,
            prompt = "Why is sipping water especially helpful during a flight?",
            options = listOf(
                "Airplane cabin air typically has very low humidity",
                "Flights freeze water bottles",
                "Cabin pressure stops kidneys from working",
                "Seatbelts increase sweating constantly"
            ),
            correctIndex = 0,
            explanation = "Aircraft cabins have noticeably drier air than most indoor spaces, so bringing a refillable bottle helps you stay comfortable."
        ),

        // --- CONSISTENCY (7) ---
        DailyChallengeQuestion(
            id = "cs_01",
            title = "Habit Stacking",
            shortDescription = "Pair water with routines you already do every day.",
            category = ChallengeCategory.CONSISTENCY,
            prompt = "What is an effective example of 'habit stacking' for hydration?",
            options = listOf(
                "Waiting until you remember randomly at midnight",
                "Drinking a small glass right after brushing your teeth each morning",
                "Setting 40 loud alarms every hour",
                "Skipping tracking whenever you are busy"
            ),
            correctIndex = 1,
            explanation = "Linking a glass of water to an existing anchor—like brushing teeth or starting lunch—makes the habit effortless over time."
        ),
        DailyChallengeQuestion(
            id = "cs_02",
            title = "Visual Cues",
            shortDescription = "Design your environment for easy wins.",
            category = ChallengeCategory.CONSISTENCY,
            prompt = "Which simple desk setup encourages consistent sipping during work or study?",
            options = listOf(
                "Keeping your water bottle inside a closed backpack",
                "Placing a filled glass or bottle within easy sight and reach",
                "Hiding cups in another room",
                "Relying strictly on memory for 8 hours"
            ),
            correctIndex = 1,
            explanation = "Visual reminders reduce friction: when a filled glass sits right beside you, you naturally sip more regularly."
        ),
        DailyChallengeQuestion(
            id = "cs_03",
            title = "Bouncing Back",
            shortDescription = "Keep perspective if you miss a tracking day.",
            category = ChallengeCategory.CONSISTENCY,
            prompt = "What is the healthiest mindset if you miss your hydration goal one day?",
            options = listOf(
                "Quit tracking for the rest of the month",
                "Drink twice as much the next day to 'make up' for it",
                "Resume your normal, realistic daily goal the next morning",
                "Lower your goal to zero"
            ),
            correctIndex = 2,
            explanation = "Never try to 'double up' after a missed day. Real wellness comes from returning calmly to your steady routine."
        ),
        DailyChallengeQuestion(
            id = "cs_04",
            title = "Quick-Log Accuracy",
            shortDescription = "Log in the moment to keep records effortless.",
            category = ChallengeCategory.CONSISTENCY,
            prompt = "When is the easiest time to log a glass of water in AquaDaily?",
            options = listOf(
                "Right when you finish or pour it, using a one-tap preset",
                "By guessing your total three weeks later",
                "Only on Sundays",
                "Only after drinking two liters at once"
            ),
            correctIndex = 0,
            explanation = "One-tap logging right as you drink keeps your daily ring and Water Plant accurate without mental guesswork."
        ),
        DailyChallengeQuestion(
            id = "cs_05",
            title = "Gentle Reminders",
            shortDescription = "Make notifications work with your schedule.",
            category = ChallengeCategory.CONSISTENCY,
            prompt = "How should you configure hydration reminders so they stay helpful instead of annoying?",
            options = listOf(
                "Leave them running at 3:00 AM",
                "Limit reminders to your comfortable waking window and spacing",
                "Trigger a reminder every 2 minutes",
                "Set conflicting alarms on five devices"
            ),
            correctIndex = 1,
            explanation = "Setting start and end hours during your active day turns reminders into gentle, welcome nudges that protect your sleep."
        ),
        DailyChallengeQuestion(
            id = "cs_06",
            title = "Right-Sized Serving",
            shortDescription = "Match your app serving size to your real cup.",
            category = ChallengeCategory.CONSISTENCY,
            prompt = "Why is customizing your glass serving size (e.g., 250 ml vs. 350 ml) useful?",
            options = listOf(
                "It magically changes the volume of your bottle",
                "It matches your actual cup so tracking glasses feels natural and accurate",
                "It disables your daily goal",
                "It requires an internet connection"
            ),
            correctIndex = 1,
            explanation = "Aligning the app's serving size with the mug or bottle you actually use reduces math and makes daily logging faster."
        ),
        DailyChallengeQuestion(
            id = "cs_07",
            title = "Why Growing Streaks Work",
            shortDescription = "Small daily actions compound like a growing plant.",
            category = ChallengeCategory.CONSISTENCY,
            prompt = "What makes tracking consecutive goal days effective for building habits?",
            options = listOf(
                "It forces extreme water consumption",
                "It visualizes steady daily follow-through and motivates calm consistency",
                "It replaces medical checkups",
                "It deletes past history automatically"
            ),
            correctIndex = 1,
            explanation = "Seeing your growing streak reminds you that steady, moderate everyday care builds lasting habits."
        ),

        // --- WEEKLY PROGRESS (7) ---
        DailyChallengeQuestion(
            id = "wp_01",
            title = "Personalized Goals",
            shortDescription = "One size does not fit everyone.",
            category = ChallengeCategory.WEEKLY_PROGRESS,
            prompt = "Which factor can naturally change a person's daily fluid needs?",
            options = listOf(
                "Favorite phone wallpaper color",
                "Climate, activity level, body size, and overall health",
                "Day of the alphabet",
                "Wi-Fi signal strength"
            ),
            correctIndex = 1,
            explanation = "Individual hydration needs vary with body size, weather, exercise, diet, and medical guidance—which is why your goal is customizable."
        ),
        DailyChallengeQuestion(
            id = "wp_02",
            title = "Spotting Weekday Patterns",
            shortDescription = "Use your weekly bar chart to learn about your routine.",
            category = ChallengeCategory.WEEKLY_PROGRESS,
            prompt = "What is the main benefit of checking your Monday–Sunday hydration bar chart?",
            options = listOf(
                "Finding which days (like busy weekdays or weekends) tend to dip so you can adjust gently",
                "Comparing yourself harshly against strangers online",
                "Trying to drink the highest possible volume every single hour",
                "Erasing low days from memory"
            ),
            correctIndex = 0,
            explanation = "Your weekly chart highlights real-life rhythms—like drinking less on weekends—helping you place a bottle or reminder where it helps most."
        ),
        DailyChallengeQuestion(
            id = "wp_03",
            title = "Understanding Averages",
            shortDescription = "Look beyond a single day's total.",
            category = ChallengeCategory.WEEKLY_PROGRESS,
            prompt = "Why is your weekly daily average often more informative than a single day's intake?",
            options = listOf(
                "It hides whether you ever logged water",
                "It smooths out one unusually busy day to show your true ongoing trend",
                "It is always double your goal",
                "It only counts Mondays"
            ),
            correctIndex = 1,
            explanation = "Looking at your weekly average gives a realistic, encouraging picture of your overall habit even if one day was hectic."
        ),
        DailyChallengeQuestion(
            id = "wp_04",
            title = "Realistic Goal Stepping",
            shortDescription = "Adjust your target gradually when starting out.",
            category = ChallengeCategory.WEEKLY_PROGRESS,
            prompt = "If you currently average 1,100 ml/day and want to reach 2,000 ml/day, what is a smart approach?",
            options = listOf(
                "Jump straight to 4,500 ml tomorrow",
                "Increase gradually—for example by one extra glass per day each week",
                "Never change your routine at all",
                "Skip tracking until you hit 2,000 ml"
            ),
            correctIndex = 1,
            explanation = "Gradual, realistic steps feel comfortable and make it far more likely your new hydration habit will stick long term."
        ),
        DailyChallengeQuestion(
            id = "wp_05",
            title = "Goal Line Clarity",
            shortDescription = "Hitting 100% is already a complete success.",
            category = ChallengeCategory.WEEKLY_PROGRESS,
            prompt = "In AquaDaily, what happens once you reach 100% of your personal daily hydration goal?",
            options = listOf(
                "You must reach 200% to unlock blooming",
                "Your daily goal is complete, your plant blooms, and your streak day counts",
                "Your water log resets to zero immediately",
                "You lose your previous week's data"
            ),
            correctIndex = 1,
            explanation = "Reaching 100% of your personal target is completely sufficient. AquaDaily never pushes excessive drinking beyond your goal."
        ),
        DailyChallengeQuestion(
            id = "wp_06",
            title = "Offline Privacy",
            shortDescription = "Your wellness records belong to you.",
            category = ChallengeCategory.WEEKLY_PROGRESS,
            prompt = "Where are your AquaDaily hydration logs, streaks, and challenge results stored?",
            options = listOf(
                "Posted automatically to public social media",
                "Locally on your Android device in an offline SQLite database",
                "Shared with third-party ad brokers",
                "Deleted every time you close the app"
            ),
            correctIndex = 1,
            explanation = "AquaDaily works 100% offline with local SQLite storage—no accounts, logins, or cloud tracking required."
        ),
        DailyChallengeQuestion(
            id = "wp_07",
            title = "When to Consult a Pro",
            shortDescription = "Respecting personal health guidance.",
            category = ChallengeCategory.WEEKLY_PROGRESS,
            prompt = "Who should rely on a doctor's personalized fluid recommendation rather than general guidelines?",
            options = listOf(
                "Only marathon runners",
                "Anyone with kidney, heart, or medical conditions that affect fluid balance",
                "Only people who live near the ocean",
                "No one—everyone needs the exact same amount"
            ),
            correctIndex = 1,
            explanation = "Certain heart, kidney, or endocrine conditions require tailored fluid limits. Always follow your healthcare professional's advice."
        )
    )

    fun questionById(id: String): DailyChallengeQuestion? =
        questionBank.firstOrNull { it.id == id }
}
