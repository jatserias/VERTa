package verta.wn;

import edu.smu.tspell.wordnet.SynsetType;

/**
 * IWordNet that only loads the underlying wordnet on first lookup, so
 * configurations that never query WordNet do not need its data files
 */
public class LazyWordNet implements IWordNet {

    private final String language;
    private final String path;
    private IWordNet wordnet;

    public LazyWordNet(String language, String path) {
        this.language = language;
        this.path = path;
    }

    synchronized IWordNet get() {
        if (wordnet == null) {
            wordnet = WordNetFactory.getWordNet(language, path);
        }
        return wordnet;
    }

    public boolean isLoaded() {
        return wordnet != null;
    }

    @Override
    public ISynset[] getSynsets(String wordForm) {
        return get().getSynsets(wordForm);
    }

    @Override
    public ISynset[] getSynsets(String wordForm, SynsetType pos) {
        return get().getSynsets(wordForm, pos);
    }

    @Override
    public String[] getBaseFormCandidates(String wordForm, SynsetType pos) {
        return get().getBaseFormCandidates(wordForm, pos);
    }

    @Override
    public SynsetType[] getSynsetTypeFromPos(String pos) {
        return get().getSynsetTypeFromPos(pos);
    }
}
