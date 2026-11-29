package verta.wn;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

public class WordNetFactoryTest {

    @AfterEach
    public void clearProperty() {
        System.clearProperty(WordNetFactory.PATH_PROPERTY);
    }

    @Test
    public void testSystemPropertyWins() {
        System.setProperty(WordNetFactory.PATH_PROPERTY, "/tmp/my-wordnets");
        assertEquals("/tmp/my-wordnets", WordNetFactory.getDefaultPath());
    }

    @Test
    public void testFallsBackToEnvOrDefault() {
        String env = System.getenv(WordNetFactory.PATH_ENV);
        String expected = (env == null || env.isBlank()) ? WordNetFactory.DEFAULT_PATH : env;
        assertEquals(expected, WordNetFactory.getDefaultPath());
    }

    @Test
    public void testBlankPropertyIgnored() {
        System.setProperty(WordNetFactory.PATH_PROPERTY, " ");
        String env = System.getenv(WordNetFactory.PATH_ENV);
        String expected = (env == null || env.isBlank()) ? WordNetFactory.DEFAULT_PATH : env;
        assertEquals(expected, WordNetFactory.getDefaultPath());
    }
}
