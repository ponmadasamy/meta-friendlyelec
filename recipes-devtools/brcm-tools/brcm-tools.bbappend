# Scarthgap unpacks file:// sources into ${WORKDIR}, while upstream
# brcm-tools.bb sets S/UNPACKDIR to ${WORKDIR}/sources (empty). Compile
# from WORKDIR instead.
S = "${WORKDIR}"
UNPACKDIR = "${WORKDIR}"
