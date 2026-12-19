# Verification

## Performed in generation environment

- Project layout, Gradle wrapper presence, Xcode project source membership, scheme references, icon assets and ZIP integrity checked with a local static verifier.
- SQL schema and all five SQL statements executed against Python SQLite in memory (not the generated Kotlin driver).
- Attempted to run the Gradle wrapper. It reached the distribution download, then failed with "Network is unreachable". No Gradle compilation or Kotlin tests could run.
- The environment is Linux; Xcode, iOS SDK and Android SDK are unavailable. Swift/Objective-C framework interop, Android compile and both runtime UIs still need validation on a real development machine.
- GitHub workflows were included but have not run. Live Open-Meteo requests are unverified.

## Manual acceptance checklist

- [ ] Android Gradle sync and debug build on JDK 17
- [ ] Android opens onboarding; sample trips displayed
- [ ] iOS framework builds on selected simulator architecture; launch succeeds
- [ ] Create/edit/delete trip; invalid dates rejected
- [ ] Add/edit/remove itinerary; dates outside trip rejected
- [ ] Toggle packing item; restart app and confirm persistence
- [ ] Add/edit/remove expenses; verify totals; reject currency change with expenses
- [ ] Refresh current weather online; turn network off and verify cached result
- [ ] Share summary and switch dark/light appearance
- [ ] Shared JVM + native tests, Android and iOS UI tests, CI
