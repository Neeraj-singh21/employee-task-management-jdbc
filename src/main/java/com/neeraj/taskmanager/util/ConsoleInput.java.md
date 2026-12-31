<!-- Author: Neeraj Singh -->
# ConsoleInput.java

Every method reads via `scanner.nextLine().trim()` before parsing, sidestepping Scanner's classic `nextInt()` leftover-newline bug and preventing crashes on bad typing.

The `*WithDefault` helpers power the update screens (Options 4 and 10), letting users press Enter to leave unchanged fields alone.
