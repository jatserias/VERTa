package verta.wn;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

public class LazyWordNetTest {

    @Test
    public void testNotLoadedUntilFirstLookup() {
        LazyWordNet wn = new LazyWordNet("es", "/nonexistent");
        assertFalse(wn.isLoaded());
    }

    @Test
    public void testFirstLookupLoadsAndReportsMissingData() {
        LazyWordNet wn = new LazyWordNet("es", "/nonexistent");
        assertThrows(RuntimeException.class, () -> wn.getSynsets("casa"));
    }
}
