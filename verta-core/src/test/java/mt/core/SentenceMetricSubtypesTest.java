package mt.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.dataformat.yaml.YAMLGenerator;

import mt.NgramMatch;
import mt.SentenceSimilarityCountDeps;
import mt.SentenceSimilarityDepScore;
import mt.SentenceSimilarityNEL;
import mt.SentenceSimilarityNERC;
import mt.SentenceSimilarityPerfect;
import mt.SentenceSimilaritySentiment;
import mt.SentenceSimilarityTripleOverlapping;
import mt.SentenceSimilarityUnsimilar;

/**
 * every registered ISentenceMetric subtype is written with its own class name
 * and read back as the same class
 */
public class SentenceMetricSubtypesTest {

    static Stream<ISentenceMetric> metrics() {
        return Stream.of(
                new WeightedSentenceMetric(),
                new NgramMatch(null, "1", "4"),
                new NgramMatchPro(null, "1", "4"),
                new SentenceSimilarityCountDeps(null),
                new SentenceSimilarityNERC(null),
                new SentenceSimilaritySentiment(null),
                new SentenceSimilarityDepScore(null),
                new SentenceSimilarityTripleOverlapping(),
                new SentenceSimilarityNEL(null),
                new SentenceSimilarityPerfect(null),
                new SentenceSimilarityUnsimilar());
    }

    @ParameterizedTest
    @MethodSource("metrics")
    public void testRoundTrip(ISentenceMetric metric) throws JsonProcessingException {
        YAMLFactory f = new YAMLFactory();
        f.disable(YAMLGenerator.Feature.USE_NATIVE_TYPE_ID);
        final ObjectMapper mapper = new ObjectMapper(f);

        String yaml = mapper.writeValueAsString(metric);
        assertTrue(yaml.contains("type: \"" + metric.getClass().getSimpleName() + "\""), yaml);

        ISentenceMetric read = mapper.readValue(yaml, ISentenceMetric.class);
        assertEquals(metric.getClass(), read.getClass());
    }
}
