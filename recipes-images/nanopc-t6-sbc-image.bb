# =============================================================================
# nanopc-t6-sbc-image.bb
# =============================================================================
# NanoPC-T6 SBC hardware-validation image.
# Covers all on-board peripherals:
#   GPU (Mali-G610 EGLFS/DRM), VPU (MPP), NPU (RKNN2),
#   Dual MIPI-CSI cameras, HDMI-IN, Dual 2.5GbE, WiFi/BT,
#   Audio (ES8388 + HDMI), USB, eMMC/SD/NVMe, PWM fan.
#
# This image is for board bring-up only. It uses DHCP on both Ethernet ports
# and does not apply product-specific network topology or branding.
#
# Build:
#   MACHINE=nanopc-t6 bitbake nanopc-t6-sbc-image
# =============================================================================

inherit core-image
inherit image-buildinfo

IMAGE_BASENAME = "nanopc-t6-sbc-image"
SUMMARY        = "NanoPC-T6 SBC hardware validation image"
DESCRIPTION    = "Full hardware test image for NanoPC-T6 (RK3588). \
Includes all SBC peripheral support: GPU, VPU, NPU, cameras, HDMI-IN, \
dual 2.5GbE, WiFi/BT, audio, USB."
LICENSE        = "MIT"

# =============================================================================
# Core OS — boot + SSH
# =============================================================================
IMAGE_INSTALL = " \
    packagegroup-base \
    packagegroup-core-boot \
    packagegroup-core-full-cmdline \
    packagegroup-core-ssh-openssh \
"

IMAGE_INSTALL:append = " \
    systemd \
    bash \
    coreutils \
    util-linux \
    procps \
    e2fsprogs \
    e2fsprogs-resize2fs \
    rsync \
    tar \
    gzip \
    gawk \
    tzdata \
    less \
    file \
"

# =============================================================================
# Debugging and development tools
# =============================================================================
IMAGE_INSTALL:append = " \
    strace \
    lsof \
    pciutils \
    usbutils \
    i2c-tools \
    evtest \
    devmem2 \
    ethtool \
    iproute2 \
    iputils \
    net-tools \
    curl \
    wget \
"

# =============================================================================
# Rockchip SoC / BSP
# =============================================================================
IMAGE_INSTALL:append = " \
    rockchip-mpp \
    rockchip-mpp-demos \
    libdrm \
    libdrm-tests \
    friendlyelec-boardinfo \
    friendlyelec-fancontrol \
"
# Phase 0: vendor-storage recipe not ported yet (SN/MAC from eMMC OTP).
# r8125: CONFIG_R8125=m in nanopc-t6-networking.cfg — module package
# comes from linux-friendlyarm once the kernel builds; autoload via machine.inc.

# =============================================================================
# GPU — Mali-G610 MP4 (rockchip-libmali RPROVIDES libegl/libgles*)
# =============================================================================
IMAGE_INSTALL:append = " \
    rockchip-libmali \
    kmscube \
    glmark2 \
"

# =============================================================================
# VPU — Rockchip MPP + GStreamer
# =============================================================================
IMAGE_INSTALL:append = " \
    gstreamer1.0 \
    gstreamer1.0-plugins-base \
    gstreamer1.0-plugins-good \
    gstreamer1.0-plugins-bad \
    gstreamer1.0-plugins-ugly \
    gstreamer1.0-libav \
    gstreamer1.0-rockchip \
"

# =============================================================================
# NPU — RKNN2 6TOPs (Phase 0: recipes not ported yet; use rockchip-npu later)
# =============================================================================
IMAGE_INSTALL:append = " \
    python3 \
    python3-numpy \
"

# =============================================================================
# Camera — V4L2 / MIPI-CSI / HDMI-IN
# =============================================================================
IMAGE_INSTALL:append = " \
    v4l-utils \
    media-ctl \
    yavta \
"

# modetest ships in libdrm-tests (already listed above)

# =============================================================================
# Audio — ES8388 codec + HDMI audio
# =============================================================================
IMAGE_INSTALL:append = " \
    alsa-utils \
    alsa-plugins \
    alsa-tools \
    alsa-ucm-conf \
    rockchip-alsa-config \
    alsa-utils-speakertest \
"

# =============================================================================
# Networking — standard DHCP on both ports
# r8125 loaded at boot; both eth0/eth1 get DHCP via NetworkManager
# =============================================================================
IMAGE_INSTALL:append = " \
    networkmanager \
    ca-certificates \
    openssl \
"

# =============================================================================
# WiFi / Bluetooth
# =============================================================================
IMAGE_INSTALL:append = " \
    wpa-supplicant \
    rfkill \
    bluez5 \
"

# =============================================================================
# USB utilities
# =============================================================================
IMAGE_INSTALL:append = " \
    usbutils \
    usb-modeswitch \
    usb-modeswitch-data \
"

# =============================================================================
# Storage diagnostics
# =============================================================================
IMAGE_INSTALL:append = " \
    nvme-cli \
    hdparm \
    mmc-utils \
"

# =============================================================================
# Python test tooling (for RKNN scripts, v4l2 capture scripts, etc.)
# =============================================================================
IMAGE_INSTALL:append = " \
    python3-pip \
    python3-setuptools \
    opencv \
"

# =============================================================================
# Image features
# =============================================================================
IMAGE_FEATURES:append = " \
    ssh-server-openssh \
    package-management \
    debug-tweaks \
"

# debug-tweaks: empty root password, allow root login — SBC test only, not production

# =============================================================================
# WIC image dependencies (loader + Rockchip boot.img from kernel)
# =============================================================================
do_image_wic[depends] += " \
    u-boot-friendlyarm:do_deploy \
    virtual/kernel:do_deploy \
"
