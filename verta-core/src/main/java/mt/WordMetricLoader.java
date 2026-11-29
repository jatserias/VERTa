package mt;

import java.io.BufferedReader;
import java.lang.reflect.Constructor;

import lombok.extern.slf4j.Slf4j;
import mt.core.FeatureMetric;
import mt.core.IFeaturesWordSimilarity;
import mt.core.WeightedWordMetric;
import verta.wn.IWordNet;
import verta.wn.IWordNetAware;

@Slf4j
public class WordMetricLoader {

    public static IFeaturesWordSimilarity instantiateSimilarity(String className, double weight, String[] line, int nPar,
    		IWordNet wn) throws Exception {
    	IFeaturesWordSimilarity sm = null;
    	try {
    		Class<?>[] parTypes = new Class[1];
    		parTypes[0] = java.lang.String.class;
    		Class<?> cl = Class.forName(className);
    
    		int nArgs = 3 + nPar;
    		Object[] argList = new Object[line.length - nArgs];
    		if (line.length - nArgs >= 0) System.arraycopy(line, nArgs, argList, 0, line.length - nArgs);

			// @TODO check which constructor to call
			Constructor<?> ct = cl.getConstructors()[0];
    		for(Constructor<?>  constructor : cl.getConstructors()) {
				if(constructor.getParameterTypes().length ==  (line.length - nArgs)) {
					ct = constructor;
				}
			}
			log.debug("{}: using constructor with {} args", className, ct.getParameterTypes().length);
    		sm = (IFeaturesWordSimilarity) ct.newInstance(argList);
    		if (sm instanceof IWordNetAware wnAware) {
    			wnAware.setWn(wn);
    			log.debug(className + " uses WN:" + wn);
    		}
    
    		sm.setWeight(weight);
    
    	} catch (Exception e) {
    		WordMetricLoader.log.error("Error trying to load Similarity Class >" + className + "<");
    		throw e;
    	}
    	return sm;
    }

	public static void load(WordMetric wm, BufferedReader config, double groupWeight, String filename, IWordNet wn) {
		try {
			String buff;
			while ((buff = config.readLine()) != null && !buff.trim().startsWith("FGROUP")) {

				log.info("proc:" + buff);

				// comments start with #
				if (!buff.trim().startsWith("#")) {
					String[] line = buff.split("[ \t]+");
					if (line.length < 4) {
						throw new RuntimeException("Format ERROR on the metric config file >" + filename + "< AT LINE:" + buff);
					}
					// Similarity sm = null;//TODO Load Class by name line[1];
					int nPar = 1;
					String groupId = line[0];
					String className = line[nPar + 2];
					String featureName = line[nPar];
					double weight = Double.parseDouble(line[nPar + 1]);
					if (weight > WordMetric.MAX_FEATURE_WEIGHT)
						log.warn("Warning Weight>>" +  WordMetric.MAX_FEATURE_WEIGHT + " in metric config file at " + buff);

					IFeaturesWordSimilarity sm = WordMetricLoader.instantiateSimilarity(className, weight, line, nPar, wn);

					// Add a feature metric into the grup
					WeightedWordMetric group = wm.featureMetrics.get(groupId);
					// ERROR we should relate ngroup to grouID (it may be inconsistent)
					if (group == null)
						group = new WeightedWordMetric(1.0); //TODO CHECK what we need weight (groupWeight);
					group.add(new FeatureMetric(featureName, sm, weight));
					wm.featureMetrics.put(groupId, group);
				}

				wm.setWeight(groupWeight);
			}

		} catch (Exception e) {
			throw new RuntimeException("Format Error in Metric configuration file >" + filename + "<", e);
		}
	}
}
