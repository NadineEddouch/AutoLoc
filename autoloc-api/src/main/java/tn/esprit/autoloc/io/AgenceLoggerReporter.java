package tn.esprit.autoloc.io;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AgenceLoggerReporter implements IAgenceReporter {
    Logger logger = LoggerFactory.getLogger(getClass());
    @Override
    public void putHeader(String msg) {
        logger.info(msg);
    }

    @Override
    public void putTarif(String msg) {
        logger.info(msg);
    }

    @Override
    public void putEffectif(String msg) {
        logger.info(msg);
    }

    @Override
    public String getString() {
        return "";
    }
}
