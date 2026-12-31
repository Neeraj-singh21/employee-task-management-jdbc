// Author: Neeraj Singh

package com.neeraj.taskmanager.exception;

/**
 * Wraps raw JDBC failures with a readable message and a practical first check
 * so users do not have to dig through long stack traces.
 */
public class DatabaseException extends RuntimeException {

    private final String troubleshootingTip;

    public DatabaseException(String userFriendlyMessage, String troubleshootingTip, Throwable cause) {
        super(userFriendlyMessage, cause);
        this.troubleshootingTip = troubleshootingTip;
    }

    public DatabaseException(String userFriendlyMessage, String troubleshootingTip) {
        super(userFriendlyMessage);
        this.troubleshootingTip = troubleshootingTip;
    }

    public String getTroubleshootingTip() {
        return troubleshootingTip;
    }
}
