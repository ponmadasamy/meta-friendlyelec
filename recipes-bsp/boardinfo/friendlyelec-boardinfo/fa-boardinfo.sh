#!/bin/sh
# =============================================================================
# fa-boardinfo.sh — Board information script for NanoPC-T6
# =============================================================================
# Derived from FriendlyElec buildroot fa-boardinfo.sh
# Reads board model, hardware revision and MAC addresses from device-tree
# and OTP fuses via the vendor-storage interface.
# =============================================================================

# Board model from device-tree
DT_MODEL="/proc/device-tree/model"

if [ -f "${DT_MODEL}" ]; then
    MODEL=$(cat "${DT_MODEL}" | tr -d '\0')
else
    MODEL="Unknown"
fi

# Hardware revision from device-tree (optional, may not be present)
DT_REVISION="/proc/device-tree/board/revision"
if [ -f "${DT_REVISION}" ]; then
    REVISION="v$(cat "${DT_REVISION}" | tr -d '\0')"
else
    REVISION="unknown"
fi

# SN from vendor-storage (stored in eMMC RPMB by FriendlyArm factory tools)
SN_FILE="/proc/vendor_storage/sn"
if [ -f "${SN_FILE}" ]; then
    SN=$(cat "${SN_FILE}" 2>/dev/null | tr -d '\n')
else
    SN="N/A"
fi

# MAC addresses from vendor-storage or device-tree
MAC0_FILE="/proc/vendor_storage/mac"
if [ -f "${MAC0_FILE}" ]; then
    MAC0=$(cat "${MAC0_FILE}" 2>/dev/null | tr -d '\n')
else
    MAC0=$(cat /sys/class/net/eth0/address 2>/dev/null || echo "N/A")
fi

MAC1=$(cat /sys/class/net/eth1/address 2>/dev/null || echo "N/A")

# CPU info
CPU_CORES=$(nproc 2>/dev/null || echo "?")
CPU_FREQ=$(cat /sys/devices/system/cpu/cpu0/cpufreq/cpuinfo_max_freq 2>/dev/null \
           | awk '{printf "%.0f MHz", $1/1000}' || echo "unknown")

# Memory
MEM_KB=$(awk '/MemTotal/ {print $2}' /proc/meminfo 2>/dev/null || echo 0)
MEM_GB=$(awk "BEGIN {printf \"%.0f\", ${MEM_KB}/1048576}")

# Output board info
echo "===================================================="
echo " FriendlyElec Board Information"
echo "===================================================="
echo " Model    : ${MODEL}"
echo " Revision : ${REVISION}"
echo " SN       : ${SN}"
echo " CPU      : ${CPU_CORES} cores @ ${CPU_FREQ}"
echo " RAM      : ${MEM_GB} GB"
echo " eth0 MAC : ${MAC0}"
echo " eth1 MAC : ${MAC1}"
echo "===================================================="
