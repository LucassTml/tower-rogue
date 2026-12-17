package io.github.lucasstml.towerrogue.update;

/** Where new versions come from. Everything here may block and runs on the update thread. */
interface UpdateSource {
    /**
     * @param version the new version, for the button
     * @param commits new commits when the version number did not change, otherwise 0
     * @param blocked one line on why it cannot be installed as things are, or null
     * @param page    offer the release page instead
     */
    record Found(Version version, int commits, String blocked, boolean page) {
    }

    /** Told about the work: a short text and a share from 0 to 1, or -1 when unknown. */
    interface Progress {
        void at(String text, double share);
    }

    /** Names the installed copy; a remembered answer is only good while this stays the same. */
    String installed();

    /** Looks for something newer; null when this copy is the newest. */
    Found check() throws UpdateException;

    /** Brings the new version into a staging folder and proves that it starts. The installed game is not touched. */
    Staging prepare(Found found, Progress progress) throws UpdateException;
}
