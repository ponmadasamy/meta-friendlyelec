SUMMARY = "FriendlyElec PWM fan controller for NanoPC-T6"
DESCRIPTION = "Monitors CPU temperature and controls the 5V PWM fan \
on NanoPC-T6 via pwmchip1/pwm0. Thresholds: >75C=100%, >63C=75%, \
>58C=50%, >52C=25%, else off. Derived from FriendlyElec fa-fancontrol.sh."
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = " \
    file://friendlyelec-fancontrol.sh \
    file://friendlyelec-fancontrol.service \
"

inherit systemd

SYSTEMD_PACKAGES = "${PN}"
SYSTEMD_SERVICE:${PN} = "friendlyelec-fancontrol.service"
SYSTEMD_AUTO_ENABLE = "enable"

do_install() {
    install -d ${D}${bindir}
    install -m 0755 ${WORKDIR}/friendlyelec-fancontrol.sh \
        ${D}${bindir}/friendlyelec-fancontrol.sh

    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${WORKDIR}/friendlyelec-fancontrol.service \
        ${D}${systemd_system_unitdir}/friendlyelec-fancontrol.service
}

RDEPENDS:${PN} = " \
    bash \
    util-linux \
"

FILES:${PN} = " \
    ${bindir}/friendlyelec-fancontrol.sh \
    ${systemd_system_unitdir}/friendlyelec-fancontrol.service \
"

COMPATIBLE_MACHINE = "nanopc-t6|friendlyelec-rk3588"
