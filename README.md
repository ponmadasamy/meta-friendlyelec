# meta-friendlyelec

Yocto/OpenEmbedded BSP layer for FriendlyElec (FriendlyARM) boards.

This layer provides common board support shared across FriendlyElec platforms:
machine configurations, vendor kernel and U-Boot recipes, boot layouts, and
board runtime utilities. It is independent of any product or application layer.

Current bring-up target is NanoPC-T6 (RK3588). The layer is structured so
additional FriendlyElec boards, including Core modules, can be added later.

## Versioning

Current layer version: see [`VERSION`](VERSION).

Bump the version in the same commit as the change. Do not create a git tag
unless a release is requested.

```bash
bash bump-version.sh           # show
bash bump-version.sh patch     # fixes
bash bump-version.sh minor     # new board or feature
bash bump-version.sh major     # breaking machine/recipe change
```

`LAYERSERIES_COMPAT_friendlyelec` stays `scarthgap`. `LAYERVERSION_friendlyelec`
is the Yocto layer revision and is independent of `VERSION`.

## Supported Yocto release

- scarthgap

## Current machines

| Machine | Board | Boot medium | Device tree |
|---------|-------|-------------|-------------|
| `nanopc-t6` | NanoPC-T6 (original) | eMMC | `rk3588-nanopi6-rev01.dtb` |
| `nanopc-t6-sd` | NanoPC-T6 (original) | SD card | `rk3588-nanopi6-rev01.dtb` |
| `nanopc-t6-nvme` | NanoPC-T6 (original) | eMMC bootloader, NVMe rootfs | `rk3588-nanopi6-rev01.dtb` |

NanoPC-T6 LTS (`rk3588-nanopi6-rev07.dtb`) is the next board planned.

RAM size (4/8/16 GB) and eMMC capacity do not need separate machines.

## Dependencies

| Layer | Role |
|-------|------|
| `poky` / OE-Core | Base Yocto |
| `meta-openembedded` (`meta-oe`) | Extra OE recipes |
| `meta-rockchip` (JeffyCN, scarthgap) | RK3588 SoC stack: Mali, MPP, RGA, GStreamer |

FriendlyElec vendor sources used by the current RK3588 machines:

- Kernel: https://github.com/friendlyarm/kernel-rockchip (`nanopi6-v6.1.y`)
- U-Boot: https://github.com/friendlyarm/uboot-rockchip (`nanopi6-v2017.09`)

Rockchip EVB machines from `meta-rockchip` are SoC reference boards and are not
FriendlyElec targets.

## Layer layout

```
meta-friendlyelec/
├── conf/
│   ├── layer.conf
│   └── machine/
│       ├── nanopc-t6.conf
│       ├── nanopc-t6-sd.conf
│       ├── nanopc-t6-nvme.conf
│       └── include/friendlyelec-rk3588*.inc
├── recipes-bsp/
│   ├── u-boot/u-boot-friendlyarm_2017.09.bb
│   ├── fancontrol/friendlyelec-fancontrol_1.0.bb
│   └── boardinfo/friendlyelec-boardinfo_1.0.bb
├── recipes-kernel/linux/linux-friendlyarm_6.1.bb
├── recipes-devtools/brcm-tools/brcm-tools.bbappend
├── recipes-images/nanopc-t6-sbc-image.bb
├── wic/friendlyelec-rk3588-{emmc,sd,nvme}.wks
├── COPYING.MIT
├── VERSION
├── bump-version.sh
└── README.md
```

## Quick start

Add this layer to `bblayers.conf` after `meta-rockchip`, then:

```bash
MACHINE=nanopc-t6 bitbake nanopc-t6-sbc-image
```

`nanopc-t6-sbc-image` is a hardware-validation image: SSH, GPU/VPU, cameras,
HDMI-IN, dual 2.5GbE, WiFi/BT, audio, USB, and PWM fan. It uses DHCP on both
Ethernet ports.

## Board utilities

- `friendlyelec-fancontrol` — PWM fan daemon for NanoPC-T6
- `friendlyelec-boardinfo` — board model, serial, MAC, CPU, and RAM summary

## License

MIT. See [COPYING.MIT](COPYING.MIT).
