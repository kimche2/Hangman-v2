package Hangman;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;


public class Hangman {

    private static final Scanner SCANNER = new Scanner(System.in);
    private static final Random RANDOM = new Random();
    private static final int MAX_ERRORS = 6;
    private static final char MASK_SYMBOL = '_';
    private static final String INVALID_INPUT = "Некорректный ввод";
    private static final String GOODBYE = "До встречи!";

    public static void main(String[] args) {
        showMenu();
    }

    public static String getPlayerInput() {
        System.out.println("Введите букву");
        return SCANNER.nextLine();
    }

    public static List<String> loadWords() {

        try {
            return Files.readAllLines(Path.of("src/Hangman/words.txt"));
        } catch (IOException e) {
            List<String> reserveWords = new ArrayList<>();
            reserveWords.add("Папаня");
            reserveWords.add("Сова");
            reserveWords.add("Слон");
            reserveWords.add("Хижина");
            return reserveWords;
        }
    }

    public static String getRandomWord(List<String> words) {
        int index = RANDOM.nextInt(words.size());
        return words.get(index);
    }

    public static char[] createMask(String word) {
        char[] mask = new char[word.length()];
        for (int i = 0; i < word.length(); i++) {
            mask[i] = MASK_SYMBOL;
        }
        return mask;
    }

    public static void updateMask(char letter, String word, char[] mask) {
        for (int i = 0; i < word.length(); i++) {
            char symbol = word.charAt(i);
            if (symbol == letter) {
                mask[i] = letter;
            }
        }
    }

    public static boolean gameWon(char[] mask) {
        for (int i = 0; i < mask.length; i++) {
            if (mask[i] == MASK_SYMBOL) {
                return false;
            }
        }
        return true;
    }

    public static boolean isLose(int counter) {
        return counter == MAX_ERRORS;
    }

    public static boolean containsLetter(char letter, String word) {
        for (int i = 0; i < word.length(); i++) {
            char symbol = word.charAt(i);
            if (symbol == letter) {
                return true;
            }
        }
        return false;
    }

    public static void showGameState(int errors, char[] mask) {
        System.out.println(StringTemplates.hangman[errors]);
        System.out.println("Ошибки: " + errors);
        System.out.println(String.valueOf(mask));
    }

    public static boolean isValidInput(String letter) {

        if (letter.length() == 1) {
            char lower = Character.toLowerCase(letter.charAt(0));
            if (lower >= 'а' && lower <= 'я') {
                return true;
            }
        }
        System.out.println(INVALID_INPUT);
        return false;
    }

    public static void playGame() {
        int counter = 0;
        List<String> dictionary = loadWords();
        String randomWord = getRandomWord(dictionary).toLowerCase();
        char[] mask = createMask(randomWord);
        Set<Character> guessedLetter = new HashSet<>();
        showGameState(counter, mask);

        while (!gameWon(mask) && !isLose(counter)) {
            String input = getPlayerInput();
            if (!isValidInput(input)) {
                continue;
            }
            char lower = Character.toLowerCase(input.charAt(0));
            if (guessedLetter.contains(lower)) {
                System.out.println("Буква уже вводилась");
                continue;
            }
            guessedLetter.add(lower);
            if (containsLetter(lower, randomWord)) {
                updateMask(lower, randomWord, mask);
            } else {
                counter++;
            }

            showGameState(counter, mask);
        }
        showResult(mask);
    }

    public static void showResult(char[] mask) {
        if (gameWon(mask)) {
            System.out.println("Вы выиграли!");
        } else {
            System.out.println("Вы проиграли!");
        }
    }

    public static void gameLoop() {
        playGame();
        while (true) {
            System.out.println("Сыграем еще?");
            System.out.println("Введите Да/Нет");

            String answer = SCANNER.nextLine();
            if (answer.equalsIgnoreCase("Да")) {
                playGame();
            } else if (answer.equalsIgnoreCase("Нет")) {
                System.out.println(GOODBYE);
                break;
            } else {
                System.out.println(INVALID_INPUT);
            }
        }

    }

    public static void showMenu() {
        System.out.println(StringTemplates.MENU);
        while (true) {
            System.out.println("Введите 1 или 2");
            String answer = SCANNER.nextLine();
            if (answer.equals("1")) {
                gameLoop();
            } else if (answer.equals("2")) {
                System.out.println(GOODBYE);
                break;
            } else {
                System.out.println(INVALID_INPUT);
            }
        }
    }


}