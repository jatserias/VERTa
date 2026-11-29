package mt.core;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import mt.MTsimilarity;
import mt.WordMetric;
import mt.nlp.Sentence;
import mt.nlp.Word;
import verta.wn.IWordNet;
import verta.wn.IWordNetAware;
import verta.wn.WordNetFactory;
import verta.xml.AlignmentImplXMlDumper;
import verta.xml.VertaXMLDumper;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Slf4j
@AllArgsConstructor
@Builder
@Getter
@Setter
@NoArgsConstructor
public class Verta {

    @Builder.Default
    private  boolean filterPuntuation = false;

    /// Word Metrics
    private List<WordMetric> wms;

    /// Sentence Level metrics
    private List<WeightedSentenceMetric> sm;

    @JsonIgnore
    private VertaXMLDumper tracer;

    @JsonIgnore
    private MetricActivationCounter counters;

    /// Word alignment strategy (null means AlignmentBuilderBestMatch)
    @JsonIgnore
    private AlignmentBuilder alignmentBuilder;

    public Verta(String language, String configFilename) throws FileNotFoundException {
        setTracer(new VertaXMLDumper());
        wms = new ArrayList<>();
        sm = new ArrayList<>();
        setCounters(new MetricActivationCounter());
        load(language, configFilename);
    }

    public Verta(String language, String configFilename, BufferedReader buffer) {
        setTracer(new VertaXMLDumper());
        wms = new ArrayList<>();
        sm = new ArrayList<>();
        setCounters(new MetricActivationCounter());
        load(language, configFilename, buffer);
    }

    /**
     * adds up all similarity for all aligned words that are not filtered (e,g,
     * punctuation)
     */
    static double calculate_similarity_for_alignment(DistanceMatrix dist, ISentenceAlignment a,
                                                     final Sentence proposedSentence, boolean filter) {
        // calculate scores given the selected alignment
        int nwords = 0;

        double res = 0;
        int i = 0;
        for (int i_al : a.getAlignment()) {
            if (!filter || !WordFilter.filter(proposedSentence.get(i))) {
                if (i_al >= 0)
                    res += dist.getDistance(i, i_al);
                nwords++;
            }
            i++;
        }

        return res / nwords;
    }

    static DistanceMatrix create_word_distance_matrix(WordMetric iwm, final Sentence proposedSentence,
                                                      final Sentence targetSentence) {

        DistanceMatrix dist = new DistanceMatrix(proposedSentence, targetSentence);

        int w = 0;
        for (Word sw : proposedSentence) {
            int iw = 0;
            for (Word tw : targetSentence) {
                double mdist = iwm.similarity(sw, tw);
                dist.addDistance(w, iw, mdist, iwm.getName());
                ++iw;
            }
            ++w;
        }
        return dist;
    }

    public void load(String language, String configFilename) throws FileNotFoundException {
        load(language, configFilename, mt.nlp.io.FileManager.get_file_content(configFilename));
    }

    public void load(String language, String configFilename, BufferedReader config) {
        String buff;
        // shared by all groups, only loaded if a metric actually queries it
        IWordNet wn = WordNetFactory.getLazyWordNet(language);
        try {

            // read weights
            while ((buff = config.readLine()) != null) {
                if (!buff.trim().startsWith("#") && buff.trim().length() > 0) {

                    if (!buff.startsWith("GROUP")) {
                        throw new RuntimeException("Error in metric config file GROUP expected found " + buff);
                    } else {
                        // GROUP HEAD: GROUP <tab> ID <tab> WEIGHT <tab> CLASSNAME
                        String[] line = buff.split("\t");
                        if (line.length < 5) {
                            throw new RuntimeException(
                                    "Format ERROR on the metric config file >" + configFilename + "<");
                        }
                        log.info("READING GROUP>" + buff + "<");
                        String classname = line[4];
                        double groupWeight = Double.parseDouble(line[3]);

                        // int id
                        String name = line[2];
                        if (classname.compareTo("mt.WordMetric") == 0) {
                            // add wordmetric group
                            wms.add(new WordMetric(name, config, groupWeight, configFilename, getCounters(), wn));
                        } else {
                            // instantiate class
                            sm.add(new WeightedSentenceMetric(name, groupWeight, SentenceMetricBuilder
                                    .instantiateSentenceMetric(classname, line, getCounters(), wn)));
                        }
                    }

                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Format Error in Metric configuration file", e);
        }
    }

    public void setFilter(boolean filter) {
        filterPuntuation = filter;
    }

    /**
     * returns MetricResult P / R /F
     */
    public MetricResult similarity(final Sentence referenceSentence, final Sentence proposedSentence) {

        getTracer().start_lexical_metrics();

        /// Applies word-alignment metrics
        ISentenceAlignment lex_align = null;

        /// store the partial results
        MetricResult tres = new MetricResult();

        /*
         * for w X w apply all word metrics
         *
         * As a side result a matrix of distance (tres.dist) and an alignment between
         * the sentences is build
         */
        int nsim = 0;
        AlignmentBuilder builder = alignmentBuilder != null ? alignmentBuilder : new AlignmentBuilderBestMatch();
        for (WordMetric iwm : wms) {
            // Return also dist matrix (internally uses align)

            // calculate all distances
            DistanceMatrix dist = create_word_distance_matrix(iwm, proposedSentence, referenceSentence);
            AlignmentImplSingle align = new AlignmentImplSingle(proposedSentence.size(), referenceSentence.size());
            builder.build(align, dist);
            double prec = calculate_similarity_for_alignment(dist, align, proposedSentence,
                    this.filterPuntuation);

            DistanceMatrix dist_rev = create_word_distance_matrix(iwm, referenceSentence, proposedSentence);
            // This was the previous heuristic: AlignmentImpl align_rev = align;
            AlignmentImplSingle align_rev = new AlignmentImplSingle(referenceSentence.size(), proposedSentence.size());
            builder.build(align_rev, dist_rev);
            double rec = calculate_similarity_for_alignment(dist_rev, align_rev, referenceSentence,
                    this.filterPuntuation);

            // dump the alignment
            if (MTsimilarity.DUMP) {
                AlignmentImplXMlDumper.dump(align, align_rev, getTracer().strace);
            }

            tres.add(iwm.getName(), iwm.getWeight(), prec, rec);

            getTracer().xml_dump_distances(referenceSentence, proposedSentence, iwm);

            // use first word distance to alignments
            if (nsim == 0) {
                lex_align = align;
            }
            ++nsim;
        }

        getTracer().end_lexical_metrics();

        /*
         * Call sentence level metrics using align[] for word metrics
         */

        getTracer().star_sentence_metrics();

        for (WeightedSentenceMetric iwm : sm) {
            SimilarityResult res = iwm.similarity(proposedSentence, referenceSentence, lex_align, getTracer().strace);
            double prec = res.getPrec();
            double rec = res.getRec();

            tres.add(iwm.getName(), iwm.getWeight(), prec, rec);

        }

        getTracer().end_sentence_metrics(tres);

        return tres;
    }

    public VertaXMLDumper getTracer() {
        return tracer;
    }

    public void setTracer(VertaXMLDumper tracer) {
        this.tracer = tracer;
    }

    // Word sentence metric

    public MetricActivationCounter getCounters() {
        return counters;
    }

    public void setCounters(MetricActivationCounter counters) {
        this.counters = counters;
    }

    public void dump(PrintStream err) {

        err.println("--- WordMetrics ---");
        for (WordMetric wm : this.wms) {
            err.println(wm.getName() + " weight:" + wm.getWeight() + " group weight " + wm.getWeight());
        }
        err.println("--- WeightedSentenceMetrics ---");
        for (WeightedSentenceMetric wsm : this.sm) {
            err.println(wsm.toString());
        }
        err.println("------");
    }

    void compile(IWordNet wordnet) {
		for(WordMetric kk : getWms()) {
            for(WeightedWordMetric mkk : kk.getFeatureMetrics().values()) {
              for(FeatureMetric mmkk : mkk) {
                 if (mmkk.getSimilarityFunction() instanceof IWordNetAware wnAware) {
                     wnAware.setWn(wordnet);
                 }
             }
         }
    }
        for (WeightedSentenceMetric wsm : getSm()) {
            if (wsm.getMetric() instanceof IWordNetAware wnAware) {
                wnAware.setWn(wordnet);
            }
        }
}

public void compile(String language) {
    this.compile(WordNetFactory.getWordNet(language));
}
}
