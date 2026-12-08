# TimberDrop

A tree felling plugin for Paper 1.21+ servers. Breaking a natural log with an axe fells the connected tree while checking for natural leaves to avoid breaking wooden structures.

## Features

- Detects real trees by requiring a configurable minimum number of natural (non-persistent) leaf blocks adjacent to upper logs.
- Uses breadth-first search (BFS) with a configurable `max-logs` limit to fell connected logs of the same wood type.
- Applies axe durability damage per broken log, respecting the Unbreaking enchantment probability `1 / (level + 1)`.
- Optionally prevents the axe from breaking (`allow-tool-break: false`) and ignores Creative mode players by default.
- Supports per-player toggling and configurable sneak behavior.

## Commands & Permissions

| Command | Description | Permission | Default |
| --- | --- | --- | --- |
| `/timber toggle` | Toggle TimberDrop on or off for yourself | `timberdrop.use` | `true` |
| `/timber reload` | Reload `config.yml` | `timberdrop.admin` | `op` |

## Default Configuration

```yaml
require-axe: true
require-sneak: false
disable-while-sneaking: true
ignore-creative: true
max-logs: 128
min-leaves: 3
allow-tool-break: false

messages:
  enabled: "&aTimberDrop enabled."
  disabled: "&eTimberDrop disabled."
  reloaded: "&aTimberDrop configuration reloaded."
  no-permission: "&cYou do not have permission to use this command."
  player-only: "&cOnly players can toggle TimberDrop."
  usage: "&eUsage: /timber <toggle|reload>"
```

## Requirements

- Paper / Purpur 1.21+
- Java 21+

## Support

If this plugin is useful to your server, you can donate via Bitcoin:
`bc1qs80pt6h38dfefuq058tmclzxmm9fmlzqqzmyqy`
