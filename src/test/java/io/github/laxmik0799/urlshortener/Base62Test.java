package io.github.laxmik0799.urlshortener;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class Base62Test {

    @Test
    void encodesKnownValues() {
        assertEquals("0", Base62.encode(0));
        assertEquals("z", Base62.encode(61));
        assertEquals("10", Base62.encode(62));
        assertEquals("21", Base62.encode(125));
    }

    @Test
    void decodingReversesEncoding() {
        for (long id : new long[] {0, 1, 61, 62, 3_843, 3_844, 1_000_000, Long.MAX_VALUE}) {
            assertEquals(id, Base62.decode(Base62.encode(id)).getAsLong());
        }
    }

    @Test
    void rejectsTextThatIsNotACode() {
        assertTrue(Base62.decode("").isEmpty());
        assertTrue(Base62.decode("a-b").isEmpty());
        assertTrue(Base62.decode("01").isEmpty());
        assertTrue(Base62.decode("zzzzzzzzzzzz").isEmpty()); // larger than a long
    }

    @Test
    void rejectsNegativeIds() {
        assertThrows(IllegalArgumentException.class, () -> Base62.encode(-1));
    }
}
