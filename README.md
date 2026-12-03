# NEXORA CORE

**NEXORA CORE** is the modular foundation for NEXORA SMP, built for Paper 1.21.x and Java 21 with NEXORA VOID visual branding.

## Current implementation

- Lifesteal hearts: kill rewards, death penalty, min/max limits, persistent player data.
- Heart fragments: withdraw with `/hearts withdraw <amount>` and right-click to consume.
- SQLite persistence for hearts and basic kill/death counters.
- MiniMessage-based configurable messages and NEXORA VOID styling.
- Admin reload/version commands with permission checks.
- Maven build and GitHub Actions artifact workflow.

## Build

Requires JDK 21 and Maven 3.9+.

```bash
mvn clean verify
```

The shaded plugin JAR is written to `target/nexora-core-1.0.0-SNAPSHOT.jar`.

## Install

1. Build the project.
2. Copy the JAR from `target/` into the Paper server's `plugins/` directory.
3. Start the server once to generate `plugins/NexoraCore/config.yml`.
4. Configure settings and restart or run `/nexora reload`.

## Commands

| Command | Permission | Description |
|---|---|---|
| `/nexora version` | — | Show plugin version |
| `/nexora reload` | `nexora.admin` | Reload configuration |
| `/hearts` | `nexora.hearts` | View current hearts |
| `/hearts withdraw <amount>` | `nexora.hearts.withdraw` | Withdraw heart fragments |

## Compatibility

- Paper 1.21.x (compiled against Paper API 1.21.1)
- Java 21
- SQLite bundled in the plugin

Vault, LuckPerms, PlaceholderAPI, DecentHolograms and DiscordSRV are declared as optional integrations; their functional adapters are being implemented in later modules.

## Roadmap

Economy/Vault adapter, MySQL storage, Auction House, six configurable crates, PvP systems, events, gangs, warps, leaderboards, animated GUIs and external integrations.

**No roadmap item is represented as implemented until its code and tests are merged.**
