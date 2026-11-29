package com.example.daywell.data.repository

import com.example.daywell.domain.model.WordOfTheDay
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WordOfTheDayRepository @Inject constructor() {

    private val words = listOf(
        WordOfTheDay(
            word = "Resilient",
            pronunciation = "/rɪˈzɪljənt/",
            meaning = "Able to recover quickly and adapt well after setbacks or stress.",
            example = "Missing a single habit doesn't define you; staying resilient brings you back tomorrow."
        ),
        WordOfTheDay(
            word = "Pragmatic",
            pronunciation = "/præɡˈmætɪk/",
            meaning = "Dealing with things sensibly and realistically rather than theoretically.",
            example = "Taking a pragmatic approach to habits means starting with ten minutes, not two hours."
        ),
        WordOfTheDay(
            word = "Tenacious",
            pronunciation = "/təˈneɪʃəs/",
            meaning = "Tending to keep a firm hold on principles or goals; persistently determined.",
            example = "Being tenacious doesn't mean rushing; it means refusing to quit quietly."
        ),
        WordOfTheDay(
            word = "Lucid",
            pronunciation = "/ˈluːsɪd/",
            meaning = "Expressed clearly; mentally sharp, rational, and easy to understand.",
            example = "Morning journaling untangles messy thoughts into lucid priorities."
        ),
        WordOfTheDay(
            word = "Stoic",
            pronunciation = "/ˈstoʊɪk/",
            meaning = "Enduring hardship or inconvenience calmly without complaint.",
            example = "A stoic mindset focuses strictly on actions within your own control."
        ),
        WordOfTheDay(
            word = "Candid",
            pronunciation = "/ˈkændɪd/",
            meaning = "Truthful, straightforward, and refreshingly honest.",
            example = "Being candid with yourself about where your time goes is the first step to change."
        ),
        WordOfTheDay(
            word = "Aplomb",
            pronunciation = "/əˈplɒm/",
            meaning = "Self-confidence and composure, especially in demanding situations.",
            example = "Steady daily preparation lets you handle high-stakes moments with aplomb."
        ),
        WordOfTheDay(
            word = "Sonder",
            pronunciation = "/ˈsɒndər/",
            meaning = "The realization that every passerby is living a life as vivid and complex as your own.",
            example = "Walking through a busy street with sonder instantly softens impatience."
        ),
        WordOfTheDay(
            word = "Cognizant",
            pronunciation = "/ˈkɒɡnɪzənt/",
            meaning = "Having mindful knowledge or conscious awareness of something.",
            example = "Stay cognizant of how your late-night screen time affects your morning energy."
        ),
        WordOfTheDay(
            word = "Diligent",
            pronunciation = "/ˈdɪlɪdʒənt/",
            meaning = "Having or showing steady, careful, and conscientious effort.",
            example = "Diligent practice in the fundamentals makes advanced work feel natural."
        ),
        WordOfTheDay(
            word = "Serene",
            pronunciation = "/səˈriːn/",
            meaning = "Calm, peaceful, and untroubled within.",
            example = "A serene workspace invites deeper focus than a cluttered desk."
        ),
        WordOfTheDay(
            word = "Catalyst",
            pronunciation = "/ˈkætəlɪst/",
            meaning = "A person or small action that sparks meaningful change or progress.",
            example = "One completed morning habit often acts as a catalyst for a productive day."
        ),
        WordOfTheDay(
            word = "Articulate",
            pronunciation = "/ɑːrˈtɪkjʊlət/",
            meaning = "Able to express thoughts and ideas clearly and effectively.",
            example = "Reading daily sharpens how clearly you articulate your ideas."
        ),
        WordOfTheDay(
            word = "Poised",
            pronunciation = "/pɔɪzd/",
            meaning = "Having a composed, graceful, and self-assured manner.",
            example = "Good preparation leaves you poised even when plans shift unexpectedly."
        ),
        WordOfTheDay(
            word = "Zealous",
            pronunciation = "/ˈzɛləs/",
            meaning = "Showing great energy, passion, and devotion toward a pursuit.",
            example = "Channeling zealous energy into one focused goal beats scattering it across ten."
        ),
        WordOfTheDay(
            word = "Prudent",
            pronunciation = "/ˈpruːdənt/",
            meaning = "Acting with or showing care and thought for the future.",
            example = "Scheduling rest days into your week is a prudent way to prevent burnout."
        ),
        WordOfTheDay(
            word = "Astute",
            pronunciation = "/əˈstjuːt/",
            meaning = "Having an ability to accurately assess situations and turn them to advantage.",
            example = "An astute learner notices patterns in their energy and schedules hard work accordingly."
        ),
        WordOfTheDay(
            word = "Vivid",
            pronunciation = "/ˈvɪvɪd/",
            meaning = "Producing powerful feelings or strong, clear images in the mind.",
            example = "Keeping a vivid picture of your long-term goal makes daily effort easier."
        ),
        WordOfTheDay(
            word = "Frugal",
            pronunciation = "/ˈfruːɡəl/",
            meaning = "Simple, intentional, and sparing with resources, time, or energy.",
            example = "Being frugal with your attention protects you from endless digital noise."
        ),
        WordOfTheDay(
            word = "Nimble",
            pronunciation = "/ˈnɪmbəl/",
            meaning = "Quick and light in movement or mental thinking; adaptable.",
            example = "Staying nimble lets you adjust your routine without abandoning it altogether."
        ),
        WordOfTheDay(
            word = "Steadfast",
            pronunciation = "/ˈstɛdˌfæst/",
            meaning = "Firmly devoted and unwavering in purpose and values.",
            example = "Remaining steadfast through quiet days builds lasting character."
        ),
        WordOfTheDay(
            word = "Unprecedented",
            pronunciation = "/ʌnˈprɛsɪdɛntɪd/",
            meaning = "Never done or known before; remarkable in scale or novelty.",
            example = "Small daily improvements compound into unprecedented personal growth."
        ),
        WordOfTheDay(
            word = "Intrinsic",
            pronunciation = "/ɪnˈtrɪnzɪk/",
            meaning = "Belonging naturally; driven from within rather than external rewards.",
            example = "Habits stick longest when fueled by intrinsic curiosity rather than pressure."
        ),
        WordOfTheDay(
            word = "Tangible",
            pronunciation = "/ˈtændʒəbəl/",
            meaning = "Clear and definite; real enough to be seen, felt, or measured.",
            example = "Checking off a daily practice turns abstract goals into tangible progress."
        ),
        WordOfTheDay(
            word = "Placid",
            pronunciation = "/ˈplæsɪd/",
            meaning = "Not easily upset or excited; calm and peaceful.",
            example = "Ending the night with a book brings a placid close to a busy day."
        ),
        WordOfTheDay(
            word = "Voracious",
            pronunciation = "/vəˈreɪʃəs/",
            meaning = "Having a very eager, enthusiastic approach to learning or an activity.",
            example = "Reading twenty pages a day feeds a voracious curiosity without overwhelm."
        ),
        WordOfTheDay(
            word = "Altruistic",
            pronunciation = "/ˌæltruˈɪstɪk/",
            meaning = "Showing a selfless concern for the well-being of others.",
            example = "Taking care of your own energy makes it easier to be genuinely altruistic."
        ),
        WordOfTheDay(
            word = "Fervent",
            pronunciation = "/ˈfɜːrvənt/",
            meaning = "Having or displaying a passionate, sincere intensity.",
            example = "Quiet, fervent dedication outlasts loud bursts of short-lived motivation."
        ),
        WordOfTheDay(
            word = "Resolve",
            pronunciation = "/rɪˈzɒlv/",
            meaning = "Firm determination to follow through on a decision or goal.",
            example = "Every completed practice strengthens your inner resolve."
        ),
        WordOfTheDay(
            word = "Clarity",
            pronunciation = "/ˈklærɪti/",
            meaning = "The calm, focused state of seeing and thinking without confusion.",
            example = "Morning silence brings the clarity needed to lead your day."
        )
    )

    fun getWordOfTheDay(date: LocalDate = LocalDate.now()): WordOfTheDay {
        val dayIndex = (date.toEpochDay() % words.size).toInt().let { if (it < 0) it + words.size else it }
        return words[dayIndex]
    }
}