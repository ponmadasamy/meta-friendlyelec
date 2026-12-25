# =============================================================================
# friendlyelec-rk3588.inc
# FriendlyElec RK3588 SoC family base include
# =============================================================================
# Derives from meta-rockchip's rk3588.inc which provides:
#   - tune-cortexa76-cortexa55.inc
#   - rockchip-common.inc
#   - mali.inc
#   - RK_SOC_FAMILY = "rk3588"
#   - MALI_GPU = "valhall-g610"
#   - SERIAL_CONSOLES = "1500000;ttyFIQ0"
# Kernel/U-Boot providers from meta-rockchip are overridden below with the
# FriendlyElec vendor forks used by NanoPC-T6.
# =============================================================================

require conf/machine/include/rk3588.inc

MACHINEOVERRIDES =. "friendlyelec-rk3588:"

# =============================================================================
# Kernel -- FriendlyElec fork, branch nanopi6-v6.1.y
# =============================================================================
PREFERRED_PROVIDER_virtual/kernel = "linux-friendlyarm"
PREFERRED_VERSION_linux-friendlyarm = "6.1%"
KBUILD_DEFCONFIG = "nanopi6_linux_defconfig"

# =============================================================================
# U-Boot -- FriendlyElec fork, branch nanopi6-v2017.09
# Boot chain: idblock.img -> uboot.img (trust packed by make.sh)
# =============================================================================
PREFERRED_PROVIDER_virtual/bootloader = "u-boot-friendlyarm"
UBOOT_MACHINE = "nanopi6_defconfig"

# =============================================================================
# Serial console
# NanoPC-T6 debug UART: UART2 -> ttyFIQ0 at 1500000 baud
# =============================================================================
SERIAL_CONSOLES = "1500000;ttyFIQ0"

# =============================================================================
# Network -- dual RTL8125BG 2.5GbE
# r8125 replaces r8169 (r8169 blacklisted).
# =============================================================================
MACHINE_FEATURES:append = " ethernet"
KERNEL_MODULE_AUTOLOAD:append = " r8125"
KERNEL_MODULE_BLACKLIST:append = " r8169"

# =============================================================================
# Storage
# eMMC:  mmcblk2 -- boot + rootfs (primary)
# SD:    mmcblk1 -- development/recovery
# NVMe:  nvme0n1 -- optional rootfs only (RK3588 cannot boot from NVMe)
# =============================================================================
MACHINE_FEATURES:append = " emmc"

# =============================================================================
# Display / camera / NPU / VPU / USB / WiFi / audio / fan
# =============================================================================
MACHINE_FEATURES:append = " hdmirx alsa"
MACHINE_FEATURES:append = " camera"
RK_ISP_VERSION = "3.0"
MACHINE_FEATURES:append = " npu"
MACHINE_FEATURES:append = " vpu"
MACHINE_FEATURES:append = " usbhost usbgadget"
MACHINE_FEATURES:append = " bluetooth wifi"
RK_WIFIBT_RRECOMMENDS ?= "     rkwifibt-firmware-ap6398s-wifi     rkwifibt-firmware-ap6398s-bt     brcm-tools "
MACHINE_EXTRA_RRECOMMENDS:append = " alsa-utils alsa-plugins rockchip-alsa-config"
MACHINE_FEATURES:append = " fancontrol"

# =============================================================================
# WKS partition layout (overridden by -sd and -nvme variants)
# =============================================================================
WKS_FILE ?= "friendlyelec-rk3588-emmc.wks"
WKS_FILE_DEPENDS = "u-boot-friendlyarm"
IMAGE_FSTYPES ?= "ext4 wic wic.bz2"
