package io.github.lucasstml.towerrogue.update;

/** Carries one line for the player that says why an update did not happen. */
final class UpdateException extends Exception {
    /** True when the answer is final for now (a private repository, say), so asking again soon is pointless. */
    final boolean answered;
    /** True when the release page is the way out. */
    final boolean page;

    private UpdateException(String message, boolean answered, boolean page, Throwable cause) {
        super(message, cause);
        this.answered = answered;
        this.page = page;
    }

    UpdateException(String message) {
        this(message, false, false, null);
    }

    UpdateException(String message, Throwable cause) {
        this(message, false, false, cause);
    }

    static UpdateException answered(String message) {
        return new UpdateException(message, true, false, null);
    }

    static UpdateException withPage(String message) {
        return new UpdateException(message, false, true, null);
    }
}
