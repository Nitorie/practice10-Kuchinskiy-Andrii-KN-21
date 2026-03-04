import java.util.InputMismatchException;
import java.util.Scanner;

public class Main {

    static String[] usernames = new String[15];
    static String[] passwords = new String[15];
    static boolean[] isDeleted = new boolean[15];

    static String[] blockedWords = new String[20];
    static int blockedCount = 5;

    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        blockedWords[0] = "admin";
        blockedWords[1] = "pass";
        blockedWords[2] = "password";
        blockedWords[3] = "qwerty";
        blockedWords[4] = "ytrewq";

        while (true) {
            printMenu();

            int choice;

            try {
                choice = scanner.nextInt();
                scanner.nextLine();
            } catch (InputMismatchException e) {
                System.out.println("Помилка: введіть число");
                scanner.nextLine();
                continue;
            }

            try {
                switch (choice) {
                    case 1:
                        registerUser();
                        break;
                    case 2:
                        deleteUser();
                        break;
                    case 3:
                        authUser();
                        break;
                    case 4:
                        addBlockenWord();
                        break;
                    case 0:
                        System.out.println("Програму завершено");
                        return;
                    default:
                        System.out.println("Невірний вибір");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Помилка: " + e.getMessage());
            }
        }
    }

    public static void printMenu() {
        System.out.println("\n1 - Реєстрація");
        System.out.println("2 - Видалити користувача");
        System.out.println("3 - Виконати дію (аутентифікація)");
        System.out.println("4 - Додати заборонене слово");
        System.out.println("0 - Вихід");
    }

    public static void registerUser() {

        int index = findFreeIndex();
        if (index == -1)
            throw new IllegalStateException("Більше користувачів не можна додати");

        System.out.print("Введіть ім'я користувача: ");
        String login = scanner.nextLine();

        validateLogin(login);

        if (userExists(login))
            throw new IllegalArgumentException("Користувач вже існує");

        System.out.print("Введіть пароль: ");
        String password = scanner.nextLine();

        validatePassword(password);

        usernames[index] = login;
        passwords[index] = password;
        isDeleted[index] = false;

        System.out.println("Користувача зареєстровано");
    }

    public static void deleteUser() {
        System.out.print("Введіть ім'я користувача для видалення: ");
        String login = scanner.nextLine();

        for (int i = 0; i < usernames.length; i++) {
            if (!isDeleted[i] && usernames[i] != null && usernames[i].equals(login)) {
                isDeleted[i] = true;
                System.out.println("Користувача видалено");
                return;
            }
        }

        throw new IllegalArgumentException("Користувача не знайдено");
    }

    public static void authUser() {
        System.out.print("Введіть ім'я: ");
        String login = scanner.nextLine();

        System.out.print("Введіть пароль: ");
        String password = scanner.nextLine();

        for (int i = 0; i < usernames.length; i++) {
            if (!isDeleted[i] &&
                    usernames[i] != null &&
                    usernames[i].equals(login) &&
                    passwords[i].equals(password)) {

                System.out.println("Користувача аутентифіковано");
                return;
            }
        }

        throw new IllegalArgumentException("Невірне ім'я або пароль");
    }

    public static void addBlockenWord() {

        if (blockedCount >= blockedWords.length)
            throw new IllegalStateException("Масив заборонених слів переповнений");

        System.out.print("Введіть заборонене слово: ");
        String word = scanner.nextLine().toLowerCase();

        blockedWords[blockedCount] = word;
        blockedCount++;

        System.out.println("Слово додано");
    }

    public static void validateLogin(String login) {

        if (login.length() < 5)
            throw new IllegalArgumentException("Ім'я має бути не менше 5 символів");

        if (login.contains(" "))
            throw new IllegalArgumentException("Ім'я не має містити пробілів");
    }

    public static void validatePassword(String password) {

        if (password.length() < 10)
            throw new IllegalArgumentException("Пароль має бути не менше 10 символів");

        if (password.contains(" "))
            throw new IllegalArgumentException("Пароль не має містити пробілів");

        int digitCount = 0;
        boolean hasSpecial = false;

        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);

            if (Character.isDigit(c))
                digitCount++;

            else if (!Character.isLetter(c))
                hasSpecial = true;

            if (!Character.isLetterOrDigit(c) && !isSpecialChar(c))
                throw new IllegalArgumentException("Пароль містить недопустимі символи");
        }

        if (digitCount < 3)
            throw new IllegalArgumentException("Пароль має містити хоча б 3 цифри");

        if (!hasSpecial)
            throw new IllegalArgumentException("Пароль має містити хоча б 1 спецсимвол");

        for (int i = 0; i < blockedCount; i++) {
            if (password.toLowerCase().contains(blockedWords[i]))
                throw new IllegalArgumentException("Пароль містить заборонене слово: " + blockedWords[i]);
        }
    }

    public static boolean isSpecialChar(char c) {
        String specials = "!@#$%^&*()-_=+[]{};:,.<>?/";
        for (int i = 0; i < specials.length(); i++) {
            if (specials.charAt(i) == c)
                return true;
        }
        return false;
    }

    public static boolean userExists(String login) {
        for (int i = 0; i < usernames.length; i++) {
            if (!isDeleted[i] &&
                    usernames[i] != null &&
                    usernames[i].equals(login))
                return true;
        }
        return false;
    }

    public static int findFreeIndex() {
        for (int i = 0; i < usernames.length; i++) {
            if (usernames[i] == null || isDeleted[i])
                return i;
        }
        return -1;
    }
}