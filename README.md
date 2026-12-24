# KOZAK Weapon System

Futurystyczny, fikcyjny system ekwipunku do Minecraft 1.21.4.

## Moduły
- `Kozak-Paper` — plugin dla Paper 1.21.4.
- `Kozak-Fabric` — mod Fabric 1.21.4 do singleplayera.
- `.github/workflows/build.yml` — automatyczne budowanie plików JAR.

## Wymagania
- Java 21
- Paper 1.21.4 (plugin)
- Fabric Loader 0.16.10+ i Fabric API (mod)

## Komendy
- `/bronie` — futurystyczne menu.
- `/bronie crafting` — katalog fikcyjnych receptur.

Projekt używa wyłącznie fantastycznych przedmiotów energetycznych i abstrakcyjnych efektów gry; nie odwzorowuje rzeczywistej broni.

## Budowanie
Uruchom w katalogu głównym:
```bash
gradle :Kozak-Paper:build :Kozak-Fabric:build
```
Pliki JAR pojawią się w katalogach `Kozak-Paper/build/libs` i `Kozak-Fabric/build/libs`.
