# Changelog

Format: [Keep a Changelog](https://keepachangelog.com/en/1.1.0/). Jar name: `pushcarts-neoforge-1.21.1-<version>.jar`.

## [1.0.1]

- When you run too far ahead and the cart slips out of your hands, a message says so.

## [1.0.0]

First release as its own mod, for Minecraft 1.21.1 on NeoForge. Needs nothing but NeoForge. The push cart was part of Wagons and Carts for Icy's Better Horses (`tradewind_wagons`) until its 1.1.0.

### Added
- Push cart (`tradewind_push_carts:push_cart`): grab and haul by hand, 9-slot storage (sneak + right-click), slows the puller 30% plus up to 30% more as it fills.
- Wheels wear with distance (roads 0.5x, full cart up to +50%); at 100 wear the cart breaks down, is let go and held still, and is drawn crashed on clients.
- Cart Wheel item (`tradewind_push_carts:cart_wheel`): four sticks around an iron nugget. Right-click the cart with a wheel (full repair) or iron ingots (35 wear each).
- Vanilla-only recipe: a boat, two Cart Wheels and an iron ingot.
- Registry aliases from `tradewind_wagons:push_cart` and `tradewind_wagons:push_cart` (item and entity) so old worlds keep their carts.
- Config `config/tradewind_push_carts-common.toml`.

### Changed from the push cart in wagonwear
- Wear and breakdown are the cart's own; no shared wagon wear, no Icy's wheel item, no Farrier Station service. The old wheel item and per-cart wear are not migrated.
- The cart's wear multiplier is folded into `wear.blocksPerPoint` (default 20 = the old 60 / 3x).
