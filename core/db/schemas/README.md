# Room schemas

The v1 schema source is available at commit `b5fa3be3c46fec9e1944c61a182e221af9e018dc`.
The checked-in JSON files are provisional schema snapshots derived from the entity definitions; the Room compiler has not been run in the current environment.

Before accepting this change, generate v1 in a separate checkout of that commit with `./gradlew :core:db:kspKotlinJvm` (or the actual JVM KSP task), replace 1.json with the compiler output, remove only the provisional 2.json, regenerate v2 on lab/04 with 1.json present, and verify the schema diff and migration tests. Remove this note after verification. Do not use destructive migration.

Lab 5 adds an explicit 2 → 3 migration. Generate the v3 schema from the Room compiler after verifying v1 and v2; no hand-written v3 export is included. Run the migration tests for both upgrade paths before treating the schemas as verified.

Lab 6 adds the explicit 3 → 4 migration for nullable catalog page metadata. Generate v3 from the lab 5 commit and v4 from lab 6 with the Room compiler; neither is a hand-written export. Verify the upgrade paths before treating the schemas as verified.
