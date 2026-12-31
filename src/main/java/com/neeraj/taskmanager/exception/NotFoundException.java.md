<!-- Author: Neeraj Singh -->
# NotFoundException.java

Kisi method se `null` return karna aksar aage chalkar `NullPointerException` ban jata hai. Jab employee ID ya task ID DB me na mile, to `Optional.orElseThrow(...)` ke saath seedha `NotFoundException` throw karna zyada clean lagta hai.
