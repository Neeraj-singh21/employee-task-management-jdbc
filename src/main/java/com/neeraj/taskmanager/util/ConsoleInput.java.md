<!-- Author: Neeraj Singh -->
# ConsoleInput.java

Java console apps me `scanner.nextInt()` ke baad `nextLine()` skip ho jana classic beginner headache hai. Yahan har method `scanner.nextLine().trim()` padh kar parse karta hai, isliye woh newline bug kabhi aata hi nahi.

`readLineWithDefault()` jaise methods update screens (Option 4 aur 10) ke liye banaye hain — agar user ko koi field change nahi karni to bas Enter daba de, purani value bani rahegi.
