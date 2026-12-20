package com.example.model

data class ParentCouple(
    val id: Int,
    val femaleName: String,
    val maleName: String,
    val description: String
)

data class TeamMember(
    val id: Int,
    val name: String,
    val role: String,
    var isReady: Boolean = false
)

data class KarmaTask(
    val id: Int,
    val title: String,
    val description: String,
    val badOption: String,      // 0 rupees
    val betterOption: String,  // 0.50 rupees (50 paise), 2 better = 1 level up
    val bestOption: String     // 1.00 rupee, 1 best = 1 level up instantly
)

data class LevelReward(
    val levelTransition: String,
    val rewardName: String,
    val description: String,
    val icon: String
)

object GameData {
    val parentCouples = listOf(
        ParentCouple(1, "Anisha", "Prem", "First couple: Loving and traditional guidance."),
        ParentCouple(2, "Shweta", "Dashrath", "Second couple: Wise and hardworking protectors."),
        ParentCouple(3, "Lali", "Rahul", "Third couple: Joyful and community-focused mentors."),
        ParentCouple(4, "Anisha", "Suraj", "Fourth couple: Dynamic and resilient spirits."),
        ParentCouple(5, "Romi", "Arpit", "Fifth couple: Peaceful and compassionate nurturers."),
        ParentCouple(6, "Sakshi", "Izrarul", "Sixth couple: Adventurous and harmonious partners."),
        ParentCouple(7, "Somiya", "Adarsh", "Seventh couple: Intellectual and righteous leaders."),
        ParentCouple(8, "Khushi", "Piyush", "Eighth couple: Cheerful and generous supporters."),
        ParentCouple(9, "Kriti", "Ishal", "Ninth couple: Creative and empathetic souls."),
        ParentCouple(10, "Lipi", "Anurag", "Tenth couple: Disciplined and honorable visionaries.")
    )

    val levelRewards = mapOf(
        1 to LevelReward("Level 1 → 2", "Basic Cloth", "Simple starter garment.", "👕"),
        2 to LevelReward("Level 2 → 3", "Better Cloth & Slipper (Chhapal)", "Improved cloth with traditional slippers.", "🩴"),
        3 to LevelReward("Level 3 → 4", "Fine Cloth & Cap (Topi)", "Nice outfit paired with a stylish cap.", "🧢"),
        4 to LevelReward("Level 4 → 5", "Premium Shoes & Superior Cloth", "Sturdy shoes and high-quality attire.", "👞"),
        5 to LevelReward("Level 5 → 6", "Bicycle, Garnet Tag & Garnet Dress", "Fast bicycle, garnet tag, and gender-specific garnet dress with divine voice effect!", "🚲"),
        6 to LevelReward("Level 6 → 7", "Nice Cloth & Future Magnet", "Quality cloth and a special magnet for future use.", "🧲"),
        7 to LevelReward("Level 7 → 8", "Cloth & Coat", "Elegant outfit paired with a warm coat.", "🧥"),
        8 to LevelReward("Level 8 → 9", "Cloth & Energy Pack", "Outfit and energy pack that boosts your movement speed.", "⚡"),
        9 to LevelReward("Level 9 → 10", "Amethyst Rank, Amethyst Tag & Amethyst Cloth", "Ascend to Amethyst rank with divine voice: 'Now you are an Amethyst'!", "💎")
    )

    fun getTasksForLevel(level: Int): List<KarmaTask> {
        val baseTasks = listOf(
            KarmaTask(
                1,
                "Water Conservation",
                "You notice a leaking tap running continuously.",
                "Ignore it completely (Bad - ₹0)",
                "Turn it off properly (Better - 50 paise)",
                "Repair the pipe and install a water filter (Best - ₹1)"
            ),
            KarmaTask(
                2,
                "Assisting an Elder",
                "An elderly person needs help carrying heavy groceries.",
                "Walk past without noticing (Bad - ₹0)",
                "Help carry them across the road (Better - 50 paise)",
                "Escort them safely home and assist with chores (Best - ₹1)"
            ),
            KarmaTask(
                3,
                "Stray Animal Welfare",
                "A hungry stray animal is searching for food near your house.",
                "Shoo it away angrily (Bad - ₹0)",
                "Feed it leftovers (Better - 50 paise)",
                "Provide proper meals, clean water, and medical care (Best - ₹1)"
            ),
            KarmaTask(
                4,
                "Public Park Maintenance",
                "Litter is scattered across the community park bench.",
                "Throw more trash around (Bad - ₹0)",
                "Clean up the trash (Better - 50 paise)",
                "Clean up and plant beautiful flowering saplings (Best - ₹1)"
            ),
            KarmaTask(
                5,
                "Lost Wallet Discovery",
                "You find a lost wallet containing identification and cash.",
                "Keep the money for yourself (Bad - ₹0)",
                "Leave it at the local store counter (Better - 50 paise)",
                "Track down the owner and return it untouched (Best - ₹1)"
            ),
            KarmaTask(
                6,
                "Neighbor Support",
                "Your neighbor's child is struggling with schoolwork.",
                "Mock their struggle (Bad - ₹0)",
                "Encourage them gently (Better - 50 paise)",
                "Spend hours tutoring them for free (Best - ₹1)"
            ),
            KarmaTask(
                7,
                "Exam & Work Integrity",
                "You have an opportunity to cheat on an important test.",
                "Cheat shamelessly (Bad - ₹0)",
                "Rely solely on your own preparation (Better - 50 paise)",
                "Study honestly and help your peers understand the subject (Best - ₹1)"
            ),
            KarmaTask(
                8,
                "Community Tree Planting",
                "A barren patch of soil needs attention.",
                "Pave over it with concrete (Bad - ₹0)",
                "Water the dry soil (Better - 50 paise)",
                "Plant and nurture multiple fruit-bearing trees (Best - ₹1)"
            ),
            KarmaTask(
                9,
                "Teamwork & Fairness",
                "A team member made a mistake on a group assignment.",
                "Blame them publicly (Bad - ₹0)",
                "Ignore the mistake (Better - 50 paise)",
                "Help them correct the error and share credit fairly (Best - ₹1)"
            ),
            KarmaTask(
                10,
                "Charity & Kindness",
                "A community charity drive is seeking volunteers.",
                "Refuse to donate or participate (Bad - ₹0)",
                "Donate a small amount (Better - 50 paise)",
                "Volunteer actively and organize a donation camp (Best - ₹1)"
            )
        )
        return baseTasks.map { task ->
            task.copy(
                title = "Level $level: ${task.title}",
                description = "Level $level: ${task.description}"
            )
        }
    }
}
