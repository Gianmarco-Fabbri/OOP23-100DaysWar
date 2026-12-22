package it.unibo.the100dayswar.view;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import it.unibo.the100dayswar.commons.utilities.impl.IconLoader;

/**
 * Class that collects the warnings about the pictures that the views cannot load.
 */
public final class MissingPictures extends Handler {
    private static final Logger LOGGER = Logger.getLogger(IconLoader.class.getName());

    private final List<String> messages = new CopyOnWriteArrayList<>();

    /**
     * Starts to collect the warnings.
     */
    public void start() {
        LOGGER.addHandler(this);
    }

    /**
     * Returns the warnings collected so far.
     *
     * @return the messages, with the paths of the pictures
     */
    public List<String> getMessages() {
        return List.copyOf(this.messages);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void publish(final LogRecord record) {
        this.messages.add(record.getMessage());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void flush() {
        // Nothing is kept waiting
    }

    /**
     * Stops collecting the warnings.
     */
    @Override
    public void close() {
        LOGGER.removeHandler(this);
    }
}
