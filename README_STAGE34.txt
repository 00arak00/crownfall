CROWNFALL 5E — STAGE 34: BARDIC INSPIRATION COMBAT INTEGRATION

This cumulative package builds on Stage 33 and adds a working Bardic Inspiration
combat adapter for the 2014 Player's Handbook Bard feature.

NEW COMMAND
  5E INSPIRE <target name>

A Bard character can grant one inspiration die to another living creature in the
same room. The die scales by Bard level: d6 (levels 1-4), d8 (5-9), d10 (10-14),
and d12 (15-20). Uses equal the Bard's Charisma modifier, minimum one. The Bard's
resource is persisted using the existing MOB tattoo resource ledger. A recipient
can hold only one unused Bardic Inspiration die at a time.

COMBAT INTEGRATION
The next attack roll by the recipient is checked normally first. If it already
hits, the Inspiration die is preserved. If the unmodified attack roll misses, the
die is rolled and added to the attack total. A natural 1 remains an automatic miss;
a natural 20 remains a critical hit and does not consume the die. The die is consumed
when applied, even if it does not turn the miss into a hit.

LIMITATIONS
- CoffeeMud does not provide tactical 60-foot distances, so same-room targeting is
  used as a conservative range approximation.
- This adapter currently applies to attack rolls only. It does not yet support
  ability checks or saving throws.
- The 10-minute expiration is not enforced yet; an unused die persists until used
  or otherwise removed.
- This is an automatic combat adapter; there is no player prompt to decide after
  seeing the d20 result. It preserves the die if the base roll already hits.
- Bardic Inspiration's additional subclass uses and special interactions are not
  implemented here.

VALIDATION PERFORMED
- Targeted Java 8 source/target compilation of Crownfall5eActiveFeatures.java,
  Crownfall5eCombat.java, Crownfall5e.java, and the new test source: PASS.
- All 19 Stage 33 cumulative suites plus the new Bardic Inspiration suite: PASS
  (20 total).
- ZIP integrity: verified after packaging.

NOT VERIFIED
- Full clean Ant build.
- Live CoffeeMud startup with the cumulative package.
- Multiplayer Bard-to-ally inspiration and actual live combat.

Use Stage 34 as the next cumulative development baseline. Test in a separate
CoffeeMud installation and keep production files backed up.
