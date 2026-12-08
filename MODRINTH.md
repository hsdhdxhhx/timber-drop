# TimberDrop

TimberDrop is a tree felling plugin for Paper 1.21+ servers. When a player breaks a natural log block with an axe, connected logs of the same wood type are felled and dropped naturally.

## Features

- Verifies that connected logs belong to a tree by checking for natural (non-persistent) leaves adjacent to upper logs, protecting wooden buildings.
- Collects connected logs of the same type with BFS up to a configurable `max-logs` cap.
- Applies accurate axe durability damage per felled log, respecting Unbreaking (`1 / (level + 1)`).
- Configurable axe requirement, sneak behavior, Creative mode handling, and tool-break protection.
- Per-player `/timber toggle` command and `/timber reload` for administrators.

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
