import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Scanner;

public class HandshakeAuth {

    // Секретный пароль (в реальных системах хранится в зашифрованном виде)
    private static final String SECRET_PASSWORD = "mySecret123";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=========================================");
        System.out.println("АУТЕНТИФИКАЦИЯ В РЕЖИМЕ «РУКОПОЖАТИЕ»");
        System.out.println("(Challenge-Response)");
        System.out.println("=========================================\n");

        // 1. Сервер генерирует случайный запрос
        long challenge = (long) (Math.random() * 1_000_000);
        System.out.println("Сервер: Сгенерирован запрос = " + challenge);

        // 2. Пользователь вводит пароль
        System.out.print("Пользователь, введите пароль: ");
        String enteredPassword = scanner.nextLine();

        // 3. Пользователь вычисляет ответ
        String userResponse = computeResponse(challenge, enteredPassword);
        System.out.println("Пользователь: вычисленный ответ = " + userResponse);

        // 4. Сервер вычисляет правильный ответ
        String correctResponse = computeResponse(challenge, SECRET_PASSWORD);
        System.out.println("Сервер: правильный ответ = " + correctResponse);

        // 5. Сравнение
        if (userResponse.equals(correctResponse)) {
            System.out.println("\n✅ ДОСТУП РАЗРЕШЁН. Аутентификация успешна.");
        } else {
            System.out.println("\n❌ ДОСТУП ЗАПРЕЩЁН. Неверный пароль.");
        }

        scanner.close();
    }

    // Функция преобразования (хэш от объединения запроса и пароля)
    private static String computeResponse(long challenge, String password) {
        try {
            String input = challenge + password;
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes());

            // Преобразуем байты в шестнадцатеричную строку
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}