# ============================================================================
# friendlyelec-rk3588-nvme.inc — NVMe root variant (boot on eMMC, root on NVMe)
# ============================================================================
# The RK3588 cannot boot directly from NVMe; eMMC (or SD) is always the boot
# medium. This variant keeps boot on eMMC and mounts the root filesystem from
# an M.2 NVMe SSD.
# ============================================================================
require conf/machine/include/friendlyelec-rk3588-emmc.inc

MACHINEOVERRIDES =. "friendlyelec-rk3588-nvme:"

MACHINE_FEATURES:append = " nvme"
WKS_FILE      = "friendlyelec-rk3588-nvme.wks"
