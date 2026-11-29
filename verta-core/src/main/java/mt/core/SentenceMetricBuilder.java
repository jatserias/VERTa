package mt.core;

import lombok.extern.slf4j.Slf4j;
import verta.wn.IWordNet;
import verta.wn.IWordNetAware;

import java.lang.reflect.Constructor;

@Slf4j
public class SentenceMetricBuilder {

    static public ISentenceMetric instantiateSentenceMetric(String className, String[] line,
                                                           MetricActivationCounter counters, IWordNet wn) {
        ISentenceMetric sm = null;
        try {
            @SuppressWarnings("rawtypes")
            Class[] partypes = new Class[1];
            partypes[0] = String.class;
            Class<?> cl = Class.forName(className);
            int narg = 5;
            Object[] arglist = new Object[line.length - narg + 1];
            @SuppressWarnings("rawtypes")
            Class[] clist = new Class[line.length - narg + 1];
            if (line.length - narg == 0) {
                clist[0] = counters.getClass();
                arglist[0] = counters;
            } else {
                log.info("sentenceMetric with " + (line.length - narg) + " args");
                clist[0] = counters.getClass();
                arglist[0] = counters;
                for (int i = narg + 1; i <= line.length; i++) {
                    clist[i - narg] = String.class;
                    arglist[i - narg] = line[i - 1];
                }
            }
            Constructor<?> ct = cl.getConstructor(clist);
            sm = (ISentenceMetric) ct.newInstance(arglist);
            if (sm instanceof IWordNetAware wnAware) {
                wnAware.setWn(wn);
                log.debug(className + " uses WN:" + wn);
            }
        } catch (Exception e) {
            throw new RuntimeException("Error trying to load SentenceMetric>" + className + "<", e);
        }
        return sm;
    }
}
