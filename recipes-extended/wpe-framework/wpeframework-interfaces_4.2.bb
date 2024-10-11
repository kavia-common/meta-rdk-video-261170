SUMMARY = "WPEFramework interfaces"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=2f6c18f99faffa0e5d4ff478705c53f8"
PR = "r0"

require include/thunder.inc

inherit python3native

PV = "4.2+git${SRCPV}"

DEPENDS = "wpeframework wpeframework-tools-native"

SRC_URI = "git://github.com/rdkcentral/ThunderInterfaces.git;protocol=git;branch=R4;name=wpeframework-interfaces \
           file://r4.2/Library-version-Matched-With-Release-interfaces.patch \
           file://r4.2/SplitDeviceCapablities.patch \
           file://r4.2/0018-notifyclient-event-added.patch \
           file://r4.2/0020-Adding-the-VoiceCommand-API-for-Netflix-plugin.patch \
           file://r4.2/0001-Revert-Merge-pull-request-137-from-mikolaj-staworzyn.patch \
           file://r4.2/0001-Add-TextToSpeech-Interface.patch \
           file://r4.2/0001-RDK-37042-Add-interfaces-for-Airplay-Plugin.patch \
           file://r4.2/0001-RDK-40478-Run-AirplayDaemon-as-thunder-plugin.patch \
           file://r4.2/0001-OCDM-Adapter-Implementation.patch \
           file://r4.2/Inetflix-api-revert.patch \
           file://r4.2/0101-IWatermark-Interface-In-R4.patch \
           file://0001-add-PersistLoadWatermark.patch \
           file://r4.2/0007-RDK-IDeviceInfo-Changes.patch \
           file://r4.2/0110-OMWAPPI-910-Increase-subsamples-limit-for-4k-content_new.patch \
           file://r4.2/JDolbyOutput.h \
           file://r4.2/0001-Add-a-new-metrics-punch-through-on-the-OCDM-interface_4.2.patch \
	   file://r4.2/0001-RDK-44975-HomeKitAccessory-plugin-refactoring.patch \
           file://r4.2/DeviceInfo_SKU_R4.2.patch \
           file://r4.2/0001-RDK-45037-Secure-Storage-Thunder-Plugin.patch \
           file://0001-RDKTV-29897-Manufacturer-name-isn-t-displayed-on-Pio.patch \
           file://0021-RDKTV-31447-Manufacturer-name-Sky-CP.patch \
           file://r4.2/0001-RDKV-48604-User-Settings-Thunder-Plugin.patch \
           file://0001-RDKTV-31830-add-json-tags.patch \
           file://0001-DELIA-66115-ScopeType-enum-case-371.patch \
           file://r4.2/0001-RDK-51273-Add-IAnalytics-interface.patch \
           "

SRC_URI_append_kirkstone = " file://r4.2/kirkstone_version_r4.patch"
#
# Sep 29, 2022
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


#########
# FIXME # Mitigation to Thunder 4.2; Must be removed when upgraded to R4.3 & above   #
#########
do_install_append() {
    install -m 0644 ${WORKDIR}/r4.2/JDolbyOutput.h ${D}${includedir}/WPEFramework/interfaces/json/JDolbyOutput.h
}
#########


# ----------------------------------------------------------------------------

FILES_SOLIBSDEV = ""
FILES_${PN} += "${libdir}/* ${datadir}/WPEFramework/* ${PKG_CONFIG_DIR}/*.pc"
FILES_${PN}-dev += "${libdir}/cmake/*"
FILES_${PN}-dbg += "${libdir}/wpeframework/proxystubs/.debug/"
FILES_${PN} += "${includedir}/cdmi.h"

INSANE_SKIP_${PN} += "dev-so"
INSANE_SKIP_${PN}-dbg += "dev-so"
