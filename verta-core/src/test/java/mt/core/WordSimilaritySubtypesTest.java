package mt.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.dataformat.yaml.YAMLGenerator;

import mt.SimilarityConfusionMatrix;
import mt.SimilarityEqual;
import mt.SimilarityHypernymWn;
import mt.SimilarityHypernymWnMFS;
import mt.SimilarityHypernymWnPos;
import mt.SimilarityHypernymWnPosMFS;
import mt.SimilarityHyponymWn;
import mt.SimilarityHyponymWnMFS;
import mt.SimilarityHyponymWnPos;
import mt.SimilarityHyponymWnPosMFS;
import mt.SimilarityLemma;
import mt.SimilarityPerfect;
import mt.SimilarityScores;
import mt.SimilaritySubstring;
import mt.SimilaritySynonymDicc;
import mt.SimilaritySynonymWn;
import mt.SimilaritySynonymWnPos;
import mt.SimilarityUnsimilar;
import mt.nlp.Word;

/**
 * every registered IFeaturesWordSimilarity subtype is written with its own
 * class name and read back as the same class
 */
public class WordSimilaritySubtypesTest {

    @TempDir
    static Path dir;

    static ObjectMapper mapper() {
        YAMLFactory f = new YAMLFactory();
        f.disable(YAMLGenerator.Feature.USE_NATIVE_TYPE_ID);
        return new ObjectMapper(f);
    }

    static Stream<IFeaturesWordSimilarity> similarities() throws IOException {
        Path dicc = Files.writeString(dir.resolve("dicc.txt"), "car\tautomobile\n");
        Path matrix = Files.writeString(dir.resolve("matrix.txt"), "NN\tNNS\t0.5\n");
        return Stream.of(
                new SimilarityEqual(),
                new SimilarityHypernymWn(),
                new SimilarityHypernymWnMFS(),
                new SimilarityHypernymWnPos(),
                new SimilarityHypernymWnPosMFS(),
                new SimilarityHyponymWn(),
                new SimilarityHyponymWnMFS(),
                new SimilarityHyponymWnPos(),
                new SimilarityHyponymWnPosMFS(),
                new SimilarityLemma(),
                new SimilaritySynonymWn(),
                new SimilaritySynonymWnPos(),
                new SimilaritySynonymDicc(dicc.toString()),
                new SimilarityConfusionMatrix(matrix.toString()),
                new SimilarityPerfect(),
                new SimilarityScores(),
                new SimilaritySubstring("3"),
                new SimilarityUnsimilar());
    }

    @ParameterizedTest
    @MethodSource("similarities")
    public void testRoundTrip(IFeaturesWordSimilarity similarity) throws JsonProcessingException {
        ObjectMapper mapper = mapper();
        String yaml = mapper.writeValueAsString(similarity);
        assertTrue(yaml.contains("type: \"" + similarity.getClass().getSimpleName() + "\""), yaml);

        IFeaturesWordSimilarity read = mapper.readValue(yaml, IFeaturesWordSimilarity.class);
        assertEquals(similarity.getClass(), read.getClass());
    }

    @Test
    public void testSynonymDiccReloadsFile() throws IOException {
        Path dicc = Files.writeString(dir.resolve("dicc2.txt"), "car\tautomobile\n");
        ObjectMapper mapper = mapper();
        String yaml = mapper.writeValueAsString(new SimilaritySynonymDicc(dicc.toString()));

        IFeaturesWordSimilarity read = mapper.readValue(yaml, IFeaturesWordSimilarity.class);
        Word car = new Word("1");
        car.setFeature("LEMMA", "car");
        Word automobile = new Word("1");
        automobile.setFeature("LEMMA", "automobile");
        assertEquals(1.0, read.similarity(new String[] { "LEMMA" }, car, automobile));
    }

    @Test
    public void testSubstringKeepsLength() throws IOException {
        ObjectMapper mapper = mapper();
        String yaml = mapper.writeValueAsString(new SimilaritySubstring("3"));
        SimilaritySubstring read = (SimilaritySubstring) mapper.readValue(yaml, IFeaturesWordSimilarity.class);
        assertEquals(3, read.nchars);
    }
}
