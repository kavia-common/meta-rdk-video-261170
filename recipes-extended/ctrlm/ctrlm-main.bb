DESCRIPTION = "Control Manager component"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=3b83ef96387f14655fc854ddc3c6bd57"

SECTION = "base"
DEPENDS = "sqlite3 curl rdkversion jansson glib-2.0 systemd iarmbus iarmmgrs breakpad util-linux devicesettings nopoll rfc libarchive safec-common-wrapper gperf-native xr-voice-sdk libsyswrapper"

DEPENDS_append = " ${@bb.utils.contains('DISTRO_FEATURES', 'safec', ' safec', " ", d)}"
RDEPENDS_${PN}_append = " devicesettings"

PROVIDES = "ctrlm"
RPROVIDES_${PN} = "ctrlm"


inherit cmake pkgconfig ${@bb.utils.contains("DISTRO_FEATURES", "kirkstone", "python3native", "pythonnative", d)} syslog-ng-config-gen
SYSLOG-NG_FILTER = "ctrlm"
SYSLOG-NG_SERVICE_ctrlm = "ctrlm-hal-rf4ce.service ctrlm-main.service"
SYSLOG-NG_DESTINATION_ctrlm = "ctrlm_log.txt"
SYSLOG-NG_LOGRATE_ctrlm = "medium"

PV = "${RDK_RELEASE}+git${SRCPV}"
SRC_URI        = "${CMF_GIT_ROOT}/rdk/components/generic/control;protocol=${CMF_GIT_PROTOCOL};branch=${CMF_GIT_BRANCH};name=default"
SRC_URI_append = " file://ctrlm-main.service"
SRC_URI_append = " file://1_rf4ce.conf"
SRC_URI_append = " file://ctrlm-hal-rf4ce.service"

RECIPEDIR := "${THISDIR}/files"

SRCREV_default = "${AUTOREV}"
SRCREV_FORMAT = "default"

S = "${WORKDIR}/git"

FILES_${PN} += "${systemd_unitdir}/system/ctrlm-main.service "
FILES_${PN} += "${@bb.utils.contains('EXTRA_OECMAKE', '-DRF4CE_ENABLED=ON', '${systemd_unitdir}/system/ctrlm-main.service.d/1_rf4ce.conf', '', d)}"

SYSTEMD_PACKAGES += " ctrlm-main"
SYSTEMD_SERVICE_ctrlm-main  = "ctrlm-main.service"
SYSTEMD_SERVICE_ctrlm-main += "${@bb.utils.contains('DISTRO_FEATURES', 'ctrlm_generic', 'ctrlm-hal-rf4ce.service', '', d)}"

ENABLE_GPERFTOOLS_HEAPCHECK_WP_DISTRO = "1"

GPERFTOOLS_HEAPCHECK_CLASS := "${@bb.utils.contains('BBLAYERS', '${RDKROOT}/meta-rdk-comcast', 'comcast-gperftools-heapcheck-wp', '', d)}"

inherit systemd coverity ${GPERFTOOLS_HEAPCHECK_CLASS}

BREAKPAD_BIN = "controlMgr"

INCLUDE_DIRS = " \
    -I=${includedir} \
    -I=${includedir}/glib-2.0 \
    -I=${libdir}/glib-2.0/include \
    -I=${includedir}/gio-unix-2.0 \
    -I=${includedir}/rdk/iarmbus \
    -I=${includedir}/rdk/iarmmgrs-hal \
    -I=${includedir}/wdmp-c \
    -I=${includedir}/rdk/ds \
    -I=${includedir}/rdk/ds-rpc \
    -I=${includedir}/rdk/ds-hal \
    "

CFLAGS_append = " -std=c11 -fPIC -D_REENTRANT -rdynamic -Wall -Werror ${INCLUDE_DIRS}"

CXXFLAGS_append = " -std=c++11 -fPIC -D_REENTRANT -rdynamic -Wall -Werror ${INCLUDE_DIRS}"

CXXFLAGS_append = "${@bb.utils.contains('DISTRO_FEATURES_RDK', 'comcast-gperftools-heapcheck-wp', ' -DFDC_ENABLED', '', d)}"

CXXFLAGS_append = " -DSYSTEMD_NOTIFY"
CXXFLAGS_append = " -DXR15_704"

CXXFLAGS_append = " ${@bb.utils.contains('DISTRO_FEATURES', 'safec',  ' `pkg-config --cflags libsafec`', '-fPIC', d)}"
CXXFLAGS_append_client = " ${@bb.utils.contains('DISTRO_FEATURES', 'safec',  ' `pkg-config --cflags libsafec`', '-fPIC', d)}"

CXXFLAGS_append = " ${@bb.utils.contains('DISTRO_FEATURES', 'safec', '', ' -DSAFEC_DUMMY_API', d)}"

#CXXFLAGS_append = " -DCTRLM_ASSERT_ON_WRONG_THREAD"
#CXXFLAGS_append = " -DMEM_DEBUG"
#CXXFLAGS_append = " -DANSI_CODES_DISABLED"

LDFLAGS=" -lrt -lpthread -lstdc++ -lsqlite3 -lcurl -lgio-2.0 -lgobject-2.0 -lglib-2.0 -lz -lpthread -larchive -ljansson -ldbus-1 -luuid -lIARMBus -lds -lnopoll -lssl -lcrypto -lsystemd -ldshalcli -lrfcapi -lrdkversion -lsecure_wrapper -lxr-voice-sdk"

# Default to STB Platform
PLATFORM ??= "STB"
EXTRA_OECMAKE_append = "${@bb.utils.contains('PLATFORM', 'STB', ' -DPLATFORM_STB=ON', '', d)}"
EXTRA_OECMAKE_append = "${@bb.utils.contains('PLATFORM', 'TV', ' -DPLATFORM_TV=ON', '', d)}"

# Default to HDMI / CEC discovery for IRDB
# Options: NONE / HDMI / CEC / ALL
IRDB_DISCOVERY_DEFAULT = "ALL"
IRDB_DISCOVERY ??= "${IRDB_DISCOVERY_DEFAULT}"
CXXFLAGS_append  = " ${@bb.utils.contains('IRDB_DISCOVERY', 'ALL', ' -DIRDB_HDMI_DISCOVERY -DIRDB_CEC_DISCOVERY', '', d)}"
CXXFLAGS_append  = " ${@bb.utils.contains('IRDB_DISCOVERY', 'HDMI', ' -DIRDB_HDMI_DISCOVERY', '', d)}"
CXXFLAGS_append  = " ${@bb.utils.contains('IRDB_DISCOVERY', 'CEC', ' -DIRDB_CEC_DISCOVERY', '', d)}"

# Thunder Dependency
THUNDER           ??= "false"
CXXFLAGS_append     = "${@bb.utils.contains('THUNDER', 'true', ' -I=${includedir}/WPEFramework/ -I=${includedir}/WPEFramework/core/', '', d)}"
LDFLAGS_append      = "${@bb.utils.contains('THUNDER', 'true', ' -lWPEFrameworkCore -lWPEFrameworkPlugins', '', d)}"
DISTRO_FEATURES_CHECK = "wpe_r4_4 wpe_r4"
LDFLAGS_append      = "${@bb.utils.contains('THUNDER', 'true', bb.utils.contains_any('DISTRO_FEATURES', '${DISTRO_FEATURES_CHECK}', " -lWPEFrameworkCOM -lWPEFrameworkWebSocket ", " -lWPEFrameworkProtocols -lWPEFrameworkTracing", d), " ", d)}"

DEPENDS_append       = "${@bb.utils.contains('THUNDER', 'true', ' wpeframework', '', d)}"
EXTRA_OECMAKE_append = "${@bb.utils.contains('THUNDER', 'true', ' -DTHUNDER=ON', '', d)}"

THUNDER_SECURITY   ??= "${@bb.utils.contains('DISTRO_FEATURES', 'thunder_security_disable', 'false', 'true', d)}"
DEPENDS_append       = "${@bb.utils.contains('THUNDER_SECURITY', 'true', ' wpeframework-clientlibraries', '', d)}"
LDFLAGS_append       = "${@bb.utils.contains('THUNDER_SECURITY', 'true', ' -lWPEFrameworkSecurityUtil', '', d)}"
EXTRA_OECMAKE_append = "${@bb.utils.contains('THUNDER_SECURITY', 'true', ' -DTHUNDER_SECURITY=ON', '', d)}"

# Memory Lock Implementation
MEMORY_LOCK       ??= "false"
CXXFLAGS_append     = "${@bb.utils.contains('MEMORY_LOCK', 'true', ' -DMEMORY_LOCK', '', d)}"
LDFLAGS_append      = "${@bb.utils.contains('MEMORY_LOCK', 'true', ' -lclnl', '', d)}"
DEPENDS_append      = "${@bb.utils.contains('MEMORY_LOCK', 'true', ' clnl', '', d)}"

LDFLAGS_append = " ${@bb.utils.contains('DISTRO_FEATURES', 'safec', ' `pkg-config --libs libsafec`', '', d)}"

# Telemetry Support
TELEMETRY_SUPPORT  ??= "false"
DEPENDS_append       = "${@bb.utils.contains('TELEMETRY_SUPPORT', 'true', ' telemetry', '', d)}"
LDFLAGS_append       = "${@bb.utils.contains('TELEMETRY_SUPPORT', 'true', ' -ltelemetry_msgsender', '', d)}"
EXTRA_OECMAKE_append = "${@bb.utils.contains('TELEMETRY_SUPPORT', 'true', ' -DTELEMETRY_SUPPORT=ON', '', d)}"

##################################################
# BLE support BEGIN

RDEPENDS_${PN}_append = "${@bb.utils.contains('DISTRO_FEATURES', 'bluetooth', ' bluez5', '', d)}"

RDEPENDS_${PN}_append = "${@bb.utils.contains('DISTRO_FEATURES', 'bluetooth', ' bluetooth-mgr', '', d)}"
DEPENDS_append = "${@bb.utils.contains('DISTRO_FEATURES', 'bluetooth', ' bluetooth-mgr', '', d)}"
LDFLAGS_append = "${@bb.utils.contains('DISTRO_FEATURES', 'bluetooth', ' -lBTMgr', '', d)}"

EXTRA_OECMAKE_append = "${@bb.utils.contains('DISTRO_FEATURES', 'bluetooth', ' -DBLE_ENABLED=ON', '', d)}"
SRC_URI_append = "${@bb.utils.contains('DISTRO_FEATURES', 'bluetooth', ' file://2_bluetooth.conf', '', d)}"
FILES_${PN} += "${@bb.utils.contains('DISTRO_FEATURES', 'bluetooth', '${systemd_unitdir}/system/ctrlm-main.service.d/2_bluetooth.conf', '', d)}"

#100 byte ADPCM coming from BLE remote needs to be decoded to PCM before sending to endpoint
CXXFLAGS_append = "${@bb.utils.contains('DISTRO_FEATURES', 'bluetooth', ' -DAUDIO_DECODE', '', d)}"

# BLE Services Implementation
BLE_SERVICES       ??= "false"
DEPENDS_append       = "${@bb.utils.contains('BLE_SERVICES', 'true', ' ctrlm-ble-services', '', d)}"
EXTRA_OECMAKE_append = "${@bb.utils.contains('BLE_SERVICES', 'true', ' -DBLE_SERVICES=ON', '', d)}"

# BLE support END
##################################################

# libevdev is needed for BLE platforms and IR key monitor thread
DEPENDS_append = " libevdev"
LDFLAGS_append = " -levdev"
CXXFLAGS_append  = " -DIR_INPUT_DEVICE_NAME=${IR_INPUT_DEVICE_NAME}"
CTRLM_GENERIC = "${@bb.utils.contains('DISTRO_FEATURES', 'ctrlm_generic', 'true', 'false', d)}"

# Advanced Secure Binding Support
ASB ??= "false"
EXTRA_OEMAKE_append = "${@bb.utils.contains('ASB', 'true', ' -DASB=ON', '', d)}"

# Authorization Support
AUTH             ??= "false"
AUTH_RECEIVER_ID ??= "false"
AUTH_DEVICE_ID   ??= "false"
AUTH_ACCOUNT_ID  ??= "false"
AUTH_PARTNER_ID  ??= "false"
AUTH_EXPERIENCE  ??= "false"
AUTH_SAT_TOKEN   ??= "false"
EXTRA_OECMAKE_append = "${@bb.utils.contains('AUTH',             'true', ' -DAUTH_ENABLED=ON', '', d)}"
EXTRA_OECMAKE_append = "${@bb.utils.contains('AUTH_RECEIVER_ID', 'true', ' -DAUTH_RECEIVER_ID=ON', '', d)}"
EXTRA_OECMAKE_append = "${@bb.utils.contains('AUTH_DEVICE_ID',   'true', ' -DAUTH_DEVICE_ID=ON', '', d)}"
EXTRA_OECMAKE_append = "${@bb.utils.contains('AUTH_ACCOUNT_ID',  'true', ' -DAUTH_ACCOUNT_ID=ON', '', d)}"
EXTRA_OECMAKE_append = "${@bb.utils.contains('AUTH_PARTNER_ID',  'true', ' -DAUTH_PARTNER_ID=ON', '', d)}"
EXTRA_OECMAKE_append = "${@bb.utils.contains('AUTH_EXPERIENCE',  'true', ' -DAUTH_EXPERIENCE=ON', '', d)}"
EXTRA_OECMAKE_append = "${@bb.utils.contains('AUTH_SAT_TOKEN',   'true', ' -DAUTH_SAT_TOKEN=ON', '', d)}"

IRDB ??= "false"
EXTRA_OECMAKE_append = "${@bb.utils.contains('IRDB', 'true', ' -DIRDB=ON', '', d)}"

RF4CE_PACKET_ANALYSIS ??= "false"
EXTRA_OECMAKE_append = "${@bb.utils.contains('RF4CE_PACKET_ANALYSIS', 'true', ' -DRF4CE_PACKET_ANALYSIS=ON', '', d)}"

VOICE_NEXTGEN_MAC ??= "false"
EXTRA_OECMAKE_append = "${@bb.utils.contains('VOICE_NEXTGEN_MAC', 'true', ' -DVOICE_NEXTGEN_MAC=ON', '', d)}"

VOICE_KEYWORD_BEEP ??= "false"
EXTRA_OECMAKE_append = "${@bb.utils.contains('VOICE_KEYWORD_BEEP', 'true', ' -DVOICE_KEYWORD_BEEP=ON', '', d)}"

SUPPORT_VOICE_DEST_HTTP   ?= "false"
SUPPORT_VOICE_DEST_ALSA   ?= "false"

export CTRLM_UTILS_JSON_TO_HEADER  = "${RECIPE_SYSROOT}/usr/include/vsdk_json_to_header.py"
export CTRLM_UTILS_JSON_COMBINE    = "${RECIPE_SYSROOT}/usr/include/vsdk_json_combine.py"

export STAGING_BINDIR_NATIVE

CTRLM_CONFIG_VSDK     = "${PKG_CONFIG_SYSROOT_DIR}/usr/include/xrsr_config.json"
CTRLM_CONFIG_CPC      = "${PKG_CONFIG_SYSROOT_DIR}/usr/include/ctrlm_cpc_config.json"
CTRLM_CONFIG_OEM_ADD  = "${S}/../ctrlm_config_oem.add.json"
CTRLM_CONFIG_OEM_SUB  = "${S}/../ctrlm_config_oem.sub.json"
CTRLM_CONFIG_CPC_ADD  = "${S}/../ctrlm_config_cpc.add.json"
CTRLM_CONFIG_CPC_SUB  = "${S}/../ctrlm_config_cpc.sub.json"
CTRLM_CONFIG_MAIN_ADD = "${S}/../ctrlm_config_main.add.json"
CTRLM_CONFIG_MAIN_SUB = "${S}/../ctrlm_config_main.sub.json"

EXTRA_OECMAKE_append  = " -DCTRLM_UTILS_JSON_COMBINE=${CTRLM_UTILS_JSON_COMBINE} -DCTRLM_UTILS_JSON_TO_HEADER=${CTRLM_UTILS_JSON_TO_HEADER} -DCTRLM_CONFIG_JSON_VSDK=${CTRLM_CONFIG_VSDK} -DCTRLM_CONFIG_JSON_CPC=${CTRLM_CONFIG_CPC} -DCTRLM_CONFIG_JSON_OEM_SUB=${CTRLM_CONFIG_OEM_SUB} -DCTRLM_CONFIG_JSON_OEM_ADD=${CTRLM_CONFIG_OEM_ADD} -DCTRLM_CONFIG_JSON_CPC_SUB=${CTRLM_CONFIG_CPC_SUB} -DCTRLM_CONFIG_JSON_CPC_ADD=${CTRLM_CONFIG_CPC_ADD} -DCTRLM_CONFIG_JSON_MAIN_ADD=${CTRLM_CONFIG_MAIN_ADD} -DCTRLM_CONFIG_JSON_MAIN_SUB=${CTRLM_CONFIG_MAIN_SUB}"
EXTRA_OECMAKE_append = "${@ ' -DXRSR_HTTP=ON' if (d.getVar('SUPPORT_VOICE_DEST_HTTP', expand=False) == "true") else ''}"
EXTRA_OECMAKE_append = "${@ ' -DXRSR_SDT=ON' if (d.getVar('SUPPORT_VOICE_DEST_ALSA', expand=False) == "true") else ''}"

DEPENDS_append   = "${@ ' virtual-mic' if (d.getVar('SUPPORT_VOICE_DEST_ALSA',   expand=False) == "true") else ''}"

EXTRA_OECMAKE_append = " -DCMAKE_SYSROOT=${RECIPE_SYSROOT}"
EXTRA_OECMAKE_append = " -DGIT_BRANCH=${CMF_GIT_BRANCH}"
EXTRA_OECMAKE_append = "${@bb.utils.contains('DISTRO_FEATURES', 'ctrlm_mic_tap', ' -DMIC_TAP=ON', '', d)}"

RF4CE_ENABLED = "${@bb.utils.contains('MACHINE_FEATURES', 'rf4ce' ,'true', 'false', d)}"
BLE_ENABLED   = "${@bb.utils.contains('MACHINE_FEATURES', 'ble-rcu' ,'true', 'false', d)}"

addtask ctrlm_config after do_configure before do_compile
do_ctrlm_config() {
    if [ "${RF4CE_ENABLED}" = false -a "${BLE_ENABLED}" = true ]; then
        echo '{"network_rf4ce":{}}' > ${CTRLM_CONFIG_MAIN_SUB}
    fi

    if [ "${BLE_ENABLED}" = false -a "${RF4CE_ENABLED}" = true ]; then
        echo '{"network_ble":{}}' > ${CTRLM_CONFIG_MAIN_SUB}
    fi
}

CXXFLAGS_append = " ${EXTRA_OECMAKE}"
do_install_append() {
    install -d ${D}${systemd_unitdir}/system
    install -m 0644 ${RECIPEDIR}/ctrlm-main.service ${D}${systemd_unitdir}/system/

    if ${@bb.utils.contains('EXTRA_OECMAKE', '-DRF4CE_ENABLED=ON', 'true', 'false', d)}; then
       install -d ${D}${systemd_unitdir}/system/ctrlm-main.service.d/
       install -m 0644 ${RECIPEDIR}/1_rf4ce.conf ${D}${systemd_unitdir}/system/ctrlm-main.service.d/
    fi

    if ${@bb.utils.contains('DISTRO_FEATURES', 'bluetooth', 'true', 'false', d)}; then
       install -d ${D}${systemd_unitdir}/system/ctrlm-main.service.d/
       install -m 0644 ${RECIPEDIR}/2_bluetooth.conf ${D}${systemd_unitdir}/system/ctrlm-main.service.d/
    fi

    if [ "${CTRLM_GENERIC}" = "true" ]; then
       install -m 0644 ${RECIPEDIR}/ctrlm-hal-rf4ce.service ${D}${systemd_unitdir}/system/
    fi
}

addtask clean_oem_config after do_unpack before do_configure

do_clean_oem_config() {
    rm -f ${CTRLM_CONFIG_CPC_ADD} ${CTRLM_CONFIG_CPC_SUB} ${CTRLM_CONFIG_OEM_ADD} ${CTRLM_CONFIG_OEM_SUB}
}

