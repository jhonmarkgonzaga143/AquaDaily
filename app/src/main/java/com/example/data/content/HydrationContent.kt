package com.example.data.content

enum class ArticleCategory {
    BENEFITS,
    NEEDS,
    SIGNS,
    HABITS
}

data class HealthArticle(
    val id: String,
    val category: ArticleCategory,
    val title: String,
    val cardSubtitle: String,
    val intro: String,
    val detailedExplanation: List<String>,
    val recommendations: List<String>,
    val disclaimerNote: String
)

data class HydrationTip(
    val id: Int,
    val title: String,
    val body: String,
    val tag: String
)

data class QuizQuestion(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class FaqItem(
    val id: Int,
    val question: String,
    val answer: String
)

object HydrationContent {

    val articles: List<HealthArticle> = listOf(
        HealthArticle(
            id = "benefits",
            category = ArticleCategory.BENEFITS,
            title = "Benefits of Drinking Water",
            cardSubtitle = "Helps your body function better.",
            intro = "Water makes up roughly 55% to 60% of an adult's body weight and supports nearly every cellular, digestive, and circulatory process.",
            detailedExplanation = listOf(
                "Staying consistently hydrated helps regulate internal body temperature through perspiration and circulation, lubricates joints and connective tissues, and transports nutrients and oxygen across cells.",
                "Even mild fluid deficits can leave people feeling sluggish or less focused during routine mental tasks. Maintaining steady fluid intake throughout the day supports normal kidney filtration and healthy digestion."
            ),
            recommendations = listOf(
                "Drink water steadily across morning, afternoon, and evening instead of trying to catch up all at once.",
                "Pair water with water-rich foods like cucumbers, oranges, melons, and leafy greens.",
                "Keep a clean glass or reusable bottle within arm's reach at your desk or workspace."
            ),
            disclaimerNote = "Educational wellness information only. Individual hydration plans for medical conditions should be discussed with a healthcare professional."
        ),
        HealthArticle(
            id = "how_much",
            category = ArticleCategory.NEEDS,
            title = "How Much Water Do You Need?",
            cardSubtitle = "Daily needs vary by person and routine.",
            intro = "There is no single rigid number of glasses that fits everyone. Fluid requirements shift naturally from person to person and day to day.",
            detailedExplanation = listOf(
                "While general wellness guidelines often reference around 2 to 3 liters of total fluids per day from beverages and moisture-rich foods, your actual requirement depends on your age, body size, physical activity level, ambient temperature, humidity, diet, and overall health.",
                "About 20% of daily fluid intake typically comes from foods such as soups, fruits, and vegetables, with the remaining share coming from water and other beverages. Thirst cues and pale straw-colored urine are practical everyday signals for most healthy adults."
            ),
            recommendations = listOf(
                "Adjust your personal goal in AquaDaily Settings if you exercise intensely, spend time in warm climates, or have different daily needs.",
                "Increase fluids gradually before, during, and after heavy physical exertion or hot weather.",
                "Consult a clinician if you have kidney, heart, or endocrine conditions that require specific fluid limits."
            ),
            disclaimerNote = "AquaDaily helps you track personal habits and does not prescribe medical fluid targets."
        ),
        HealthArticle(
            id = "signs",
            category = ArticleCategory.SIGNS,
            title = "Signs of Dehydration",
            cardSubtitle = "Thirst, fatigue, dry mouth, dark urine.",
            intro = "Recognizing early cues that your body needs fluids helps you rehydrate comfortably before mild fluid loss affects your day.",
            detailedExplanation = listOf(
                "Common everyday signals of needing more fluids include noticeable thirst, a dry or sticky mouth, darker yellow urine, reduced urination frequency, mild tiredness, or difficulty concentrating.",
                "These everyday signs can also overlap with other factors like lack of sleep, caffeine intake, or warm environments. Observing patterns over the day rather than relying on a single sign provides better context."
            ),
            recommendations = listOf(
                "Respond promptly to thirst by sipping water rather than ignoring it during busy tasks.",
                "Check general hydration cues such as light, pale yellow urine and comfortable energy levels.",
                "Seek prompt medical care for severe symptoms such as dizziness, confusion, rapid heartbeat, or inability to keep fluids down."
            ),
            disclaimerNote = "This app is an educational habit tracker and cannot diagnose dehydration or any medical condition."
        ),
        HealthArticle(
            id = "tips",
            category = ArticleCategory.HABITS,
            title = "Tips to Drink More Water",
            cardSubtitle = "Carry a reusable bottle and set cues.",
            intro = "Building lasting hydration habits works best when drinking water feels effortless and connected to routines you already follow.",
            detailedExplanation = listOf(
                "Habit stacking—pairing a glass of water with existing daily anchors like waking up, brewing morning coffee, eating lunch, or returning from a walk—removes the need to rely solely on memory.",
                "Gentle reminders and visible progress tracking also reinforce consistency without overwhelming your schedule."
            ),
            recommendations = listOf(
                "Carry an insulated reusable bottle you enjoy using when commuting or running errands.",
                "Add natural flavor with lemon slices, cucumber, mint, or berries if you prefer variety without added sugar.",
                "Enable balanced daytime reminders in AquaDaily Settings during your active waking hours."
            ),
            disclaimerNote = "Steady, comfortable habits beat extreme short-term challenges."
        )
    )

    val tips: List<HydrationTip> = listOf(
        HydrationTip(1, "Morning Refresh", "Drinking a glass of water after waking helps replenish fluids lost overnight through breathing and perspiration.", "Routine"),
        HydrationTip(2, "Keep It Visible", "Placing a filled glass or reusable bottle in your line of sight makes you far more likely to sip regularly.", "Habit"),
        HydrationTip(3, "Eat Your Water", "Water-rich produce like watermelon, cucumber, strawberries, and lettuce contribute meaningful fluids alongside vitamins.", "Nutrition"),
        HydrationTip(4, "Pace Your Sips", "Sipping smaller amounts steadily throughout the day is gentler on digestion than drinking a large volume all at once.", "Science"),
        HydrationTip(5, "Adjust for Heat", "Warm, humid, or high-altitude environments increase fluid loss even when you do not notice heavy sweating.", "Environment"),
        HydrationTip(6, "Exercise Hydration", "Drinking water before, during, and after workouts helps replace sweat losses and supports comfortable recovery.", "Fitness"),
        HydrationTip(7, "Natural Infusions", "Try infusing plain water with fresh citrus, mint leaves, or sliced cucumber for crisp flavor without added sugars.", "Flavor"),
        HydrationTip(8, "Habit Anchors", "Pair a glass of water with daily anchors like brushing your teeth, finishing a meeting, or preparing meals.", "Habit"),
        HydrationTip(9, "Focus & Alertness", "Even mild fluid deficits can reduce alertness and mood, so a glass of water is a great afternoon pick-me-up.", "Wellness"),
        HydrationTip(10, "Check Urine Color", "Pale straw-colored urine generally signals comfortable hydration, while darker amber often means it is time for fluids.", "Awareness"),
        HydrationTip(11, "Balance Caffeine", "Moderate coffee and tea still contribute to daily fluids, though alternating them with plain water keeps intake balanced.", "Myth Busting"),
        HydrationTip(12, "Travel Prep", "Dry airplane cabins and long drives increase moisture loss; pack an empty bottle to refill past security.", "Travel"),
        HydrationTip(13, "Don't Overdo It", "Drinking excessive amounts in a short span is unnecessary and can dilute electrolytes—listen to thirst and pace evenly.", "Safety"),
        HydrationTip(14, "Mealtime Balance", "Sipping water during meals supports swallowing and digestion without interfering with stomach acid for healthy adults.", "Digestion"),
        HydrationTip(15, "Bedtime Comfort", "Taper heavy fluid intake right before sleep if nighttime trips wake you up, focusing earlier in the day instead.", "Sleep"),
        HydrationTip(16, "Dry Winter Air", "Indoor heating during winter lowers humidity and increases unnoticed fluid loss through breathing.", "Season"),
        HydrationTip(17, "Personalize Your Goal", "Your daily target is unique—customize your AquaDaily goal whenever your activity level or season changes.", "Personal"),
        HydrationTip(18, "Celebrate Consistency", "Steady daily progress matters more than perfection; small sips add up over weeks and months.", "Mindset")
    )

    val quizBank: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = 1,
            question = "Why is water essential for your body every day?",
            options = listOf(
                "A. It only quenches thirst temporarily",
                "B. It regulates temperature, transports nutrients, and supports organs",
                "C. It replaces the need for all solid food",
                "D. It is only needed during hot summer months"
            ),
            correctIndex = 1,
            explanation = "Water supports temperature regulation, nutrient transport, joint lubrication, and healthy organ function year-round."
        ),
        QuizQuestion(
            id = 2,
            question = "Which statement best describes daily water needs?",
            options = listOf(
                "A. Everyone medically requires exactly 8 identical glasses",
                "B. Needs vary with age, activity, climate, diet, and health",
                "C. Only athletes need to track hydration",
                "D. Drinking water once a day at dinner is ideal"
            ),
            correctIndex = 1,
            explanation = "Individual hydration needs depend on body size, physical activity, environment, diet, and personal health."
        ),
        QuizQuestion(
            id = 3,
            question = "Which is a common early sign that you may need more fluids?",
            options = listOf(
                "A. Pale straw-colored urine",
                "B. Dry mouth, fatigue, and darker yellow urine",
                "C. Feeling energized after a walk",
                "D. Normal appetite at lunchtime"
            ),
            correctIndex = 1,
            explanation = "Thirst, dry mouth, mild tiredness, and darker yellow urine are common everyday cues to drink fluids."
        ),
        QuizQuestion(
            id = 4,
            question = "What is the healthiest way to consume your daily water?",
            options = listOf(
                "A. Drink your entire daily goal right before bed",
                "B. Skip water all morning and drink 2 liters at once",
                "C. Sip steadily throughout the day",
                "D. Only drink water when exercising"
            ),
            correctIndex = 2,
            explanation = "Spacing fluid intake evenly across the day helps your body absorb and utilize water comfortably."
        ),
        QuizQuestion(
            id = 5,
            question = "Roughly what portion of daily fluid intake often comes from foods?",
            options = listOf(
                "A. About 0% — food contains no water",
                "B. About 20% from fruits, vegetables, and soups",
                "C. About 90% from bread and crackers",
                "D. 100% if you eat salad"
            ),
            correctIndex = 1,
            explanation = "Moisture-rich foods like fruits, vegetables, yogurt, and soups commonly supply around 20% of daily fluids."
        ),
        QuizQuestion(
            id = 6,
            question = "Does moderate coffee or tea count toward daily hydration?",
            options = listOf(
                "A. No, caffeine instantly removes all water from the body",
                "B. Yes, moderate coffee and tea contribute to daily fluid intake",
                "C. Only iced tea counts, never hot tea",
                "D. They count as negative glasses"
            ),
            correctIndex = 1,
            explanation = "In moderate amounts, coffee and tea still provide net fluid, though plain water remains a great primary choice."
        ),
        QuizQuestion(
            id = 7,
            question = "How does physical exercise affect hydration needs?",
            options = listOf(
                "A. You need less water because muscles store it",
                "B. You lose fluids through sweat and usually need extra water",
                "C. Exercise has no effect on fluid balance",
                "D. You should avoid drinking water after workouts"
            ),
            correctIndex = 1,
            explanation = "Sweating during exercise increases fluid loss, so drinking water before, during, and after activity helps replenish it."
        ),
        QuizQuestion(
            id = 8,
            question = "Can drinking far too much water very quickly be harmful?",
            options = listOf(
                "A. No, more water is always better without any limit",
                "B. Yes, excessive rapid intake can dilute blood sodium levels",
                "C. Only if the water is cold",
                "D. Only if you drink from a reusable bottle"
            ),
            correctIndex = 1,
            explanation = "Drinking extreme volumes rapidly can overwhelm kidney excretion and dilute electrolytes, so balanced pacing is best."
        ),
        QuizQuestion(
            id = 9,
            question = "Is it generally okay for healthy adults to drink water with meals?",
            options = listOf(
                "A. No, water stops digestion completely",
                "B. Yes, sipping water with meals helps swallowing and digestion",
                "C. Water turns solid food toxic",
                "D. Only sparkling water is safe with meals"
            ),
            correctIndex = 1,
            explanation = "For healthy individuals, water during meals aids chewing, swallowing, and moving food smoothly through digestion."
        ),
        QuizQuestion(
            id = 10,
            question = "How can mild dehydration affect cognitive performance?",
            options = listOf(
                "A. It sharpens memory and focus",
                "B. It can reduce concentration, alertness, and mood",
                "C. It only affects leg muscles",
                "D. It has zero impact on the brain"
            ),
            correctIndex = 1,
            explanation = "Studies show even mild fluid deficits can cause sluggishness, headaches, and reduced concentration."
        ),
        QuizQuestion(
            id = 11,
            question = "Which simple habit makes it easiest to drink more water daily?",
            options = listOf(
                "A. Hiding water bottles out of sight",
                "B. Carrying a reusable bottle and linking sips to daily routines",
                "C. Waiting until you feel dizzy to drink",
                "D. Guessing your intake once a month"
            ),
            correctIndex = 1,
            explanation = "Keeping water visible and pairing sips with existing habits like waking up or meals builds lasting consistency."
        ),
        QuizQuestion(
            id = 12,
            question = "Why might you still need steady fluids during cold winter weather?",
            options = listOf(
                "A. Dry indoor heating and cold air increase respiratory moisture loss",
                "B. Water freezes inside the bloodstream",
                "C. Sweat glands work twice as hard only in snow",
                "D. You actually need zero fluids in winter"
            ),
            correctIndex = 0,
            explanation = "Heated indoor air and breathing cold, dry air still cause steady fluid loss even when thirst cues feel weaker."
        )
    )

    val faqs: List<FaqItem> = listOf(
        FaqItem(
            id = 1,
            question = "Why is water important?",
            answer = "Water is essential for nearly every function in your body. It helps regulate body temperature, carries nutrients and oxygen to cells, cushions joints, protects sensitive tissues, and supports digestion and kidney waste removal."
        ),
        FaqItem(
            id = 2,
            question = "How much water should I drink each day?",
            answer = "There is no single fixed amount that applies universally to everyone. Daily fluid needs vary depending on age, body size, activity level, climate, diet, and personal health. While many healthy adults aim for roughly 2 to 3 liters of total fluids from drinks and water-rich foods, listen to your thirst and adjust your AquaDaily goal to fit your lifestyle."
        ),
        FaqItem(
            id = 3,
            question = "Can I drink too much water?",
            answer = "Yes. Although uncommon, drinking very large amounts of water in a short period can overwhelm the kidneys and dilute sodium in the bloodstream (hyponatremia). Sip steadily across the day rather than forcing extreme volumes."
        ),
        FaqItem(
            id = 4,
            question = "What are the signs of dehydration?",
            answer = "Everyday signs that you may need fluids include thirst, dry mouth or lips, darker yellow urine, less frequent urination, mild fatigue, headache, or trouble focusing. Seek medical care if you experience severe dizziness, confusion, or persistent inability to keep fluids down."
        ),
        FaqItem(
            id = 5,
            question = "Does coffee or tea count?",
            answer = "Yes, in moderate amounts. Caffeinated beverages like coffee and tea still provide net hydration for regular drinkers, and herbal teas contribute directly to fluid intake. Plain water remains an ideal zero-sugar everyday baseline."
        ),
        FaqItem(
            id = 6,
            question = "Is it okay to drink water during meals?",
            answer = "Yes. For healthy people, drinking moderate amounts of water during meals does not harm digestion; in fact, it helps soften food, aids swallowing, and supports the breakdown and absorption of nutrients."
        ),
        FaqItem(
            id = 7,
            question = "When should I drink water?",
            answer = "Aim to drink water consistently throughout your waking hours—such as a glass after waking up, before or alongside meals, before and after physical activity, and whenever you feel thirsty. Tapering large amounts right before bed can help prevent sleep interruptions."
        ),
        FaqItem(
            id = 8,
            question = "Does drinking water improve concentration?",
            answer = "Maintaining good hydration helps support normal alertness, mood, and focus. Research indicates that even mild fluid loss can make tasks feel harder and contribute to sluggishness or mild headaches, so staying hydrated helps you feel your best."
        ),
        FaqItem(
            id = 9,
            question = "Do I need more water when exercising?",
            answer = "Yes. Physical activity raises body heat and causes fluid loss through sweat. Drinking water before starting, sipping during longer sessions, and rehydrating afterward helps replace what you lost."
        ),
        FaqItem(
            id = 10,
            question = "What happens if I forget to drink water?",
            answer = "Forgetting occasionally usually leads to mild thirst, tiredness, dry mouth, or darker urine—signals from your body to catch up gradually. Enabling gentle daytime reminders in AquaDaily Settings helps keep your routine steady without stress."
        )
    )
}
