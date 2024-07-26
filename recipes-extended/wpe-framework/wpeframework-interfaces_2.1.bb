SUMMARY = "WPEFramework interfaces"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=f1dffbfd5c2eb52e0302eb6296cc3711"
PR = "r0"

require include/thunder.inc

inherit python3native

PV = "2.1+git${SRCPV}"

DEPENDS = "wpeframework wpeframework-tools-native"

SRC_URI = "git://github.com/rdkcentral/ThunderInterfaces.git;protocol=git;branch=R2;name=wpeframework-interfaces \
           file://r2/0018-notifyclient-event-added.patch \
           file://r2/0020-Adding-the-VoiceCommand-API-for-Netflix-plugin.patch \
           file://r2/0001-Revert-Merge-pull-request-137-from-mikolaj-staworzyn.patch \
           file://r2/0001-Extend-web-browser-interface-for-XRE-usecases.patch \
           file://r2/0001-RDK-40478-Run-AirplayDaemon-as-thunder-plugin.patch \
           file://0001-add-PersistLoadWatermark.patch \
           file://r2/0110-OMWAPPI-910-Increase-subsamples-limit-for-4k-content_new.patch \
           file://r2/0001-Add-TextToSpeech-Interface.patch \
           file://r2/hdrtypes_displayinfo_R2.patch \
           file://r2/0001-Add-a-new-metrics-punch-through-on-the-OCDM-interface_2.1.patch \
           file://r2/DeviceInfo_SKU_R2.1.16.patch \
           file://r2/0001-RDK-45037-Secure-Storage-Thunder-Plugin.patch \
           file://0001-RDKTV-29897-Manufacturer-name-isn-t-displayed-on-Pio.patch \
           file://0021-RDKTV-31447-Manufacturer-name-Sky-CP.patch \
           file://r2/0001-RDK-51273-Add-IAnalytics-interface-R2.patch \
           "

SRC_URI_append_kirkstone = " file://r2/kirkstone_version_r2.patch"
# Sep 11, 2023
SRCREV_wpeframework-interfaces = "${THUNDER_RELEASE_TAG_NAME}"

# ----------------------------------------------------------------------------

PACKAGECONFIG ?= "release"

# ----------------------------------------------------------------------------

EXTRA_OECMAKE += " \
    -DBUILD_SHARED_LIBS=ON \
    -DBUILD_REFERENCE=${SRCREV} \
"

# ----------------------------------------------------------------------------

do_install_append() {
    if ${@bb.utils.contains("DISTRO_FEATURES", "opencdm", "true", "false", d)}
    then
        install -m 0644 ${D}${includedir}/WPEFramework/interfaces/IDRM.h ${D}${includedir}/cdmi.h
    fi
}

# ----------------------------------------------------------------------------

FILES_SOLIBSDEV = ""
FILES_${PN} += "${libdir}/* ${datadir}/WPEFramework/* ${PKG_CONFIG_DIR}/*.pc"
FILES_${PN}-dev += "${libdir}/cmake/*"
FILES_${PN}-dbg += "${libdir}/wpeframework/proxystubs/.debug/"
FILES_${PN} += "${includedir}/cdmi.h"

INSANE_SKIP_${PN} += "dev-so"
INSANE_SKIP_${PN}-dbg += "dev-so"
