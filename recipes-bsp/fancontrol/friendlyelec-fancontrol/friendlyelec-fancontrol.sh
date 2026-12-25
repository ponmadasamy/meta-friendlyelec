#!/bin/sh
# =============================================================================
# friendlyelec-fancontrol.sh
# PWM fan control for FriendlyElec NanoPC-T6
# =============================================================================
# Fan: 5V PWM fan on pwmchip1/pwm0
#      Period = 50000 ns
# Temperature: read from /sys/class/thermal/thermal_zone0/temp (millidegrees C)
# Thresholds (from FriendlyArm fa-fancontrol.sh):
#   > 75 °C  → 100% (duty = 49990 ns)
#   > 63 °C  →  75% (duty = 37490 ns)
#   > 58 °C  →  50% (duty = 24990 ns)
#   > 52 °C  →  25% (duty = 12490 ns)
#   else     →   0% (off, duty = 0)
# =============================================================================

PWM_CHIP="/sys/class/pwm/pwmchip1"
PWM_PATH="${PWM_CHIP}/pwm0"
THERMAL="/sys/class/thermal/thermal_zone0/temp"
PERIOD=50000

THRESHOLD_100=75000
THRESHOLD_75=63000
THRESHOLD_50=58000
THRESHOLD_25=52000

DUTY_100=49990
DUTY_75=37490
DUTY_50=24990
DUTY_25=12490
DUTY_OFF=0

# Export and configure PWM if not already done
if [ ! -d "${PWM_PATH}" ]; then
    echo 0 > "${PWM_CHIP}/export" 2>/dev/null || true
    sleep 0.1
fi

if [ -d "${PWM_PATH}" ]; then
    echo ${PERIOD} > "${PWM_PATH}/period"
    echo 0          > "${PWM_PATH}/duty_cycle"
    echo 1          > "${PWM_PATH}/enable"
fi

_set_duty() {
    local duty="$1"
    if [ -d "${PWM_PATH}" ]; then
        echo "${duty}" > "${PWM_PATH}/duty_cycle"
    fi
}

_read_temp() {
    cat "${THERMAL}" 2>/dev/null || echo 0
}

CURRENT_DUTY=-1

while true; do
    TEMP=$(_read_temp)

    if [ "${TEMP}" -ge "${THRESHOLD_100}" ]; then
        WANTED=${DUTY_100}
    elif [ "${TEMP}" -ge "${THRESHOLD_75}" ]; then
        WANTED=${DUTY_75}
    elif [ "${TEMP}" -ge "${THRESHOLD_50}" ]; then
        WANTED=${DUTY_50}
    elif [ "${TEMP}" -ge "${THRESHOLD_25}" ]; then
        WANTED=${DUTY_25}
    else
        WANTED=${DUTY_OFF}
    fi

    if [ "${WANTED}" -ne "${CURRENT_DUTY}" ]; then
        _set_duty "${WANTED}"
        CURRENT_DUTY=${WANTED}
        TEMP_C=$(( TEMP / 1000 ))
        logger -t fancontrol "temp=${TEMP_C}°C duty=${WANTED}/${PERIOD}"
    fi

    sleep 10
done
