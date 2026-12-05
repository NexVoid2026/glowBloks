# Glow Blocks (Fabric, Minecraft 26.x)

Bouton « Blocs lumineux » sous « Déconnexion » dans le menu pause → écran de réglages :
activer/désactiver, couleur du contour, rayon, recherche + grille de sélection des blocs.
Quand c'est activé, les blocs choisis brillent à travers les murs (entités fantômes client-side avec effet Glowing).

## Build
1. Régénère `gradle.properties` / `build.gradle` depuis https://fabricmc.net/develop (MC 26.x) et garde le dossier `src/`.
2. `./gradlew build` → `build/libs/glowblocks-1.0.0.jar`

## Points d'API à vérifier au premier build (26.3)
- `ClientLevel.addEntity(Entity)` / `removeEntity(int, RemovalReason)` (GlowScanner)
- `GuiGraphicsExtractor.text/fill/item/setTooltipForNextFrame` (GlowConfigScreen)
- `Identifier.tryParse` (GlowConfig)
