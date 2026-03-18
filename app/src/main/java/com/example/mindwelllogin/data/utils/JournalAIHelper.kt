package com.example.mindwelllogin.data.utils

import java.util.*

data class AIInsight(val summary: String, val suggestion: String)

object JournalAIHelper {

    private val positiveWords = listOf("happy", "great", "wonderful", "productive", "good", "achieved", "calm", "serene", "peaceful", "joy", "excited", "better", "best", "love", "grateful", "accomplished", "glad", "fantastic")
    private val negativeWords = listOf("sad", "bad", "terrible", "worst", "unproductive", "fail", "hurt", "pain", "hopeless", "lonely", "angry", "frustrated", "hate", "misery", "depressed", "upset", "gloomy")
    private val tiredWords = listOf("tired", "exhausted", "sleepy", "drained", "fatigued", "burnout", "weary", "energy", "lazy", "focus", "concentrate", "concentration")
    private val anxiousWords = listOf("anxious", "worried", "scared", "fear", "nervous", "panic", "stress", "unsettled", "shaking", "tense", "pressure", "overwhelmed", "uneasy")

    private val happySummaries = listOf(
        "Your heart seems full of joy today, reflecting a beautiful state of mind.",
        "A wonderful day captured in your words, showing a truly positive spirit.",
        "You are radiating positivity and gratitude in this reflection.",
        "It's clear you've found moments of pure happiness and contentment today.",
        "Your entry glows with a sense of achievement and vibrant energy.",
        "You've embraced the day with a light heart and a constructive outlook."
    )

    private val sadSummaries = listOf(
        "You're navigating through some heavy emotions, showing great courage in your reflection.",
        "It's a difficult time, and your words reflect a deep need for gentle self-care.",
        "You've expressed some painful feelings today, acknowledging the weight you carry.",
        "Your reflection shows a somber tone, indicating a period of emotional processing.",
        "A quiet, reflective day where you've allowed yourself to feel the depth of your sadness.",
        "Today's entry captures a sense of loss or struggle that requires patience and grace."
    )

    private val stressedSummaries = listOf(
        "You are feeling the weight of many responsibilities and pressure right now.",
        "Your mind seems busy and overwhelmed by the challenges you're facing today.",
        "There's a clear sense of tension and urgency in your reflection today.",
        "You've documented a period of high intensity and significant mental strain.",
        "The stress of the day is evident, highlighting a need for a moment of peace.",
        "Your entry reflects a feeling of being pulled in many directions at once."
    )

    private val neutralSummaries = listOf(
        "You've documented your day with steady observation and a balanced perspective.",
        "A calm and grounded reflection on the events of your day.",
        "Your state of mind appears stable and centered in this entry.",
        "You've captured a moment of quiet equilibrium in your journey.",
        "A straightforward account of your day, showing a clear and focused mind.",
        "Your reflection indicates a peaceful neutrality, free from major highs or lows."
    )

    private val happyAdvices = listOf(
        "Wonderful to see you in high spirits! Share this positive energy with someone today.",
        "Your harmony is vibrant. Keep this momentum going by setting a small goal for tomorrow.",
        "Great job maintaining such a positive baseline! Document one specific thing that made you smile.",
        "Your spirit is resonating beautifully. Take a moment to truly appreciate this state of serenity.",
        "Happiness is a journey. Continue to nurture these positive roots in your digital sanctuary."
    )

    private val sadAdvices = listOf(
        "It's okay to not be okay. Allow yourself the grace to feel these emotions without judgment.",
        "Be gentle with your soul today. Healing isn't a race; it's a series of small, quiet steps.",
        "Your reflection shows strength in vulnerability. Consider a warm tea and a moment of complete rest.",
        "The clouds are temporary, but your inner light remains. Focus on one small thing that feels grounding.",
        "Healing begins with documentation. You've taken an important step by sharing your heart here."
    )

    private val stressedAdvices = listOf(
        "Breathe deeply. Your pressure is valid, but it doesn't define your entire horizon.",
        "Focus on what you can control. Let go of the rest for just a few minutes through a grounding exercise.",
        "Your digital sanctuary is here to hold this weight. Try breaking your next task into the smallest possible step.",
        "Stress is a signal to slow down. Listen to your body and find five minutes of absolute silence.",
        "You are more capable than your current anxiety suggests. Rebase your energy through deep, rhythmic breathing."
    )

    private val neutralAdvices = listOf(
        "Stability is a powerful foundation. Use this calm period to explore a new mindfulness practice.",
        "Consistency in reflection builds deep spiritual roots. Continue documenting your balanced path.",
        "A neutral mind is clear and observant. What did you notice today that usually goes unseen?",
        "Maintaining equilibrium is an achievement in itself. Stay present in this quiet, steady flow.",
        "Your journey continues with steady steps. Every reflection adds clarity to your internal energy map."
    )

    fun generateInsight(text: String, mood: String): AIInsight {
        val summary = generateSummary(mood)
        val suggestion = generateSuggestion(mood)

        return AIInsight(summary, suggestion)
    }

    private fun generateSummary(mood: String): String {
        val random = Random()
        return when (mood.uppercase()) {
            "HAPPY", "EXCITED", "SERENE" -> happySummaries[random.nextInt(happySummaries.size)]
            "SAD", "ANGRY" -> sadSummaries[random.nextInt(sadSummaries.size)]
            "STRESSED", "TURBULENT", "ANXIOUS" -> stressedSummaries[random.nextInt(stressedSummaries.size)]
            else -> neutralSummaries[random.nextInt(neutralSummaries.size)]
        }
    }

    private fun generateSuggestion(mood: String): String {
        val random = Random()
        return when (mood.uppercase()) {
            "HAPPY", "EXCITED", "SERENE" -> happyAdvices[random.nextInt(happyAdvices.size)]
            "SAD", "ANGRY" -> sadAdvices[random.nextInt(sadAdvices.size)]
            "STRESSED", "TURBULENT", "ANXIOUS" -> stressedAdvices[random.nextInt(stressedAdvices.size)]
            else -> neutralAdvices[random.nextInt(neutralAdvices.size)]
        }
    }
}
