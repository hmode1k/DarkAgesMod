package com.darkages.api;

/**
 * Entry point information for addon mods.
 *
 * <p>Everything in {@code com.darkages.api} is a promise to addon authors. A change that breaks
 * addons must increase {@link #API_VERSION} and be listed in the changelog.
 */
public final class DarkAgesApi {
    /** Increases whenever the API changes in a way that can break addons. */
    public static final int API_VERSION = 1;

    private DarkAgesApi() {
    }
}
