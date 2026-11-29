package mt.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.StringReader;

import org.junit.jupiter.api.Test;

import mt.WordMetric;
import mt.nlp.Sentence;
import mt.nlp.Word;
import verta.wn.IWordNet;

public class VertaDesignTest {

    private static final String EQUAL_CONFIG = "GROUP\tLEX\t1\t1\tmt.WordMetric\n1\tWORD\t100\tmt.SimilarityEqual\n";

    private static Sentence sentence(String... words) {
        Sentence s = new Sentence();
        int id = 1;
        for (String w : words) {
            s.add(new Word(String.valueOf(id++)).setFeature("WORD", w));
        }
        return s;
    }

    @Test
    public void testWordNetInjectedWhenLoadingConfig() {
        Verta verta = new Verta("es", "jar:conf/jabmetric_spa_adeq_new.conf", new BufferedReader(
                new InputStreamReader(getClass().getResourceAsStream("/conf/jabmetric_spa_adeq_new.conf"))));
        int wnSimilarities = 0;
        for (WordMetric wm : verta.getWms()) {
            for (WeightedWordMetric group : wm.getFeatureMetrics().values()) {
                for (FeatureMetric fm : group) {
                    if (fm.getSimilarityFunction() instanceof WnBaseSimilarity wnSimilarity) {
                        assertNotNull(wnSimilarity.getWn(), wnSimilarity.getClass().getSimpleName() + " has no WordNet");
                        wnSimilarities++;
                    }
                }
            }
        }
        assertEquals(6, wnSimilarities);
    }

    @Test
    public void testCompileInjectsWordNet() {
        Verta verta = new Verta("es", "jar:conf/jabmetric_spa_adeq_new.conf", new BufferedReader(
                new InputStreamReader(getClass().getResourceAsStream("/conf/jabmetric_spa_adeq_new.conf"))));
        IWordNet wordnet = mock(IWordNet.class);
        verta.compile(wordnet);
        for (WordMetric wm : verta.getWms()) {
            for (WeightedWordMetric group : wm.getFeatureMetrics().values()) {
                for (FeatureMetric fm : group) {
                    if (fm.getSimilarityFunction() instanceof WnBaseSimilarity wnSimilarity) {
                        assertEquals(wordnet, wnSimilarity.getWn());
                    }
                }
            }
        }
    }

    @Test
    public void testDefaultAlignment() {
        Verta verta = new Verta("es", "test", new BufferedReader(new StringReader(EQUAL_CONFIG)));
        MetricResult result = verta.similarity(sentence("a", "b"), sentence("a", "b"));
        assertEquals(1.0, result.getOverallWF1(), 1e-9);
    }

    @Test
    public void testConfiguredAlignmentBuilderIsUsed() {
        Verta verta = new Verta("es", "test", new BufferedReader(new StringReader(EQUAL_CONFIG)));
        AlignmentBuilder builder = mock(AlignmentBuilder.class);
        verta.setAlignmentBuilder(builder);
        verta.similarity(sentence("a", "b"), sentence("a", "b"));
        verify(builder, atLeastOnce()).build(any(), any());
    }
}
