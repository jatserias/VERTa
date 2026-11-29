package mt.core;

import java.io.PrintStream;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonSubTypes.Type;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import mt.NgramMatch;
import mt.SentenceSimilarityCountDeps;
import mt.SentenceSimilarityDepScore;
import mt.SentenceSimilarityNEL;
import mt.SentenceSimilarityNERC;
import mt.SentenceSimilarityPerfect;
import mt.SentenceSimilaritySentiment;
import mt.SentenceSimilarityTripleOverlapping;
import mt.SentenceSimilarityUnsimilar;
import mt.nlp.Sentence;

// WeightedSentenceMetric 
	/// interfice to compare two sentences 
@JsonTypeInfo(
	use = JsonTypeInfo.Id.NAME, 
	include = JsonTypeInfo.As.PROPERTY, 
	property = "type")
@JsonSubTypes({ 
	@Type(value = WeightedSentenceMetric.class, name = "WeightedSentenceMetric"),
	@Type(value = NgramMatch.class, name = "NgramMatch"),
	@Type(value = NgramMatchPro.class, name = "NgramMatchPro"),
	@Type(value = SentenceSimilarityCountDeps.class, name = "SentenceSimilarityCountDeps"),
	@Type(value = SentenceSimilarityNERC.class, name = "SentenceSimilarityNERC"),
	@Type(value = SentenceSimilaritySentiment.class, name = "SentenceSimilaritySentiment"),
	@Type(value = SentenceSimilarityDepScore.class, name = "SentenceSimilarityDepScore"),
	@Type(value = SentenceSimilarityTripleOverlapping.class, name = "SentenceSimilarityTripleOverlapping"),
	@Type(value = SentenceSimilarityNEL.class, name = "SentenceSimilarityNEL"),
	@Type(value = SentenceSimilarityPerfect.class, name = "SentenceSimilarityPerfect"),
	@Type(value = SentenceSimilarityUnsimilar.class, name = "SentenceSimilarityUnsimilar"),
})

public interface ISentenceMetric {

	public SimilarityResult similarity(final Sentence source, final Sentence target, final ISentenceAlignment dist, PrintStream strace);

	public void dump(PrintStream strace);
			
}
