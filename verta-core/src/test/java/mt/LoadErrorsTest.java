package mt;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import mt.core.MetricActivationCounter;

/**
 * Loading errors must surface as exceptions, not terminate the JVM
 */
public class LoadErrorsTest {

    @TempDir
    Path dir;

    @Test
    public void testSynonymDiccMissingFile() {
        assertThrows(UncheckedIOException.class,
                () -> new SimilaritySynonymDicc(dir.resolve("missing.txt").toString()));
    }

    @Test
    public void testSynonymDiccBadLine() throws IOException {
        Path f = Files.writeString(dir.resolve("dicc.txt"), "car\tautomobile\nbroken\n");
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new SimilaritySynonymDicc(f.toString()));
        assertTrue(e.getMessage().contains("broken"));
    }

    @Test
    public void testConfusionMatrixMissingFile() {
        assertThrows(UncheckedIOException.class,
                () -> new SimilarityConfusionMatrix(dir.resolve("missing.txt").toString()));
    }

    @Test
    public void testConfusionMatrixBadWeight() throws IOException {
        Path f = Files.writeString(dir.resolve("matrix.txt"), "NN\tNNS\t0.5\nNN\tVB\tnotanumber\n");
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new SimilarityConfusionMatrix(f.toString()));
        assertTrue(e.getMessage().contains("notanumber"));
    }

    @Test
    public void testWordMetricBadConfigLine() {
        BufferedReader config = new BufferedReader(new StringReader("1\tWORD\n"));
        assertThrows(RuntimeException.class,
                () -> new WordMetric("bad", config, 1.0, "bad.conf", new MetricActivationCounter(), null));
    }
}
