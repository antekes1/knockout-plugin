# Knockout — Minecraft Paper Plugin (1.18.2)

A lightweight and fun **Knockout plugin** for Minecraft Paper servers (1.18.2) that adds a combat-oriented knockout system — perfect for PvP arenas, minigames, or survival duels!

---

## Introduction

**Knockout** introduces a dynamic system where players can be *knocked out* instead of dying instantly. When a player is knocked out, they enter a temporary state that can be customized — add mechanics like cooldowns, penalties, respawn delays, or revive items!

This plugin is designed specifically for **Minecraft Paper 1.18.2** and focuses on performance, compatibility, and simplicity.


## Features

* 🛡 Custom **knockout state** instead of regular death
* ⏱ Knockout duration timer
* 🔄 Optional **respawn delay**
* 📜 Configurable actions on knockout (messages, health, effects)
* 🎛 Easy configuration via `config.yml`
* 📌 Works smoothly with Paper 1.18.2

---

## Installation

1. Download the latest `Knockout.jar`
2. Place it into your server’s `/plugins` folder
3. Start or restart your **Paper 1.18.2** server
4. A default `Knockout` folder with config will generate
5. Edit config as needed, then reload/restart

---

## Configuration

After first run, open:

```
plugins/Knockout/config.yml
```

Customize:

| Setting              | Description                          |
| -------------------- | ------------------------------------ |
| `duration`           | How long a player remains knocked out |
| `health-on-knockout` | Health value on revive               |
| `message.knockout`   | Message shown when knocked out       |
| `message.revive`     | Message shown when revived           |


## Usage

Players will automatically be knocked out on fatal damage instead of dying.
Shift and right click to start reviving

## Commands

| Command                    | Description                     |
| -------------------------- | ------------------------------- |
| `/knockout reload`         | Reloads plugin config           |


## Permissions

| Permission        | Description                |
| ----------------- | -------------------------- |
| `knockout.reload` | Reload config              |


### Survival Knockout

Instead of dying, players are downed and must reach a checkpoint to revive.

## Troubleshooting

**Plugin doesn’t load**

* Ensure server is **Paper 1.18.2**
* Check server logs for errors

**Config errors**

* Validate YAML formatting
* Use default config as a reference

**Knockout not triggering**

* Confirm no other plugins override death events
* Check config values

## Contributing

Contributions, issues, and feature requests are welcome!
Feel free to open an issue or submit a PR on the repo.

## License

Distributed under the **GPL-3.0 License** — see `LICENSE` for more information.