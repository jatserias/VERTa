package verta.wn;


public class WordNetFactory {

    /// System property with the folder holding the non-English wordnets (<dir>/<lang>/variants.gz, hyper.gz)
    public static final String PATH_PROPERTY = "verta.wordnet.dir";

    /// Environment variable used when the system property is not set
    public static final String PATH_ENV = "VERTA_WORDNET_DIR";

    public static final String DEFAULT_PATH = "/usr/local/wordnets";

    /**
     * wordnet folder: system property, then environment variable, then DEFAULT_PATH
     */
    public static String getDefaultPath() {
        String path = System.getProperty(PATH_PROPERTY);
        if (path == null || path.isBlank()) {
            path = System.getenv(PATH_ENV);
        }
        return (path == null || path.isBlank()) ? DEFAULT_PATH : path;
    }

    public static IWordNet getWordNet(String language) {
        return getWordNet(language, getDefaultPath());
    }

    /**
     * wordnet that is only loaded on first lookup (see LazyWordNet)
     */
    public static IWordNet getLazyWordNet(String language) {
        return new LazyWordNet(language, getDefaultPath());
    }

    public static IWordNet getWordNet(String language, String path) {
        return (language.compareToIgnoreCase("EN") == 0) ? new WordNetEnImpl() : new WordNetSpImpl(language, path);
    }

}
