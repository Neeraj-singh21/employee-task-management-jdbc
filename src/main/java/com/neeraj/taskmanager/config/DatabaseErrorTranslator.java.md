<!-- Author: Neeraj Singh -->
# DatabaseErrorTranslator.java

Maps raw `SQLException` SQLStates and MySQL error codes (`1045`, `1049`, `1146`, `1062`, `1451`/`1452`, connection failures) to readable messages and a first troubleshooting check.

Centralizing this keeps repository catch blocks down to one line. For anything unrecognized, it still surfaces the error code, SQLState, and raw message so debugging stays transparent.
