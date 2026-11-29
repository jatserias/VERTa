package verta.wn;

/**
 * implemented by metrics that need a wordnet, so loaders can inject it
 * without reflection
 */
public interface IWordNetAware {

	void setWn(IWordNet wn);
}
