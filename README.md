# vanillaplusminecraftsilvan
MC Fabric 26.4.1 Mod i use on my Server with my Friend. Vanilla Plus Enhancements.

Needs Fabric Loader 0.20.1+ and Fabric API, on the server **and** on every client. Works with both renderers, OpenGL and Vulkan.

## Dancing

- Press **B** for the dance menu. Pick a dance and who dances: only you, only your pets, or everybody.
- Or type `/dance <name>`, `/dance <name> me|pets|everyone`, `/dance stop`.
- Every tamed animal within 16 blocks joins in, cats and dogs included. Four-legged animals stand up on their hind legs.
- Moving, jumping, sneaking or getting hurt ends the dance. Griddy, Moonwalk, Running Man, Shuffle and Zombie Shuffle work while walking.
- Every second each pet has a 1% chance to start dancing by itself, so about once every 100 seconds.

33 dances: Griddy, Floss, Citrus Shuffle, Loser Kick, Classic Groove, Robot, Fresh Swing, Hype Hop, Pony Ride, Air Guitar, Break Spin, Disco Point, Moonwalk, Macarena, Chicken Dance, Cossack Kick, Sprinkler, The Worm, Running Man, Shuffle, Bunny Hips, Zombie Shuffle, Can-Can, Dab, 67, Sigma, Mewing, Aura Farm, Jackpot, Ballerina, Paw Pop, Butt Wiggle, Zoomies.

Each one has its own 8-bit tune with a "singing" chip voice. The tunes only share the mood of the famous songs, the melodies are new.
Can-Can (Offenbach, 1858) and Cossack Kick (Russian folk song) use the real themes, and Ballerina starts with the Sugar Plum Fairy (Tchaikovsky, 1892). Those are in the public domain.
To use your own music, make a resource pack with `assets/silvanplus/sounds/dance/<name>.ogg` (mono).

## Taming

**Sneak + right click** with the favorite treat. Sneak + right click with an empty hand shows what a mob likes.
Everything can be tamed except the Ender Dragon, the Wither, villagers and wandering traders.

- Pets have 50% more health (wolves, cats, horses and so on too), follow you, never hurt you, never despawn and do not burn in the sun.
- Sneak + right click with an empty hand: stay / follow. With a treat: heal.
- Fighters attack whatever attacks you or whatever you attack.

| Mob | Treats | Chance | Abilities |
| --- | --- | --- | --- |
| Wolf | as in vanilla | - | Guard: attacks whatever you fight or whatever attacks you; Scary: skeletons run away |
| Cat | as in vanilla | - | Scary: creepers and phantoms run away |
| Parrot | as in vanilla | - | Lookout: nearby monsters glow |
| Horse | as in vanilla | - | Swift: you run faster |
| Donkey | as in vanilla | - | Hard worker: you mine faster |
| Mule | as in vanilla | - | Hard worker: you mine faster |
| Llama | as in vanilla | - | Spits at enemies; Scary: wolves run away |
| Trader Llama | as in vanilla | - | Spits at enemies; Scary: wolves run away |
| Nautilus | as in vanilla | - | Gills: you can breathe underwater |
| Zombie Nautilus | as in vanilla | - | Gills: you can breathe underwater |
| Cow | Wheat | 33% | Fresh milk: removes bad effects from you |
| Mooshroom | Wheat, Red Mushroom | 33% | Fresh milk: removes bad effects from you; Gifts: finds mushrooms |
| Pig | Carrot, Potato, Beetroot | 33% | Gifts: digs up food |
| Sheep | Wheat | 33% | Gifts: drops extra wool; Cozy: you take less damage |
| Chicken | Wheat Seeds, Melon Seeds, Pumpkin Seeds, Beetroot Seeds | 33% | Gifts: extra eggs and feathers; Light as a feather: you fall slowly |
| Rabbit | Carrot, Dandelion | 33% | Springy: you jump higher |
| Goat | Wheat | 33% | Guard: attacks whatever you fight or whatever attacks you; Ram: knocks enemies away |
| Bee | Dandelion, Poppy, Cornflower, Sunflower | 33% | Nurse: heals you when you are badly hurt; Gifts: honeycomb |
| Sniffer | Torchflower Seeds | 33% | Gifts: digs up ancient seeds |
| Ocelot | Cod, Salmon | 33% | Scary: creepers and phantoms run away; Guard: attacks whatever you fight or whatever attacks you |
| Fox | Sweet Berries, Glow Berries | 33% | Guard: attacks whatever you fight or whatever attacks you; Fetch: brings you items (sneak to pause) |
| Polar Bear | Salmon, Cod | 33% | Guard: attacks whatever you fight or whatever attacks you; Scary: undead monsters run away |
| Panda | Bamboo | 33% | Guard: attacks whatever you fight or whatever attacks you; Cozy: you take less damage |
| Camel | Cactus | 33% | Scary: spiders run away; Swift: you run faster |
| Camel Husk | Rabbit Foot, Rotten Flesh | 33% | Swift: you run faster |
| Armadillo | Spider Eye | 33% | Scary: spiders run away; Shell: you take less damage |
| Turtle | Seagrass | 33% | Shell: you take less damage |
| Frog | Slime Ball | 33% | Springy: you jump higher; Scary: slimes run away |
| Tadpole | Slime Ball | 33% | Gills: you can breathe underwater |
| Bat | Melon Slice, Apple, Glow Berries | 33% | Night eyes: you see in the dark; Echolocation: monsters glow, even behind walls |
| Allay | Amethyst Shard, Cookie | 33% | Fetch: brings you items (sneak to pause); Nurse: heals you when you are badly hurt |
| Happy Ghast | Snowball | 33% | Light as a feather: you fall slowly |
| Strider | Warped Fungus | 33% | Fireproof: fire and lava do not hurt you |
| Skeleton Horse | Bone Meal, Golden Carrot | 33% | Swift: you run faster |
| Zombie Horse | Rotten Flesh, Red Mushroom | 33% | Swift: you run faster |
| Dolphin | Cod, Salmon | 33% | Guard: attacks whatever you fight or whatever attacks you; Swim buddy: you swim much faster |
| Axolotl | Tropical Fish Bucket, Tropical Fish | 33% | Guard: attacks whatever you fight or whatever attacks you; Nurse: heals you when you are badly hurt; Scary: drowned run away |
| Squid | Cod, Kelp | 33% | Gills: you can breathe underwater |
| Glow Squid | Cod, Glow Berries | 33% | Night eyes: you see in the dark |
| Cod | Kelp, Seagrass | 33% | Gills: you can breathe underwater |
| Salmon | Kelp, Seagrass | 33% | Gills: you can breathe underwater |
| Tropical Fish | Kelp, Seagrass | 33% | Lucky: you have more luck |
| Pufferfish | Kelp, Seagrass | 33% | Scary: drowned run away |
| Iron Golem | Iron Ingot | 33% | Guard: attacks whatever you fight or whatever attacks you; Scary: undead monsters run away |
| Snow Golem | Snowball, Carrot | 33% | Throws snowballs at enemies |
| Copper Golem | Copper Ingot | 33% | Fetch: brings you items (sneak to pause) |
| Zombie | Rotten Flesh | 25% | Guard: attacks whatever you fight or whatever attacks you |
| Zombie Villager | Rotten Flesh | 25% | Guard: attacks whatever you fight or whatever attacks you |
| Husk | Rotten Flesh | 25% | Guard: attacks whatever you fight or whatever attacks you; Bites make enemies hungry |
| Drowned | Rotten Flesh, Cod | 25% | Guard: attacks whatever you fight or whatever attacks you; Gills: you can breathe underwater |
| Frostbite | Rotten Flesh, Snowball | 25% | Guard: attacks whatever you fight or whatever attacks you; Hits slow enemies down |
| Zombified Piglin | Gold Nugget, Rotten Flesh | 25% | Guard: attacks whatever you fight or whatever attacks you |
| Skeleton | Bone | 25% | Archer: shoots at your enemies |
| Stray | Bone | 25% | Archer: shoots at your enemies; Hits slow enemies down |
| Bogged | Bone, Red Mushroom | 25% | Archer: shoots at your enemies; Hits poison enemies |
| Parched | Bone | 25% | Archer: shoots at your enemies; Hits weaken enemies |
| Wither Skeleton | Bone, Coal | 20% | Guard: attacks whatever you fight or whatever attacks you; Hits wither enemies |
| Phantom | Phantom Membrane, Rabbit | 25% | Guard: attacks whatever you fight or whatever attacks you; Light as a feather: you fall slowly |
| Creeper | Gunpowder | 25% | Mini blast: explodes without dying or breaking blocks |
| Spider | Spider Eye, Beef | 25% | Guard: attacks whatever you fight or whatever attacks you; Sticky webs slow enemies down |
| Cave Spider | Spider Eye, Fermented Spider Eye | 25% | Guard: attacks whatever you fight or whatever attacks you; Hits poison enemies |
| Enderman | Chorus Fruit, Ender Pearl | 20% | Guard: attacks whatever you fight or whatever attacks you; Gifts: ender pearls |
| Endermite | Ender Pearl | 33% | Guard: attacks whatever you fight or whatever attacks you |
| Silverfish | Cobblestone, Stone | 33% | Guard: attacks whatever you fight or whatever attacks you; Miner: you mine much faster |
| Slime | Slime Ball | 33% | Guard: attacks whatever you fight or whatever attacks you; Springy: you jump higher |
| Sulfur Cube | Slime Ball | 33% | Springy: you jump higher |
| Witch | Glass Bottle, Redstone, Glowstone Dust | 20% | Nurse: heals you when you are badly hurt; Fresh milk: removes bad effects from you |
| Guardian | Prismarine Shard, Cod | 25% | Laser beam; Gills: you can breathe underwater |
| Elder Guardian | Prismarine Crystals, Wet Sponge | 10% | Laser beam; Sea power: breathe, see and mine underwater |
| Creaking | Resin Clump | 20% | Guard: attacks whatever you fight or whatever attacks you; Night eyes: you see in the dark |
| Breeze | Wind Charge, Breeze Rod | 20% | Gust: blows enemies away; Springy: you jump higher |
| Shulker | Chorus Fruit | 20% | Shoots homing bullets; Shell: you take less damage |
| Warden | Echo Shard | 10% | Guard: attacks whatever you fight or whatever attacks you; Sonic boom: shoots through walls; Terror: almost every monster flees; Echolocation: monsters glow, even behind walls |
| Pillager | Emerald | 20% | Archer: shoots at your enemies |
| Vindicator | Emerald | 20% | Guard: attacks whatever you fight or whatever attacks you |
| Evoker | Emerald Block | 10% | Summons fangs and vexes |
| Illusioner | Emerald | 20% | Archer: shoots at your enemies |
| Vex | Emerald, Iron Nugget | 25% | Guard: attacks whatever you fight or whatever attacks you |
| Ravager | Beef, Hay Block | 10% | Guard: attacks whatever you fight or whatever attacks you; Roar: hurts and throws back all enemies around |
| Blaze | Blaze Powder | 20% | Shoots fireballs; Fireproof: fire and lava do not hurt you |
| Ghast | Ghast Tear, Snowball | 20% | Shoots fireballs |
| Magma Cube | Magma Cream | 25% | Guard: attacks whatever you fight or whatever attacks you; Sets enemies on fire; Fireproof: fire and lava do not hurt you |
| Piglin | Gold Ingot | 25% | Guard: attacks whatever you fight or whatever attacks you; Gifts: trades for useful things |
| Piglin Brute | Gold Block | 10% | Guard: attacks whatever you fight or whatever attacks you |
| Hoglin | Crimson Fungus | 20% | Guard: attacks whatever you fight or whatever attacks you; Ram: knocks enemies away |
| Zoglin | Crimson Fungus, Rotten Flesh | 20% | Guard: attacks whatever you fight or whatever attacks you; Scary: piglins and hoglins run away |

## Building

`./gradlew build` (Java 25) puts the mod into `build/libs/`.

- `./gradlew runClientGameTest` plays through all features in a real client. Add `-Pbackend=opengl` or `-Pbackend=vulkan` to pick the renderer.
- `./gradlew runClientGameTest -Pshots=dances` films the dances, `python3 tools/contact_sheet.py build/run/clientGameTest/screenshots out` makes picture sheets and GIFs.
- `python3 tools/make_music.py` renders the music again.
