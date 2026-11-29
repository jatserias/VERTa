package mt.core;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.google.inject.Inject;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import verta.wn.IWordNet;
import verta.wn.IWordNetAware;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public abstract class WnBaseSimilarity extends BaseSimilarity implements IWordNetAware {
	@JsonIgnore
	@Inject
	public IWordNet wn;

	@Override
	public void compile(Object wn) {
		this.setWn((IWordNet) wn);
	}
}
