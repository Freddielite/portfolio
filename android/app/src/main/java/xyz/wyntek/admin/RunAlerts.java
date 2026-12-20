package xyz.wyntek.admin;

/**
 * Decides what to tell you about one repo from the last state the phone saw and the
 * state the site reports now. Pure logic with no Android classes, so it is easy to test.
 *
 * What the phone remembers per repo is "failing:<commit>" or "passing:<commit>" (the last
 * clear state), plus the last commit it told you was running.
 *   - failing on a commit it has not told you about  -> FAILED (a new failure, or still failing after a new push)
 *   - passing now, and it was failing                -> FIXED
 *   - passing now on a new commit (it was passing before, or you were told it started) -> PASSED
 *   - running on a commit it has not told you about  -> STARTED
 *   - anything else (same failure, same pass, nothing new) -> nothing
 */
final class RunAlerts {

    static final String FAILED = "failed";
    static final String FIXED = "fixed";
    static final String PASSED = "passed";
    static final String STARTED = "started";

    private RunAlerts() {}

    static String key(String state, String sha) {
        return state + ":" + sha;
    }

    /**
     * `was` is the last clear state the phone stored (null if it never saw the repo).
     * `started` is the commit it last announced as running (null if none).
     * Returns FAILED, FIXED, PASSED or null.
     */
    static String decide(String was, String started, String state, String sha) {
        if ("failing".equals(state)) return key(state, sha).equals(was) ? null : FAILED;
        if ("passing".equals(state)) {
            if (was != null && was.startsWith("failing:")) return FIXED;
            if (key(state, sha).equals(was)) return null;
            if (was != null) return PASSED; // passing before, on an older commit
            return !sha.isEmpty() && sha.equals(started) ? PASSED : null; // first clear state, but you saw it start
        }
        return null;
    }

    /** Same as above, for a phone that never announces a start. */
    static String decide(String was, String state, String sha) {
        return decide(was, null, state, sha);
    }

    /** A push that is running now and has not been announced yet. Returns STARTED or null. */
    static String decideStart(String started, String sha) {
        return !sha.isEmpty() && !sha.equals(started) ? STARTED : null;
    }

    /** "me/site" -> "site". */
    static String shortName(String repo) {
        int i = repo.indexOf('/');
        return i >= 0 && i < repo.length() - 1 ? repo.substring(i + 1) : repo;
    }
}
