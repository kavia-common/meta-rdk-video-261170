SUMMARY = "NetworkManager Thunder Plugin"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=86d3f3a95c324c9479bd8986968f4327"

# connectivity configuration
NETWORKMANAGER_CONN_ENDPOINT_1 ?= "http://clients3.google.com/generate_204"
NETWORKMANAGER_CONN_MONITOR_INTERVAL ?= "60"

# stun configuration
NETWORKMANAGER_STUN_ENDPOINT ?= "stun.l.google.com"
NETWORKMANAGER_STUN_PORT ?= "19302"

# Default Loglevel configuration
NETWORKMANAGER_LOGLEVEL ?= "3"

PR = "r0"
PV = "0.11.0"
S = "${WORKDIR}/git"

SRC_URI = "git://github.com/rdkcentral/networkmanager.git;protocol=https;branch=main"

# Mar 10, 2025
SRCREV = "b8e7adf44acccd3b047cd6d1be361b3d3d967fe3"

DEPENDS = " openssl rdk-logger zlib boost curl glib-2.0 wpeframework wpeframework-interfaces wpeframework-tools-native ${@bb.utils.contains('DISTRO_FEATURES', 'ENABLE_NETWORKMANAGER', ' networkmanager ', ' iarmbus iarmmgrs ', d)} "
RDEPENDS_${PN} += " wpeframework rdk-logger curl ${@bb.utils.contains('DISTRO_FEATURES', 'ENABLE_NETWORKMANAGER', ' networkmanager ', ' iarmbus iarmmgrs ', d)} "

inherit cmake pkgconfig python3native

# Specify any options you want to pass to cmake using EXTRA_OECMAKE:
EXTRA_OECMAKE += " \
                -DCMAKE_SYSROOT=${STAGING_DIR_HOST} \
                -DPLUGIN_NETWORKMANAGER_CONN_ENDPOINT_1="${NETWORKMANAGER_CONN_ENDPOINT_1}" \
                -DPLUGIN_NETWORKMANAGER_STUN_ENDPOINT="${NETWORKMANAGER_STUN_ENDPOINT}" \
                -DPLUGIN_NETWORKMANAGER_STUN_PORT="${NETWORKMANAGER_STUN_PORT}" \
                -DPLUGIN_NETWORKMANAGER_LOGLEVEL="${NETWORKMANAGER_LOGLEVEL}" \
                -DPLUGIN_NETWORKMANAGER_CONN_MONITOR_INTERVAL="${NETWORKMANAGER_CONN_MONITOR_INTERVAL}" \
                ${@bb.utils.contains('DISTRO_FEATURES', 'ENABLE_NETWORKMANAGER', '-DENABLE_GNOME_NETWORKMANAGER=ON', '', d)}  \
                -DPLUGIN_BUILD_REFERENCE="${SRCREV}" \
                -DCMAKE_VERBOSE_MAKEFILE:BOOL=ON    \
                -DPLUGIN_NETWORKMANAGER_STARTUPORDER="55" \
                -DPLUGIN_LEGACY_NW_STARTUPORDER="56" \
                -DPLUGIN_LEGACY_WIFI_STARTUPORDER="56" \
                "

FILES_${PN} = "${libdir}/* ${sysconfdir}/*"
#Restrict debian package renaming
DEBIAN_NOAUTONAME_${PN} = "1"
DEBIAN_NOAUTONAME_${PN}-dev = "1"
DEBIAN_NOAUTONAME_${PN}-dbg = "1"

do_install() {
   install -d ${D}${includedir}/WPEFramework/interfaces
   install -d ${D}${libdir}/wpeframework/plugins
   install -d ${D}/etc/WPEFramework/plugins
   install -m 0644 ${S}/INetworkManager.h ${D}${includedir}/WPEFramework/interfaces
   install -m 0644 ${B}/libWPEFramework*.so ${D}${libdir}/wpeframework/plugins
   install -m 0644 ${B}/config/NetworkManager.json ${D}/etc/WPEFramework/plugins
   install -m 0644 ${B}/config/LegacyPlugin*.json ${D}/etc/WPEFramework/plugins
}

FILES_${PN} += "${libdir}/* ${sysconfdir}/*"
FILES_${PN}-dev += "${includedir}/WPEFramework/interfaces/INetworkManager.h"
