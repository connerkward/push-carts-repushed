# Manual release checklist: Push Carts: Repushed 1.0.0 (NeoForge 1.21.1)

Version from `gradle.properties` (`mod_version`). `JAVA_HOME=<jdk21> ./gradlew build` -> `build/libs/pushcarts-neoforge-1.21.1-1.0.0.jar`.

1. `python3 tools/publish/export.py pushcarts-repushed` and `python3 tools/publish/publish.py pushcarts-repushed --dry-run` clean.
2. Lean boot with only this jar (standalone proof), then with wagonwear 1.1.0 + Icy's + GeckoLib.
3. Public repo `connerkward/push-carts-repushed` exists; icon, banner, gallery in `publish/`.
4. Slug recheck on Modrinth (404 expected) and CurseForge.
5. Old-world check: a world with `tradewind_wagons:push_cart` entities loads them through the aliases.
