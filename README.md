# Rename Tag

Mod Fabric pour Minecraft 26.2 permettant de renommer en masse les stacks identiques depuis l'enclume vanilla.

Developpement : LaChenillePend

## Utilisation

1. Ouvre une enclume.
2. Place l'item a renommer dans le premier slot.
3. Entre le nouveau nom.
4. Active le bouton `Bulk : ON`.
5. Clique sur le resultat.

Le mod renomme alors tous les stacks du meme item dans ton inventaire. Par exemple, si tu renommes un stack de dirt avec le mode bulk active, tous les autres stacks de dirt de ton inventaire prennent le meme nom.

Le bouton est desactive par defaut a chaque ouverture de l'enclume. La touche configurable dans les keybinds Minecraft permet aussi d'activer ou desactiver le mode bulk. Par defaut, elle est sur `Left Shift`.

En multijoueur, le jar doit etre installe cote client et cote serveur. Sans le mod sur le serveur, Minecraft n'autorise pas le renommage en masse de l'inventaire, le cout d'XP ni l'usure de l'enclume ; le clic retombe alors sur le comportement vanilla.

Le cout est calcule par stack : si l'enclume demande 1 niveau et que 5 stacks sont concernes, le mod essaie de payer 1 niveau par stack. Si tu n'as pas assez d'XP pour tout, il renomme seulement les stacks qu'il peut payer puis s'arrete.

L'enclume s'use aussi une fois par stack, avec la meme chance vanilla de 12%. Si elle casse pendant le renommage, l'operation s'arrete.

Les joueurs en creatif ne paient pas l'XP et n'usent pas l'enclume.

## Build

```powershell
.\gradlew.bat build
```

Pour une version precise :

```powershell
.\gradlew.bat -p versions\1.21.1 clean build "-Pminecraft_version=1.21" "-Pyarn_mappings=1.21+build.9" "-Pfabric_api_version=0.102.0+1.21" "-Pcompat_source=1.21.1"
.\gradlew.bat -p versions\1.21.1 clean build
.\gradlew.bat -p versions\1.21.1 clean build "-Pminecraft_version=1.21.11" "-Pyarn_mappings=1.21.11+build.6" "-Pfabric_api_version=0.141.4+1.21.11"
.\gradlew.bat clean build "-PtargetVersion=26.1"
.\gradlew.bat clean build "-PtargetVersion=26.1.1"
.\gradlew.bat clean build "-PtargetVersion=26.1.2"
.\gradlew.bat clean build "-PtargetVersion=26.2"
```

Pour generer toutes les variantes supportees :

```powershell
.\scripts\build-all.ps1
```

Les fichiers du mod sont generes dans `build/libs/`, puis copies dans `dist/` par le script multi-version.

Pour generer les jars regroupes a publier sur Modrinth :

```powershell
.\scripts\build-modrinth.ps1
```

Les fichiers regroupes sont copies dans `dist-modrinth/`.
