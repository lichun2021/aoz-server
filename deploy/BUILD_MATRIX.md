# AOZ Server 23-Module Build & Deployment Boundary Matrix

This document defines the exact compilation boundary, source-root layout, offline Maven dependency status, and single-server deployment scope for all **23 Maven modules** in `aoz-server`.

## 1. Authoritative Single-Server Architecture Boundary

- **Single-Server 8 Services** (managed exclusively by `deploy/manage.sh`, delegated by `deploy/scripts/manage.sh`):
  1. `mysql` (`3306`)
  2. `memcached` (`11211`)
  3. `aoz-sso` (`9621`) — `services/sso-server`
  4. `aoz-payment` (`9521`) — `services/payment-server`
  5. `aoz-gameserver` (`9721` HTTP / `9722` TCP) — `services/game-server`
  6. `aoz-chat` (`9801` HTTP / `9802` TCP) — `services/chat-server`
  7. `aoz-gmtool` (`8080`) — `services/ops/gm-tool`
  8. `aoz-cdn` (`8088`) — local static AssetBundle HTTP server
- **Same-Tree / Same-Version Core Release Modules (7 Maven modules)**:
  - `framework`, `services/game-server`, `services/payment-server`, `services/sso-server`, `services/chat-server`, `services/ops/gm-tool`, and `services/cross/cross-kingdom-war` (schema/protocol-aligned with `game-server` / `framework`, not deployed as a standalone cross-server process).
  - **Rule**: All 7 modules MUST be built from the exact same Git commit & tree (`HEAD^{tree}`), produce non-empty `.class` output (0 errors), and carry matching commit/tree stamps in `release-manifest.json`. Mixing versions across modules is strictly forbidden.
- **Out-of-Scope Cross-Server Processes (9 modules under `services/cross/*`)**:
  - Not deployed as standalone processes in the single-server closed loop.

## 2. Full 23-Module Offline Compilation Matrix

> Verified offline (`mvn -o`, JDK `1.8.0_202`, Maven `3.9.9`) from clean Git archive using isolated private Maven cache (`m2`). No silent empty-compile modules are permitted.

| # | Module Path | Scope | `<sourceDirectory>` | `.java` | Offline Status | `.class` | Notes / Dependency Boundary |
|---|---|---|---|---:|---|---:|---|
| 1 | `framework` | Single-Server Core | `${basedir}/src` | 208 | PASS (`install`) | 384 | Shared RPC / storage framework |
| 2 | `services/game-server` | Single-Server Core | `${basedir}/src` | 5929 | PASS (`install`) | 11446 | Main game server (`aoz-gameserver`) |
| 3 | `services/payment-server` | Single-Server Core | `${basedir}/src` | 57 | PASS (`compile`) | 125 | Payment server (`aoz-payment`) |
| 4 | `services/sso-server` | Single-Server Core | `${basedir}/src` | 91 | PASS (`compile`) | 179 | SSO server (`aoz-sso`) |
| 5 | `services/chat-server` | Single-Server Core | `${basedir}/src` | 36 | PASS (`compile`) | 39 | Chat server (`aoz-chat`), MySQL `5.1.48`, Java 1.8 |
| 6 | `services/ops/gm-tool` | Single-Server Core | `${basedir}/src` | 244 | PASS (`compile`) | 663 | Fixed: explicit `src` root (anti-empty-compile), removed `com.souhu:sendcloud`, fixed `Server`/`ServerGroup` Java 8 erasure clash, wired `lib/*.jar`, excluded 2 legacy JUnit files (`Test.java`, `commontools/TestAoz.java`) |
| 7 | `services/cross/cross-kingdom-war` | Core Protocol-Aligned (Not Deployed Standalone) | `${basedir}/src` | 88 | PASS (`compile`) | 117 | Same-tree protocol/schema companion |
| 8 | `services/cross/cross-laba` | Out-of-Scope Cross | `${basedir}/src` | 39 | PASS (`compile`) | 44 | Compiles offline; excluded from single-server deployment |
| 9 | `services/cross/cross-mine` | Out-of-Scope Cross | `${basedir}/src` | 54 | PASS (`compile`) | 68 | Compiles offline; excluded from single-server deployment |
| 10 | `services/cross/expedition-war` | Out-of-Scope Cross | `${basedir}/src` | 134 | PASS (`compile`) | 170 | Compiles offline; excluded from single-server deployment |
| 11 | `services/cross/legend-war` | Out-of-Scope Cross | `${basedir}/src` | 128 | PASS (`compile`) | 161 | Compiles offline; excluded from single-server deployment |
| 12 | `services/cross/royale-war` | Out-of-Scope Cross | `${basedir}/src` | 111 | PASS (`compile`) | 136 | Compiles offline; excluded from single-server deployment |
| 13 | `services/cross/survival-war` | Out-of-Scope Cross | `${basedir}/src` | 110 | PASS (`compile`) | 131 | Compiles offline; excluded from single-server deployment |
| 14 | `services/cross/valley-war` | Out-of-Scope Cross | `${basedir}/src` | 68 | PASS (`compile`) | 80 | Compiles offline; excluded from single-server deployment |
| 15 | `services/ops/antibot-server` | Out-of-Scope Ops | `${basedir}/src` | 27 | PASS (`compile`) | 30 | Compiles offline; excluded from single-server deployment |
| 16 | `services/ops/merge-tool` | Out-of-Scope Ops | `${basedir}/src` | 64 | PASS (`compile`) | 100 | Compiles offline; excluded from single-server deployment |
| 17 | `services/ops/nppa-server` | Out-of-Scope Ops | `${basedir}/src` | 34 | PASS (`compile`) | 38 | Compiles offline; excluded from single-server deployment |
| 18 | `services/cross/alliance-battle` | Out-of-Scope Cross | `${basedir}/src` | 116 | BLOCKED (Offline Dep) | 0 | Missing `mysql:mysql-connector-java:8.0.15` in offline cache |
| 19 | `services/activity-server` | Out-of-Scope Legacy | `${basedir}/src/` | 39 | BLOCKED (Legacy Private Dep) | 0 | Missing legacy internal artifact `com.camelgames.fantasylandserver:framework2:2.0.1-SNAPSHOT` |
| 20 | `services/icon-server` | Out-of-Scope Auxiliary | `${basedir}/src` | 45 | BLOCKED (Offline Dep) | 0 | Missing `com.amazonaws:aws-java-sdk:1.10.39` & `org.apache.httpcomponents:httpcore:4.3.3` in offline cache |
| 21 | `services/ops/idcard-server` | Out-of-Scope Ops | `${basedir}/src` | 31 | BLOCKED (Offline Dep) | 0 | Missing `io.github.classgraph:classgraph:4.0.0` in offline cache |
| 22 | `services/ops/phone-server` | Out-of-Scope Ops | `${basedir}/src` | 24 | BLOCKED (Offline Dep) | 0 | Missing `io.github.classgraph:classgraph:4.0.0` in offline cache |
| 23 | `services/ops/robot` | Out-of-Scope Test Tool | *Undeclared (`src/main/java` default)* | 171 | BLOCKED (Non-Standard Root + Offline Deps) | 0 | Undeclared `<sourceDirectory>` (would empty-compile if deps resolved) + missing `cn.hutool:hutool-all:5.8.11`, `akka-actor-typed_2.13:2.7.0`, `logback-classic:1.2.3` |
