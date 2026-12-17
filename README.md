# Push Carts: Repushed (`tradewind_push_carts`) - NeoForge 1.21.1

A hand-pulled push cart. Standalone: only NeoForge 21.1.x (built against 21.1.268, Java 21), no other mod. Install on client and server. MIT. Written from scratch.

- Recipe: boat + 2 Cart Wheels + iron ingot; Cart Wheel = 4 sticks around an iron nugget.
- Right-click to grab / let go; sneak + right-click for 9-slot storage; hit to pick up.
- Puller slowed 30% (+ up to 30% by fill). Wheels wear with distance (roads 0.5x, full cart up to +50%), break at 100, crashed look; repair with a Cart Wheel or iron ingots.
- Config `config/tradewind_push_carts-common.toml`; road tag `tradewind_push_carts:roads` is datapack-overridable.
- Old ids `tradewind_wagons:push_cart` and `tradewind_wagons:push_cart` (item + entity) are registry aliases of `tradewind_push_carts:push_cart`. They only resolve while no loaded mod still registers that old id (wagonwear 1.1.0+ does not). Wear and the old Icy's wheel are not carried over.

Build: `JAVA_HOME=<jdk21> ./gradlew build`. Art: `python3 tools/gen_art.py`.
