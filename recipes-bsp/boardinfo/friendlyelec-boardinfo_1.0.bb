SUMMARY = "FriendlyElec board information utility"
DESCRIPTION = "Installs fa-boardinfo.sh which reports board model (from device-tree), \
hardware revision, serial number (from vendor-storage / eMMC RPMB), \
MAC addresses and CPU/RAM info. Derived from FriendlyElec fa-boardinfo.sh."
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = " \
    file://fa-boardinfo.sh \
"

do_install() {
    install -d ${D}${bindir}
    install -m 0755 ${WORKDIR}/fa-boardinfo.sh \
        ${D}${bindir}/fa-boardinfo.sh
    install -m 0755 ${WORKDIR}/fa-boardinfo.sh \
        ${D}${bindir}/boardinfo
}

RDEPENDS:${PN} = "bash"

FILES:${PN} = " \
    ${bindir}/fa-boardinfo.sh \
    ${bindir}/boardinfo \
"

COMPATIBLE_MACHINE = "nanopc-t6|friendlyelec-rk3588"
