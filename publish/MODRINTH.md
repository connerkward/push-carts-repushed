# Modrinth listing: Push Carts: Repushed

Field values for the project and version forms (the upload script reads `publish.json`).

## Project
- Title: Push Carts: Repushed
- Slug: `push-carts-repushed` (recheck `GET https://api.modrinth.com/v2/project/push-carts-repushed` is 404 before creating)
- Summary: A hand-pulled push cart for 1.21.1: haul it by hand, carry 9 stacks, wear out its wheels and fit a spare. Standalone.
- Project type: mod
- Categories: transportation, storage
- Environment: client_side required, server_side required
- License: MIT (SPDX `MIT`)
- Source and issues: https://github.com/connerkward/push-carts-repushed, https://github.com/connerkward/push-carts-repushed/issues
- Icon: `publish/icon.png`

## Version form
- Version number: `1.0.0`; name `Push Carts: Repushed 1.0.0`
- Loader: NeoForge. Game version: 1.21.1
- File: `pushcarts-neoforge-1.21.1-1.0.0.jar`
- Dependencies: none
- Changelog: the 1.0.0 section of `CHANGELOG.md`

## Description (markdown body)

**Push Carts: Repushed** adds a hand cart you pull yourself. It carries 9 stacks, slows you down, and its wheels wear out. **Standalone: needs only NeoForge 1.21.1, no other mod.** Install on both client and server. Written from scratch, MIT licensed.

### Using it
- Recipe: a boat, two Cart Wheels and an iron ingot (axle). A Cart Wheel is four sticks around an iron nugget.
- Right-click the placed cart to take hold; right-click again to let go. It trails you by a short handle, climbs one-block steps, and lets go if you get more than 6 blocks ahead.
- Sneak + right-click opens its storage: 9 slots by default (config 1 to 3 rows). Hit it to pick it up; the contents drop.
- It slows you by 30%, up to 30% more as it fills (about 60% of normal walking speed when full).

### Wheels
- Wheels wear with the distance you haul it. Blocks in the tag `tradewind_push_carts:roads` (path, gravel, cobblestone, stone bricks) wear at 0.5x; a full cart wears up to 50% faster. Default: about 2000 blocks off-road to a broken wheel.
- Action-bar messages mark worn, damaged and broken. A broken cart is let go, held still, and drawn crashed: a missing wheel, rolled onto its axle, smoking.
- Right-click it with a Cart Wheel to fully repair it, or with iron ingots (35 wear each). Wear never destroys the cart.

### Config
`config/tradewind_push_carts-common.toml`: `pushCart.slowdown` (0.3), `pushCart.loadSlowdown` (0.3), `pushCart.storageRows` (1), `wear.blocksPerPoint` (20), `wear.roadMultiplier` (0.5), `wear.loadCap` (0.5), `wear.ironWearPerIngot` (35), `messages`.

### Coming from Wagons and Carts for Icy's Better Horses
The push cart used to live in that mod as `tradewind_wagons:push_cart`. Carts and items from old worlds convert to this mod's `tradewind_push_carts:push_cart` through registry aliases (also from `wagonwear:push_cart`). Aliases only apply while the old namespace does not register that id; wear and the old wheel item are not carried over.
