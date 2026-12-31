// Author: Neeraj Singh
// Project 2: Employee Task Management System (JDBC + MySQL 8)

package com.neeraj.taskmanager.exception;

/**
 * Ye custom exception raw JDBC SQLException ko wrap karke beginner ko simple Hinglish
 * message aur pehla troubleshooting step batati hai.
 * Isse user ko bada aur darawna stack trace dekhne ki zaroorat nahi padti.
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
