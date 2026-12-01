import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

public class GuessingGame {

    private static final Scanner scanner = new Scanner(System.in);
    private static final Random random = new Random();
    private static final ArrayList<String> roundSummaries = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("=====================================");
        System.out.println("      WELCOME TO NUMBER GUESSING     ");
        System.out.println("=====================================");

        int round = 0;
        int wins = 0;
        boolean playAgain = true;

        while (playAgain) {
            round++;
            int[] settings = chooseDifficulty();   // {max range, max attempts}
            boolean won = playRound(round, settings[0], settings[1]);
            if (won) wins++;

            playAgain = askPlayAgain();
        }

        System.out.println("\n========== FINAL SCORE ==========");
        for (String s : roundSummaries) {
            System.out.println(s);
        }
        System.out.println("Rounds played: " + round + " | Won: " + wins + " | Lost: " + (round - wins));
        System.out.println("Thanks for playing. Goodbye!");
    }

    // Bonus: difficulty levels
    private static int[] chooseDifficulty() {
        System.out.println("\nChoose difficulty:");
        System.out.println("  1. Easy   (1-50,  10 attempts)");
        System.out.println("  2. Medium (1-100,  7 attempts)");
        System.out.println("  3. Hard   (1-200,  5 attempts)");
        while (true) {
            System.out.print("Enter 1, 2 or 3: ");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1": return new int[]{50, 10};
                case "2": return new int[]{100, 7};
                case "3": return new int[]{200, 5};
                default:  System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private static boolean playRound(int round, int max, int maxAttempts) {
        int secret = random.nextInt(max) + 1;
        int attempts = 0;

        System.out.println("\n--- Round " + round + " ---");
        System.out.println("I'm thinking of a number between 1 and " + max + ". You have " + maxAttempts + " attempts.");

        while (attempts < maxAttempts) {
            System.out.print("Attempt " + (attempts + 1) + "/" + maxAttempts + " - Your guess: ");
            String input = scanner.nextLine().trim();

            int guess;
            try {
                guess = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
                continue;   // invalid input does not use up an attempt
            }
            if (guess < 1 || guess > max) {
                System.out.println("Guess must be between 1 and " + max + ".");
                continue;
            }

            attempts++;

            if (guess == secret) {
                System.out.println("Correct!");
                roundSummaries.add("Round " + round + " - guessed in " + attempts + " attempts");
                return true;
            } else if (guess > secret) {
                System.out.println("Too High!");
            } else {
                System.out.println("Too Low!");
            }
        }

        System.out.println("You Lost! The number was " + secret + ".");
        roundSummaries.add("Round " + round + " - lost (number was " + secret + ")");
        return false;
    }

    private static boolean askPlayAgain() {
        while (true) {
            System.out.print("\nPlay again? (yes/no): ");
            String answer = scanner.nextLine().trim().toLowerCase();
            if (answer.equals("yes") || answer.equals("y")) return true;
            if (answer.equals("no") || answer.equals("n")) return false;
            System.out.println("Please type yes or no.");
        }
    }
}