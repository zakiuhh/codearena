package com.codearena.app;

/**
 * Convenience launcher delegating to CodeArenaApp.main so both modular JDKs
 * and classpath-based JavaFX runtimes launch cleanly.
 */
public final class CodeArenaLauncher {

    private CodeArenaLauncher() {
    }

    public static void main(String[] args) {
        CodeArenaApp.main(args);
    }
}
