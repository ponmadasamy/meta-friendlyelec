# =============================================================================
# linux-friendlyarm_6.1.bb
# FriendlyElec Linux 6.1 kernel for NanoPC-T6 (RK3588)
# =============================================================================
# Source:  https://github.com/friendlyarm/kernel-rockchip
# Branch:  nanopi6-v6.1.y
# =============================================================================

require recipes-kernel/linux/linux-yocto.inc
# Inc lives in meta-rockchip (BBPATH); bare "linux-rockchip.inc" only resolves
# next to JeffyCN's linux-rockchip_*.bb in the same directory.
require recipes-kernel/linux/linux-rockchip.inc

SRCREV = "c8ae7970abdc7d82af51f442ea29b307322a0199"

SRC_URI = " \
    git://github.com/friendlyarm/kernel-rockchip;protocol=https;branch=nanopi6-v6.1.y \
    file://nanopc-t6-npu.cfg \
    file://nanopc-t6-camera.cfg \
    file://nanopc-t6-networking.cfg \
    file://nanopc-t6-mipi-csi-sync.cfg \
    file://0001-nanopi6-bootargs-root-mmcblk2p3.patch \
"

LIC_FILES_CHKSUM = "file://COPYING;md5=6bc538ed5bd9a7fc9398086aedcd7e46"

KERNEL_VERSION_SANITY_SKIP = "1"
LINUX_VERSION = "6.1"

COMPATIBLE_MACHINE = "nanopc-t6|friendlyelec-rk3588"

# =============================================================================
# Mali CSF firmware: FA kernel embeds mali_csffw.bin via .incbin with a path
# relative to the build tree (O=). Yocto uses out-of-tree B != S, so symlink
# the blob into ${B} before compile (same for bifrost if present).
# =============================================================================
do_compile:prepend() {
    for d in drivers/gpu/arm/valhall drivers/gpu/arm/bifrost; do
        if [ -f "${S}/${d}/mali_csffw.bin" ]; then
            mkdir -p "${B}/${d}"
            ln -sfn "${S}/${d}/mali_csffw.bin" "${B}/${d}/mali_csffw.bin"
        fi
    done
}
