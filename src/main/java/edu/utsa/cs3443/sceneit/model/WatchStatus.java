package edu.utsa.cs3443.sceneit.model;

/**
 * Identifies the two stored watch states and the controller's SceneIt view
 * Media entries use WANT_TO_WATCH or WATCHED. SCENEIT selects a view of watched
 * entries with favorite scenes; it is not a separate stored watch state.
 */
public enum WatchStatus {
    /** Not yet watched - has no rating, or Sceneit */
    WANT_TO_WATCH,
    /** Has a rating, may have a Sceneit */
    WATCHED,
    /** Selects entries with favorite scenes for the SceneIt view */
    SCENEIT
}
