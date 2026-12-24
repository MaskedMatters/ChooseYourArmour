# Choose Your Armour

Choose Your Armour is a Fabric mod for Minecraft that lets you hide individual armour pieces so you can show off your skin without giving up protection.

## How it works

Open your inventory and click the small eye button on the corner of any armour slot (helmet, chestplate, leggings, or boots) to toggle whether that piece is shown or hidden. The same toggles are available on the survival tab in Creative mode.

- Changes apply to both yourself (third-person view and the inventory preview) and other players around you.
- Hiding armour is purely visual. Your armour points, enchantments, durability, elytra gliding, and everything else still work as normal.
- Choices are saved per player on the server and carry over across relogs, deaths, and dimension changes.

## Client & server setup

- **Server:** Required. The server strips hidden armour out of outgoing equipment packets, so other players genuinely never receive the hidden pieces.
- **Client:** Needed if you want the inventory buttons to toggle your own armour and hide it on your own screen.
- **Vanilla clients:** Players without the mod can still join a server running Choose Your Armour and will still see other players' hidden armour as hidden.
- **Vanilla servers:** If you have the mod installed and join a server that doesn't, the inventory buttons won't show up.

## Requirements

- Minecraft `26.3`
- Fabric Loader `0.19.5` or newer
- Fabric API
- Java 25

## Building from source

```bash
./gradlew build
```

The built jar will be placed in `build/libs/`.

## License

This project is licensed under [CC BY-NC 4.0](LICENSE).
