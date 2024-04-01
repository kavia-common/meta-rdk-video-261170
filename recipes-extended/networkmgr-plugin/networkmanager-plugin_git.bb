SUMMARY = "Network Manager Thunder Plugin"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://../LICENSE;md5=16cf2209d4e903e4d5dcd75089d7dfe2"

# connectivity configuration
NETWORKMANAGER_CONN_ENDPOINT_1 ?= "http://clients3.google.com/generate_204"
NETWORKMANAGER_CONN_ENDPOINT_2 ?= " "
NETWORKMANAGER_CONN_ENDPOINT_3 ?= " "
NETWORKMANAGER_CONN_ENDPOINT_4 ?= " "
NETWORKMANAGER_CONN_ENDPOINT_5 ?= " "
NETWORKMANAGER_CONN_MONITOR_INTERVAL ?= "60"

# stun configuration
NETWORKMANAGER_STUN_ENDPOINT ?= "stun.l.google.com"
NETWORKMANAGER_STUN_PORT ?= "19302"

# Default Loglevel configuration
NETWORKMANAGER_LOGLEVEL ?= "5"

PR = "r1"
PV = "0.1.0"
S = "${WORKDIR}/git/NetworkManager"

SRC_URI = "git://github.com/rdkcentral/rdkservices.git;protocol=https;branch=main"

# Apr 01, 2024
SRCREV = "5fd17fb98132ebf4361ee97d6aed9a82962d9ecd"

DEPENDS = "openssl zlib boost curl glib-2.0 wpeframework wpeframework-tools-native wpeframework-interfaces iarmbus iarmmgrs"
RDEPENDS_${PN} += "wpeframework curl iarmbus iarmmgrs"

inherit cmake pkgconfig python3native

# Specify any options you want to pass to cmake using EXTRA_OECMAKE:
EXTRA_OECMAKE += " \
                -DCMAKE_SYSROOT=${STAGING_DIR_HOST} \
                -DPLUGIN_NETWORKMANAGER_CONN_ENDPOINT_1="${NETWORKMANAGER_CONN_ENDPOINT_1}" \
                -DPLUGIN_NETWORKMANAGER_CONN_ENDPOINT_2="${NETWORKMANAGER_CONN_ENDPOINT_2}" \
                -DPLUGIN_NETWORKMANAGER_CONN_ENDPOINT_3="${NETWORKMANAGER_CONN_ENDPOINT_3}" \
                -DPLUGIN_NETWORKMANAGER_CONN_ENDPOINT_4="${NETWORKMANAGER_CONN_ENDPOINT_4}" \
                -DPLUGIN_NETWORKMANAGER_CONN_ENDPOINT_5="${NETWORKMANAGER_CONN_ENDPOINT_5}" \
                -DPLUGIN_NETWORKMANAGER_STUN_ENDPOINT="${NETWORKMANAGER_STUN_ENDPOINT}" \
                -DPLUGIN_NETWORKMANAGER_STUN_PORT="${NETWORKMANAGER_STUN_PORT}" \
                -DPLUGIN_NETWORKMANAGER_LOGLEVEL="${NETWORKMANAGER_LOGLEVEL}" \
                -DPLUGIN_NETWORKMANAGER_CONN_MONITOR_INTERVAL="${NETWORKMANAGER_CONN_MONITOR_INTERVAL}" \
                "

FILES_${PN} = "${libdir}/* ${sysconfdir}/*"
#Restrict debian package renaming
DEBIAN_NOAUTONAME_${PN} = "1"
DEBIAN_NOAUTONAME_${PN}-dev = "1"
DEBIAN_NOAUTONAME_${PN}-dbg = "1"
