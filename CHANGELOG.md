# Changelog

## 1.4.2

### New
- **Durability Config (`config/soulscraft_tarnished_legacy.json`):** added `armorDurabilityMultiplier` and `weaponDurabilityMultiplier` (default `1.0`, configurable `0.25–5.0`) so players and modpacks can scale armor, weapon, and shield durability without changing default balance.

## 1.4.1

### Changes
- **Config (`config/soulscraft_tarnished_legacy.json`):** added `relicUsesPerItem` (default `1`, configurable `1–4`) and `relicLootChanceMultiplier` (default `1.0`, configurable `0.0–5.0`).
- **Relics:** now single-use by default (stackable up to 16, consumed on crafting); setting `relicUsesPerItem` to `2–4` restores multi-use durability bars.
- **Loot Rebalance:** significantly reduced relic drop chances across structures and Ghasts, removed bonus rolls, required player kills for Soul in a Bottle, and moved Radahn's **Fallingstar Remnant** from Abandoned Mineshafts to End Cities and Bastion Treasure rooms.

## 1.4.0

### New
- **Black Knife Armor:** full animated set with +15% movement speed, stealth Invisibility while crouching, and Shadow Ambush bonus damage from stealth.
- **Black Knife:** curved dagger that can sap max health and inflict Wither, with a right-click **Blade of Death** crimson wave skill.
- **Malenia's Armor:** full animated set with +10% attack speed and rally health recovery on melee hits after taking damage.
- **Hand of Malenia:** long katana that builds up Blood Loss, with a right-click **Waterfowl Dance** 3-burst slash flurry.
- **Saw Cleaver:** animated transforming trick weapon that toggles on right-click between its swift serrated form (Blood Loss + Speed) and its extended cleaver form (higher damage, sweeping cleave, and +1.25 reach on Forge).
- **New Relics:** **Black Knifeprint** (Nether Fortress bridges and Stronghold libraries) and **Unalloyed Gold Needle** (Jungle Temples and Bastion Remnants) for crafting the new sets and weapons.
- **Better Combat** profiles, crafting recipes, recipe unlocks, death messages, and advancement support for all new gear.

## 1.3.3

### Fixes
- **Better Combat:** fixed the Nagakiba, Night's Cavalry Glaive, and Golden Halberd failing to hit or deal damage on 1.20.1 by switching them from inline 1.21.1 attributes to Better Combat's built-in `katana`, `glaive`, and `halberd` parent presets.

## 1.3.1

First release for **Minecraft 1.20.1** (Fabric and Forge), with all the armor, weapons, shields, set bonuses and advancements from 1.3.0 on 1.21.1.

### Fixes
- **Fabric:** the Crucible Hornshield and Erdtree Greatshield now lose durability when blocking and are disabled by axes, like the vanilla shield. Forge already did this.

### Differences from 1.21.1
- Radahn's Gravity Crash uses the explosion sound, since the mace sounds don't exist in 1.20.1.
- The shields are tagged `c:shields` and `forge:tools/shields` instead of `c:tools/shield`. There is no `c:tools/melee_weapon` tag; the weapons are in `minecraft:swords`.

## 1.3.0

Includes everything since 1.2.3.

### New
- **Blood Loss:** the Nagakiba now builds up Blood Loss on every hit. The 4th hit within 5 seconds bursts for 12% of the target's max health (3 to 30 damage), ignoring armor.
- **New full-set bonuses:**
  - **Night's Cavalry:** +20% movement speed, plus Night Vision at night.
  - **Blaidd:** +3 attack damage.
  - **Maliketh:** +6 attack damage.
  - **Ronin:** blocking an attack with a shield grants Strength for 4 seconds.
  - **Radahn:** Gravity Crash. Landing from a fall of 4+ blocks sends out a shockwave that damages and launches nearby enemies.
- **Shield traits:**
  - **Crucible Hornshield:** blocking a melee attack throws the attacker back.
  - **Erdtree Greatshield:** blocking grants brief Absorption.
- **Advancements:** a new Tarnished Legacy tab with 7 advancements, including two challenges.
- **Death messages** for Blood Loss, Gravity Crash and the Greatsword of Radahn's pillars of light.
- **Better Combat:** the Royal Greatsword and Maliketh's Black Blade now have attack animations. All four heavy swords use two-handed claymore moves.
- Added the `c:shields` and `forge:tools/shields` tags, so other mods recognise the shields.

### Changes
- Speed and attack set bonuses are now attribute modifiers instead of potion effects. Milk no longer removes them, and they don't clash with potions.
- **Tree Sentinel:** the set's Absorption now renews every 10 seconds instead of every second.
- **Armor durability** now scales by slot like vanilla armor. Chestplates last longer and helmets less.
- **Greatsword of Radahn:** the cooldown after an abandoned combo now shows on the item.
- Gravity Crash and the Greatsword of Radahn's light no longer break armor stands. Blood Loss bursts don't knock the target back.
- New mod icon.

### Fixes
- **Crucible Greatsword:** "Primordial Force" pulled enemies towards you instead of knocking them away.
- **Greatsword of Radahn:**
  - The skill could stay on cooldown for a very long time after switching single-player worlds.
  - The pillars of light could get stuck if you dropped the sword mid-combo.
  - The skill no longer hits your own pets.
  - Fast combos dealt far less damage than slow ones.
- **Capes:**
  - In multiplayer, every Tree Sentinel cape moved in sync.
  - Capes moved faster at higher frame rates.
- **Crucible Tree armor** textures could fail to load in some modpacks.
- **Crucible Axe and Crucible Tree armor:** with mods that cache armor rendering, the two sets could show each other's textures.
- **Crucible Axe armor:** the model had a generic name that could clash with other mods' models.
- Set bonuses now turn off reliably when armor is removed, dropped or broken.
- **NeoForge:** the mod no longer tries to load on Minecraft versions other than 1.21.1.
