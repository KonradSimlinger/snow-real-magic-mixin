# Snow Real Magic Mixins

Small Fabric mod for Minecraft 26.4 that makes Snow! Real Magic! snow melt faster while the sun is up.

Server side only. Tested with SnowRealMagic 26.4.2.

## What it does

- Applies in daylight, in clear weather, under open sky.
- Night, snowfall and snow build-up are unchanged.
- The last snow layer still stays.
- Biomes warm enough for rain also melt through `WorldTickHandler.doMelt`, which this mod doesn't speed up.

## Configuration

Set the melting speed in `config/snow-real-magic-mixins.properties`:

```properties
daytimeMeltMultiplier=2.0
```

## Building

```sh
./gradlew build
```

The jar is saved as `build/libs/snow-real-magic-mixins-<version>.jar`.

## How it works

`snownee.snow.Hooks` creates a static method which provides logic if snow should melt for a given chance in certain settings.
It also provides a method that executes this setup with a predefined `0.125` float chance which is in no config file.

This static method is then used in package `snownee.snow.mixin` in `SnowLayerBlockMixin` which is a mixin for the vanilla
`SnowLayerBlock` and changes its `randomTick()` function to the one from `Hooks.java`.

`HooksMixin` changes the hardcoded `0.125` chance in `snownee.snow.Hooks.randomTick`.

`HooksMixin` -> `snownee.snow.Hooks` -> `SnowLayerBlockMixin` -> `SnowLayerBlock`

## Troubleshooting

**The server stops at startup with a mixin error:** a Snow! Real Magic! update probably changed the code this mod hooks
into. Remove this jar or update the mixin.
