package io.github.laxmik0799.urlshortener;

import java.util.OptionalLong;

/** Converts database ids to short codes and back, for example 125 to "21". */
final class Base62 {

    private static final String ALPHABET =
            "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final int BASE = ALPHABET.length();

    private Base62() {
    }

    static String encode(long id) {
        if (id < 0) {
            throw new IllegalArgumentException("id must not be negative");
        }
        if (id == 0) {
            return "0";
        }
        StringBuilder code = new StringBuilder();
        for (long rest = id; rest > 0; rest /= BASE) {
            code.append(ALPHABET.charAt((int) (rest % BASE)));
        }
        return code.reverse().toString();
    }

    /** Returns empty if the text is not a code that {@link #encode} could have produced. */
    static OptionalLong decode(String code) {
        if (code.isEmpty() || (code.length() > 1 && code.charAt(0) == '0')) {
            return OptionalLong.empty(); // a leading zero would give one link two codes
        }
        long id = 0;
        try {
            for (char c : code.toCharArray()) {
                int digit = ALPHABET.indexOf(c);
                if (digit < 0) {
                    return OptionalLong.empty();
                }
                id = Math.addExact(Math.multiplyExact(id, (long) BASE), (long) digit);
            }
        } catch (ArithmeticException tooLarge) {
            return OptionalLong.empty();
        }
        return OptionalLong.of(id);
    }
}
