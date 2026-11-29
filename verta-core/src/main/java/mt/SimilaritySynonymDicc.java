package mt;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashSet;

import mt.core.BaseSimilarity;
import mt.nlp.Word;

/**
 * Straight forward implementation of a in memory synonym dictionary using a
 * hashset
 *
 */
public class SimilaritySynonymDicc extends BaseSimilarity {

	double defaultValue = 0;
	HashSet<String> dicc;
	static char JOINWORDS = '#';

	/// source file, serialized instead of the loaded data and reloaded on deserialization
	@Getter
	private String filename;

	@JsonCreator
	public SimilaritySynonymDicc(@JsonProperty("filename") String filename) {
		this.filename = filename;

		dicc = new HashSet<String>();

		try (BufferedReader in = new BufferedReader(new FileReader(filename))) {

			String buff;
			while ((buff = in.readLine()) != null) {
				String fields[] = buff.split("\t");
				if (fields.length < 2) {
					throw new IllegalArgumentException("Error reading dicc file:" + filename + " AT LINE:" + buff);
				}
				dicc.add(fields[0] + JOINWORDS + fields[1]);
				dicc.add(fields[1] + JOINWORDS + fields[0]);
			}
		} catch (IOException e) {
			throw new UncheckedIOException("Error opening dicc file:" + filename, e);
		}
	}

	public double similarity(String[] featureNames, Word proposedWord, Word referenceWord) {
		boolean hold = true;
		int i = 0;

		while (i < featureNames.length && hold) {
			String featureProposed = proposedWord.getFeature(featureNames[i]);
			String featureReference = referenceWord.getFeature(featureNames[i]);
			hold = (featureProposed.equals(featureReference)
					|| dicc.contains(featureProposed + JOINWORDS + featureReference));
			++i;
		}
		return hold ? MAX_VAL : MIN_VAL;
	}

	public String toString() {
		return SimilaritySynonymDicc.class.getName();
	}

	public void setReversed(boolean reversed) {
	}
}
