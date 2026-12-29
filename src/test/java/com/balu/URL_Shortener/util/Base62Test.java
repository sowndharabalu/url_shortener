package com.balu.URL_Shortener.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

public class Base62Test {
    @ParameterizedTest(name = "encode({0}) -> \"{1}\" and decode(\"{1}\") -> {0}")
    @CsvSource({
            "0, 0",
            "9, 9",
            "10, a",
            "35, z",
            "36, A",
            "61, Z",
            "62, 10",
            "3844, 100",
            "100000000, 6LAze"
    })
    void shouldEncodeAndDecodeKnownValues(long number, String expectedCode) {
        assertEquals(expectedCode, Base62.encode(number));
        assertEquals(number, Base62.decode(expectedCode));
    }

    @Test
    void shouldSupportRoundTripAcrossManyNumbers() {
        for (long n = 0; n <= 100_000; n++) {
            String encoded = Base62.encode(n);
            long decoded = Base62.decode(encoded);

            assertEquals(n, decoded, "Round trip failed for: " + n);
        }

        for (int shift = 0; shift < 63; shift++) {
            long val = 1L << shift;

            assertEquals(val, Base62.decode(Base62.encode(val)));
            assertEquals(val - 1, Base62.decode(Base62.encode(val - 1)));
        }
    }

    @Test
    void shouldHandleLongMaxValue(){
        String encodedMax = Base62.encode(Long.MAX_VALUE);

        assertEquals("aZl8N0y58M7", encodedMax);
        assertEquals(Long.MAX_VALUE, Base62.decode(encodedMax));
    }

    @Test
    void shouldThrowOnNegativeEncode(){
        assertThrows(IllegalArgumentException.class, () -> Base62.encode(-1L));
        assertThrows(IllegalArgumentException.class, () -> Base62.encode(Long.MIN_VALUE));
    }

    @Test
    void shouldThrowOnInvalidDecodeInput(){
        assertThrows(IllegalArgumentException.class, () -> Base62.decode(null));
        assertThrows(IllegalArgumentException.class, () -> Base62.decode(""));
        assertThrows(IllegalArgumentException.class, () -> Base62.decode("!"));
        assertThrows(IllegalArgumentException.class, () -> Base62.decode("abc!123"));
        assertThrows(IllegalArgumentException.class, () -> Base62.decode(" 10"));
    }
}
