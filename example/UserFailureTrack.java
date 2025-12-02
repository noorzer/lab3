package org.example;

/**
 * This class tracks failed login attempts for a user and manages temporary blocking.
 *
 * <p>Features:</p>
 * <ul>
 *     <li>Counts the number of failed login attempts.</li>
 *     <li>Blocks the user for a specified amount of time after too many failures.</li>
 *     <li>Automatically resets the failure counter after the block period ends.</li>
 * </ul>
 */
public class UserFailureTrack {

    /** Number of failed login attempts for this user. */
    private int failureCounter = 0;

    /** Timestamp (in milliseconds) until which the user is blocked. */
    private long blockTime = 0;

    /**
     * Returns the number of failed login attempts.
     *
     * @return current failure counter value
     */
    public int getFailureCounter() {
        return failureCounter;
    }

    /**
     * Returns the timestamp until the user is blocked.
     *
     * @return block expiration time in milliseconds
     */
    public long getBlockTime() {
        return blockTime;
    }

    /**
     * Sets the number of failed login attempts.
     *
     * @param failureCounter new counter value
     */
    public void setFailureCounter(int failureCounter) {
        this.failureCounter = failureCounter;
    }

    /**
     * Increments the failure counter by one.
     */
    public void incrementFailureCounter() {
        failureCounter++;
    }

    /**
     * Blocks the user for a given number of seconds.
     * Also starts a background thread that resets the failure counter
     * and unblocks the user after the block time expires.
     *
     * @param time duration of the block (in seconds)
     */
    public void blockTransToSeconds(int time) {
        blockTime = System.currentTimeMillis() + time * 1000L;

        // Automatically reset failure count when block ends
        new Thread(() -> {
            try {
                Thread.sleep(time * 1000L);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            failureCounter = 0;   // reset attempts
            blockTime = 0;        // unblock
        }).start();
    }

    /**
     * Checks if the user is currently blocked.
     *
     * @return true if the current time is before blockTime, false otherwise
     */
    public boolean isBlocked() {
        return System.currentTimeMillis() < blockTime;
    }
}
