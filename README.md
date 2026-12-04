# Create Fly Jetpack (Unofficial Port)

A **Minecraft 26.2 (Fabric)** port and overhaul of **Create Jetpack**, updated to run on **[Create Fly](https://modrinth.com/mod/create-fly)**.

> This project is based on the previous work of **[PssbleTrngle](https://github.com/PssbleTrngle)** on the **[CreateJetpack](https://github.com/PssbleTrngle/CreateJetpack)** repository. The original repository was cloned, its original multi-loader/Kotlin build setup and copyrighted assets were gutted, and the codebase was rewritten in Java and updated to work with **Create Fly** on **Minecraft 26.2**.

---

## Requirements

- **Minecraft:** `26.2`
- **Mod Loader:** Fabric Loader (`>= 0.20.1`)
- **Java:** `25`
- **Dependencies:**
  - [Fabric API](https://modrinth.com/mod/fabric-api) (`0.161.0+26.2`)
  - [Create Fly](https://modrinth.com/mod/create-fly) (`>= 6.0.9-`)

---

## Features

Using brass, you can upgrade your copper backtank to a **Jetpack** (or upgrade to a **Netherite Jetpack**), using the pressurized air inside to propel yourself through the air.

- **Hover Mode:** Inspired by [Simply Jetpacks](https://www.curseforge.com/minecraft/mc-mods/simply-jetpacks-2), the jetpack includes a toggleable hover mode.
- **Backtank Compatibility:** Equips in the chest slot, feeds pressurized air to items such as the Extendo Grip, and can be enchanted with *Capacity*. Just like the backtank, it is charged by placing it down and supplying rotational force.
- **Controls** *(configurable in Key Binds)*:
  - `JUMP` — Fly upwards
  - `SHIFT` — Fly downwards
  - `G` — Toggle jetpack engine on/off
  - `H` — Toggle hover mode on/off

### Underwater Movement

When underwater while sprint-swimming, the jetpack boosts your swimming speed. Additionally, hover mode prevents you from sinking downwards.

### Elytra Support

If a mod that allows equipping an elytra alongside a chestplate (such as [Elytra Slot](https://github.com/illusivesoulworks/elytraslot)) is installed, the jetpack provides a firework-like boost while pressing the `JUMP` key.

### Curios / Back Slot Datapack Support

Support for back-slot mods can be added via a datapack by saving the following to `data/curios/tags/items/back.json`:

```json
{
  "replace": false,
  "values": [
    "create_jetpack:jetpack"
  ]
}
```

An example datapack enabling this support is included in [curios_support_datapack.zip](curios_support_datapack.zip).

---

## Building

```bash
./gradlew build
```

---

## Credits & License

- **Original Author:** [PssbleTrngle](https://github.com/PssbleTrngle) — [CreateJetpack](https://github.com/PssbleTrngle/CreateJetpack)
- **License:** Everything in this repository is licensed under the **MIT License**. See [LICENSE.md](LICENSE.md) for details.
