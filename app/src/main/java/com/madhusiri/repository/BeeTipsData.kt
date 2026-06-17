package com.madhusiri.repository

import com.madhusiri.model.BeeTip
import com.madhusiri.model.TipCategory

object BeeTipsData {
    val tips = listOf(
        BeeTip(
            id = "1",
            title = "Spinosad – Safe Choice",
            description = "Derived from soil bacteria, Spinosad targets only specific pests. Apply in the evening when bees return to hives. Residue dries quickly and becomes non-toxic within hours.",
            category = TipCategory.PESTICIDE,
            isSafe = true
        ),
        BeeTip(
            id = "2",
            title = "Neem Oil – Nature's Shield",
            description = "Cold-pressed neem oil disrupts pest hormones without harming adult bees. Mix with water and a small amount of dish soap. Best applied early morning or evening.",
            category = TipCategory.PESTICIDE,
            isSafe = true
        ),
        BeeTip(
            id = "3",
            title = "Kaolin Clay Spray",
            description = "Physical barrier that coats plants making them unpalatable to pests. Completely inert and non-toxic to bees, birds, and beneficial insects. Wash off before harvest.",
            category = TipCategory.PESTICIDE,
            isSafe = true
        ),
        BeeTip(
            id = "4",
            title = "Avoid Neonicotinoids",
            description = "Imidacloprid, clothianidin, thiamethoxam are systemic — they enter pollen and nectar. Even sub-lethal doses impair bee navigation and memory. These are a leading cause of colony collapse.",
            category = TipCategory.PESTICIDE,
            isSafe = false
        ),
        BeeTip(
            id = "5",
            title = "Pyrethroids – High Risk",
            description = "Synthetic pyrethroids (cypermethrin, deltamethrin) are extremely toxic to bees on contact. Residues persist on flowers for 24-48 hours. Never spray on flowering crops.",
            category = TipCategory.PESTICIDE,
            isSafe = false
        ),
        BeeTip(
            id = "6",
            title = "Golden Rule: Spray at Dusk",
            description = "Bees are most active between 7 AM–5 PM. Spray after 6 PM when foragers return home. Night temperatures help spray settle quickly, reducing drift to nearby flowers.",
            category = TipCategory.TIMING,
            isSafe = true
        ),
        BeeTip(
            id = "7",
            title = "Check Bloom Before Spraying",
            description = "Walk the field before spraying. If you see 3+ bees per minute on flowers, postpone until blooming is complete. Bees actively visiting flowers are at maximum risk.",
            category = TipCategory.TIMING,
            isSafe = true
        ),
        BeeTip(
            id = "8",
            title = "Alert Beekeepers First",
            description = "Use Madhu-Siri to send a spray alert at least 4 hours before you begin. Beekeepers can close hive entrances, protecting the colony during your spray window.",
            category = TipCategory.TIMING,
            isSafe = true
        ),
        BeeTip(
            id = "9",
            title = "Plant Bee Corridors",
            description = "Leave field margins with native wildflowers (marigold, sunflower, coriander). These corridors give bees alternative foraging zones and increase your crop pollination by 15-25%.",
            category = TipCategory.HABITAT,
            isSafe = true
        ),
        BeeTip(
            id = "10",
            title = "Water Sources Matter",
            description = "Bees need water. Place shallow trays with pebbles and water near hives. This prevents bees from collecting contaminated irrigation water near sprayed fields.",
            category = TipCategory.HABITAT,
            isSafe = true
        ),
        BeeTip(
            id = "11",
            title = "Bees Boost Your Yield",
            description = "A single beehive within 500m can increase crop yields by 20-30%. Cucumbers, sunflowers, mustard, and fruit trees all benefit enormously from bee pollination. Protect them, and they protect your harvest.",
            category = TipCategory.GENERAL,
            isSafe = true
        ),
        BeeTip(
            id = "12",
            title = "Read the Label",
            description = "Every pesticide label in India has a bee hazard symbol (🐝). Look for 'Caution: Hazardous to bees' in Telugu, Hindi or Kannada on the packaging before purchase.",
            category = TipCategory.GENERAL,
            isSafe = true
        )
    )
}
