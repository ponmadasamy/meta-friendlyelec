# =============================================================================
# u-boot-friendlyarm_2017.09.bb
# FriendlyElec U-Boot for NanoPC-T6 (RK3588)
# =============================================================================
# Source:  https://github.com/friendlyarm/uboot-rockchip
# Branch:  nanopi6-v2017.09
# =============================================================================

inherit python3-dir

require recipes-bsp/u-boot/u-boot.inc
require recipes-bsp/u-boot/u-boot-common.inc

PROVIDES = "virtual/bootloader"

DEPENDS += "bc-native dtc-native"

PV = "2017.09"

LIC_FILES_CHKSUM = "file://Licenses/README;md5=a2c678cfd4a4d97135585cad908541c6"

SRCREV       = "44f011c4ba9b543cf5e29305ab22c2b2e75f5d10"
SRCREV_rkbin = "c41b714cacd249e3ef69b2bbe774da5095eefd72"

SRC_URI = " \
    git://github.com/friendlyarm/uboot-rockchip;protocol=https;branch=nanopi6-v2017.09 \
    git://github.com/JeffyCN/mirrors.git;protocol=https;branch=rkbin;name=rkbin;destsuffix=rkbin \
"

SRCREV_FORMAT = "default_rkbin"

DEPENDS:append = " ${PYTHON_PN}-native"
DEPENDS:append = " coreutils-native ${PYTHON_PN}-pyelftools-native"

# NanoPC-T6 uses the nanopi6 U-Boot config; machine conf can override via RK_UBOOT_CFG
RK_UBOOT_CFG ?= "nanopi6"

do_configure:prepend() {
    # destsuffix=rkbin unpacks to ${WORKDIR}/rkbin next to ${S}=${WORKDIR}/git,
    # which is what make.sh expects as ../rkbin. Do not ln via ${UNPACKDIR}/../
    # (UNPACKDIR can be empty → broken "/../rkbin").
    if [ ! -e "${S}/../rkbin" ] && [ -d "${WORKDIR}/rkbin" ]; then
        ln -rsf "${WORKDIR}/rkbin" "${S}/../rkbin"
    fi

    # Ensure scripts use /usr/bin/env python3
    for s in $(grep -rIl python ${S}); do
        sed -i -e '1s|^#!.*python[23]*|#!/usr/bin/env ${PYTHON_PN}|' $s
    done

    # Python-3 compatibility fixups in make_fit_atf.py
    sed -i -e 's/\(open([^,]*\))/\1, "rb")/' \
           -e 's/print >> \([^,]*\), *\(.*\),*$/print(\2, file=\1)/' \
           -e 's/print \(.*\)$/print(\1)/' \
           ${S}/arch/arm/mach-rockchip/make_fit_atf.py

    # Strip stages from make.sh that conflict with BitBake's own make invocation
    sed -i -e '/^select_tool/d' -e '/^clean/d' -e '/^\t*make/d' \
           -e '/which python2/{n;n;s/exit 1/true/}' ${S}/make.sh

    # Ensure make.sh uses the correct Rockchip SoC family name
    sed -i "s/PLAT=.*/PLAT=${RK_SOC_FAMILY}/" ${S}/make.sh

    [ ! -e "${S}/.config" ] || make -C ${S} mrproper

    sed -i 's/ found;/ found = NULL;/' ${S}/lib/avb/libavb/avb_slot_verify.c
}

# Rockchip-style loader binary output names
RK_IDBLOCK_IMG = "idblock.img"
RK_LOADER_BIN  = "loader.bin"
RK_TRUST_IMG   = "trust.img"

UBOOT_BINARY   = "uboot.img"

do_compile:append() {
    cd ${B}

    # Copy the build-system files make.sh needs into the build directory
    for d in make.sh scripts configs arch/arm/mach-rockchip; do
        cp -rT ${S}/${d} ${d}
    done

    # Pack Rockchip-style loader images
    if [ "${RK_UBOOT_SPL}" ]; then
        ./make.sh ${RK_UBOOT_CFG} --spl-new
        if ! grep -q "ROCKCHIP_FIT_IMAGE_PACK=y" .config; then
            ./make.sh --spl
        fi
    else
        ./make.sh ${RK_UBOOT_CFG}
    fi
    ln -sf *_loader*.bin "${RK_LOADER_BIN}"

    bbnote "${PN}: Generating ${RK_IDBLOCK_IMG}..."
    if ls *.img | grep -q idblock; then
        ln -sf *_idblock_*.img "${RK_IDBLOCK_IMG}"
    else
        ./make.sh --idblock
        ln -sf idblock.bin "${RK_IDBLOCK_IMG}"
    fi
}

do_deploy:append() {
    cd ${B}

    for binary in "${RK_IDBLOCK_IMG}" "${RK_LOADER_BIN}" "${RK_TRUST_IMG}"; do
        [ -f "${binary}" ] || continue
        install "${binary}" "${DEPLOYDIR}/${binary}-${PV}"
        ln -sf "${binary}-${PV}" "${DEPLOYDIR}/${binary}"
    done
}
