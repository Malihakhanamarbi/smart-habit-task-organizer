package service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MotivationalQuotes implements QuoteProvider {

        private final List<String> quotes;
    private final Random random;

    public MotivationalQuotes() {
        this.random = new Random();
        this.quotes = new ArrayList<>();

        quotes.add("The secret of getting ahead is getting started. - Mark Twain");
        quotes.add("Small daily improvements lead to stunning results.");
        quotes.add("Don't watch the clock; do what it does. Keep going. - Sam Levenson");
        quotes.add("Success is the sum of small efforts repeated day in and day out.");
        quotes.add("The only way to do great work is to love what you do. - Steve Jobs");
        quotes.add("Believe you can and you're halfway there. - Theodore Roosevelt");
        quotes.add("Your limitation—it's only your imagination.");
        quotes.add("Push yourself, because no one else is going to do it for you.");
        quotes.add("Great things never come from comfort zones.");
        quotes.add("Dream it. Wish it. Do it.");
        quotes.add("Stay focused and never give up on your dreams.");
        quotes.add("Hard work beats talent when talent doesn't work hard.");
        quotes.add("The future depends on what you do today. - Mahatma Gandhi");
        quotes.add("It always seems impossible until it's done. - Nelson Mandela");
        quotes.add("Act as if what you do makes a difference. It does. - William James");
        quotes.add("Discipline is the bridge between goals and accomplishment.");
        quotes.add("One habit at a time. One day at a time. You've got this!");
        quotes.add("Progress, not perfection, is what matters.");
        quotes.add("Consistency is what transforms average into excellence.");
        quotes.add("Every expert was once a beginner. Keep going!");
    }

    // INTERFACE IMPLEMENTATION: This method fulfills the QuoteProvider contract
    @Override
    public String getRandomQuote() {
        int index = random.nextInt(quotes.size());
        return quotes.get(index);
    }
}
