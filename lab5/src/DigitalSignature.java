import java.math.BigInteger;
import java.security.SecureRandom;
import java.util.Scanner;

public class DigitalSignature {

    private static final BigInteger P = new BigInteger("23");
    private static final BigInteger Q = new BigInteger("11");
    private static final BigInteger A = new BigInteger("4");

    private static final BigInteger X;
    private static final BigInteger Y;

    static {
        SecureRandom random = new SecureRandom();
        X = new BigInteger(Q.bitLength(), random)
                .mod(Q.subtract(BigInteger.ONE))
                .add(BigInteger.ONE);
        Y = A.modPow(X, P);
    }

    private static long hashFunction(String message) {
        long hash = 1;
        for (char c : message.toCharArray()) {
            hash = (hash * (c & 0xFFFF)) % 65536;
        }
        if (hash == 0) hash = 1;
        return hash;
    }

    public static BigInteger[] sign(String message, BigInteger x) {
        long hLong = hashFunction(message);
        BigInteger h = BigInteger.valueOf(hLong);
        SecureRandom random = new SecureRandom();

        while (true) {
            BigInteger k = new BigInteger(Q.bitLength(), random)
                    .mod(Q.subtract(BigInteger.ONE))
                    .add(BigInteger.ONE);

            BigInteger r = A.modPow(k, P).mod(Q);
            if (r.equals(BigInteger.ZERO)) continue;

            BigInteger s = x.multiply(r).add(k.multiply(h)).mod(Q);
            if (!s.equals(BigInteger.ZERO)) {
                return new BigInteger[]{r, s};
            }
        }
    }

    public static boolean verify(String message, BigInteger[] signature, BigInteger y) {
        BigInteger r = signature[0];
        BigInteger s = signature[1];

        if (r.compareTo(BigInteger.ZERO) <= 0 || r.compareTo(Q) >= 0) return false;
        if (s.compareTo(BigInteger.ZERO) <= 0 || s.compareTo(Q) >= 0) return false;

        long hLong = hashFunction(message);
        BigInteger h = BigInteger.valueOf(hLong);
        if (h.equals(BigInteger.ZERO)) h = BigInteger.ONE;

        BigInteger v = h.modPow(Q.subtract(BigInteger.valueOf(2)), Q);
        BigInteger z1 = s.multiply(v).mod(Q);
        BigInteger z2 = Q.subtract(r).multiply(v).mod(Q);
        BigInteger u = A.modPow(z1, P)
                .multiply(y.modPow(z2, P))
                .mod(P)
                .mod(Q);

        return u.equals(r);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=========================================");
        System.out.println("ЭЛЕКТРОННАЯ ЦИФРОВАЯ ПОДПИСЬ (ГОСТ Р34.10-94)");
        System.out.println("Вариант 10: хэш = умножение кодов по модулю 65536");
        System.out.println("=========================================\n");

        System.out.print("Введите сообщение: ");
        String message = scanner.nextLine();

        long hash = hashFunction(message);
        System.out.println("\nХэш сообщения: " + hash);

        BigInteger[] signature = sign(message, X);
        System.out.println("\nПодпись:");
        System.out.println("  r = " + signature[0]);
        System.out.println("  s = " + signature[1]);

        boolean isValid = verify(message, signature, Y);
        System.out.println("\nПроверка подписи: " +
                (isValid ? "✅ ПОДЛИННАЯ" : "❌ НЕДЕЙСТВИТЕЛЬНАЯ"));

        System.out.println("\n--- Демонстрация: изменение подписи ---");
        BigInteger fakeR = signature[0].add(BigInteger.ONE).mod(Q);
        boolean isFakeValid = verify(message, new BigInteger[]{fakeR, signature[1]}, Y);
        System.out.println("После изменения r (r+1): " +
                (isFakeValid ? "✅ ПОДЛИННАЯ" : "❌ НЕДЕЙСТВИТЕЛЬНАЯ"));

        System.out.println("\n--- Демонстрация: изменение сообщения ---");
        String fakeMessage = message + " ";
        long fakeHash = hashFunction(fakeMessage);
        System.out.println("Хэш изменённого сообщения: " + fakeHash);
        boolean isMessageValid = verify(fakeMessage, signature, Y);
        System.out.println("Проверка подписи для изменённого сообщения: " +
                (isMessageValid ? "✅ ПОДЛИННАЯ" : "❌ НЕДЕЙСТВИТЕЛЬНАЯ"));

        scanner.close();
    }
}
