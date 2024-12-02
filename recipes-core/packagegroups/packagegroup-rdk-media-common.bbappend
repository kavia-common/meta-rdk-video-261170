
RDEPENDS_packagegroup-rdk-media-common += "\
    ${MFR} \
    "

MFR_qemuall = ""
MFR ?= "${@bb.utils.contains('DISTRO_FEATURES', 'nopod', ' ', 'mfr-data', d)}"

RDEPENDS_packagegroup-rdk-media-common += "\
   essos-examples \
   ${@bb.utils.contains_any('DISTRO_FEATURES', 'wpe_r4 wpe_r4_4', 'networkmanager-plugin', '', d)} \
   ${@bb.utils.contains("DISTRO_FEATURES", "rdkshell", "rdkshell", "", d)} \
   ${@bb.utils.contains("DISTRO_FEATURES", "offline_apps", "lxapp-bt-audio  residentui", "", d)} \
   ${@bb.utils.contains("DISTRO_FEATURES", "build_rne", "rdkresidentapp wpeframework-ui", "", d)} \
   ${@bb.utils.contains('DISTRO_FEATURES', 'fwupgrader', 'rdkfwupgrader', '', d)} \
   ${@bb.utils.contains('DISTRO_FEATURES', 'enable_rialto','rialto-client rialto-server rialto-servermanager rialto-gstreamer rialto-ocdm', '', d) } \
   ${@bb.utils.contains('DISTRO_FEATURES', 'thunder_startup_services', 'thunderstartupservices', '', d)} \
   ${@bb.utils.contains('DISTRO_FEATURES', 'wpe_r4_4', 'packagemanager', '', d)} \
   ${@bb.utils.contains('DISTRO_FEATURES', 'apparmor_segmented_global', 'apparmor-cache','',d)} \
   "
