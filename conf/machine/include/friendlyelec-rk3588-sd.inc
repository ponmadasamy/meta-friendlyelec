# ============================================================================
# friendlyelec-rk3588-sd.inc — SD card boot variant
# ============================================================================
require conf/machine/include/friendlyelec-rk3588.inc

MACHINEOVERRIDES =. "friendlyelec-rk3588-sd:"

MACHINE_FEATURES:append = " sdcard"
WKS_FILE      = "friendlyelec-rk3588-sd.wks"
IMAGE_FSTYPES = "ext4 tar.xz wic"
