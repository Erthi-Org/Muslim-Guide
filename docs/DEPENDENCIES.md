# Dependency policy
Pinned build plugins: AGP 8.10.1, Kotlin/Compose compiler 2.4.21; Gradle 8.14.4; Java 17; Android API 35, minimum 26. UI BOM 2024.12.01. See app/build.gradle.kts for exact library versions.

`:app:dependencyInventory` resolves the actual runtime artifacts, writes coordinates and SHA-256, and rejects unreviewed dependency families. The current families use Apache-2.0 (AndroidX, Kotlin, JetBrains, Google Android/Guava annotations). Material icons are code-native Apache-2.0 vector assets tinted per module; no paid Canva elements were copied. Original Erthi launcher vector is part of this repository.

The publisher-derived pins below cover the Debug runtime artifacts. Component notices and strict Gradle verification for the complete build graph remain release work.

The debug inventory task also generates `app/build/debug-runtime.cdx.json`, a CycloneDX 1.5 catalog of resolved debug-runtime artifacts with SHA-256. The inventory reports bytes resolved during the build. Independent checksum provenance, per-component license verification and release inventory remain open.

## Debug runtime pin set

The 79 distinct artifact identities in [DEBUG_RUNTIME_PINS.tsv](DEBUG_RUNTIME_PINS.tsv) were checked on 2026-11-29. The original runtime report counted 80 resolved entries because Gradle resolved the same AndroidX Core AAR twice with an identical digest. CycloneDX now emits one component per PURL and fails if two artifacts claim the same identity with different digests.

Each pin was calculated from artifact bytes independently fetched from Google Maven or Maven Central and matched to the verified PR #8 Debug report. The listed POM or inherited parent POM declares Apache-2.0. CI checks the freshly resolved artifact list and every SHA-256 against the pins. The pin set covers Debug runtime artifacts. Gradle plugins, compiler/test tooling, redistribution notices and release-specific dependencies require separate review.

An archive member scan found embedded Apache license files in five AndroidX Navigation AARs. Component redistribution and notice review still requires the applicable source notices and review of how they are included in final packaging.


## Build tooling and advisory review

`:buildToolingInventory` records the Java and Gradle versions and hashes the resolved Gradle plugin classpath artifacts, including AGP and Kotlin tooling. CI emits the TSV alongside the Debug runtime inventory. Publisher verification for the build tooling graph, Android SDK and release inventory remains open.

A [public OSV batch query](https://google.github.io/osv.dev/post-v1-querybatch/) on 2026-11-29 returned no advisory IDs for the 79 distinct Maven package versions in the Debug runtime pin set. This is a point-in-time lookup of those coordinates. The GitHub App token could not read private Dependabot alerts. The lookup leaves the build tools, Android platform, and unlisted supply-chain risks outside its scope.


### Kotlin tooling update

A public OSV lookup of the previous build-plugin classpath returned 49 distinct advisory IDs across 13 of 144 Maven versions. The Kotlin Gradle plugin moved from 2.2.21 to 2.4.21 for [GHSA-r937-wjx7-w2jp](https://osv.dev/vulnerability/GHSA-r937-wjx7-w2jp). The Compose compiler uses the same Kotlin version and Gradle moved to 8.14.4. Java bytecode still targets 17. The only changed Debug runtime identity is the Kotlin standard library JAR, whose new SHA-256 was calculated from separately fetched Maven Central bytes and checked against the resolved build.

Remaining build-tool matches require applicability review and a supported AGP/tooling update. Runtime, build tools and private Dependabot visibility are separate evidence sources.


A follow-up public OSV query after the Kotlin update returned 48 IDs across 12 of 142 build-plugin coordinates. The Kotlin advisory no longer appeared. All 79 current runtime coordinates returned no advisory IDs. A local AGP 8.13.2 inventory probe had the same 48 build-plugin matches and kept the runtime digest set intact. That probe resolved dependencies only. AGP 8.10.1 remains pinned while the outstanding toolchain advisories are triaged.
