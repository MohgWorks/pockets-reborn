# Pockets Reborn (26.4 port)

Leather leggings get pockets: they hold items like a bundle. For Minecraft 26.4 on **Fabric** and **NeoForge**.

This is a port by **MohgWorks** of apace100's [Pockets](https://modrinth.com/mod/pockets), which stopped updating at 1.20. The idea and original code are apace100's, released under MIT (see `LICENSE`). This port is not affiliated with or endorsed by apace100.

## How it works

- Right-click an item onto leggings in your inventory to put it in a pocket. Right-click the leggings with an empty cursor to take the last item out.
- Pockets hold one bundle's worth of items. The tooltip shows what's inside and a blue bar shows how full they are.
- If the leggings break, everything in the pockets drops on the ground.
- Which armor has pockets is a data tag: `pockets:has_pockets` (leather leggings by default). Items in `pockets:pocket_blacklist`, and anything a bundle can't hold, won't go in.

It uses the vanilla bundle contents, so pocket items survive if you remove the mod (as bundle data on the leggings).

## Requirements

- Minecraft 26.4 or 26.4.1, Java 25
- Fabric Loader 0.20.1+, or NeoForge 26.4.1.0-beta+
- Install on both the server and the client.

## Building

```
./gradlew build
```

## License

MIT, the same as the original mod.
