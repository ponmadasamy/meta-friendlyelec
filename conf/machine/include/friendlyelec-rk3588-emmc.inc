# ============================================================================
# friendlyelec-rk3588-emmc.inc — eMMC boot variant
# ============================================================================
require conf/machine/include/friendlyelec-rk3588.inc

MACHINEOVERRIDES =. "friendlyelec-rk3588-emmc:"

WKS_FILE      = "friendlyelec-rk3588-emmc.wks"
IMAGE_FSTYPES = "ext4 tar.xz wic"
