<!-- Author: Neeraj Singh -->
# DatabaseException.java

Unchecked wrapper around JDBC errors that also carries a `troubleshootingTip` field. Making it a `RuntimeException` keeps `throws SQLException` out of the service layer signatures so services stay decoupled from JDBC.
