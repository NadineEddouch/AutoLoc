package tn.esprit.autoloc.io;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AgenceHybridReporter implements IAgenceReporter {
    StringBuilder builder = new StringBuilder();
    Logger logger = LoggerFactory.getLogger(getClass());
    @Override
    public void putHeader(String header) {
        logger.info(header);
    }

    @Override
    public void putTarif(String msg) {
        builder.append(msg);
    }

    @Override
    public void putEffectif(String msg) {
        builder.append(msg);
    }

    @Override
    public String getString() {
        return builder.toString();
    }
}
