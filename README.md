# NEXORA CORE

Modular Paper 1.21.x SMP plugin for NEXORA SMP. Java 21, SQLite persistence and NEXORA VOID branding.

## Implemented
- Lifesteal: persistent hearts, kill rewards, death penalties, heart limits and withdrawable heart fragments.
- Economy: persistent balances, /coins and atomic /pay player amount.
- Coin shop GUI: /shop with purchase and refund handling.
- Persistent warps: /setwarp name and /warp name or list.
- Six configurable crate tiers with key items, GUI selection and random rewards. Admin: /crates key give player amount crate.
- Player stats: /stats [player], showing kills, deaths, K/D, hearts and coins.
- Bounty board core: /bounty set amount player; placed bounty is escrowed from the poster and paid to the player who eliminates the target.
- /nexora version and permission-protected /nexora reload.

## Build
Requires JDK 21 and Maven 3.9+. Run: mvn clean verify
Output: target/nexora-core-1.0.0-SNAPSHOT.jar

## Install
Copy the JAR into Paper's plugins directory and restart. Player data is stored in plugins/NexoraCore/nexora.db.

## Planned, not yet implemented
Auction House, MySQL backend, Vault economy provider, gangs, KOTH, supply drops, duels, PlaceholderAPI expansion and DiscordSRV/DecentHolograms adapters.
