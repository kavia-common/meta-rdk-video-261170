SUMMARY = "WPEFramework interfaces"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=2f6c18f99faffa0e5d4ff478705c53f8"
PR = "r0"

inherit python3native

require include/thunder.inc
DEPENDS = "wpeframework wpeframework-tools-native"

SRC_URI = "git://github.com/rdkcentral/ThunderInterfaces.git;protocol=git;branch=R4_4;name=wpeframework-interfaces \
           file://r4.4/Library-version-Matched-With-Release-interfaces.patch \
           file://r4.2/SplitDeviceCapablities.patch \
           file://r4.2/0018-notifyclient-event-added.patch \
           file://r4.2/0020-Adding-the-VoiceCommand-API-for-Netflix-plugin.patch \
           file://r4.2/0001-Revert-Merge-pull-request-137-from-mikolaj-staworzyn.patch \
           file://r4.4/0001-Add-TextToSpeech-Interface.patch \
           file://r4.2/0001-OCDM-Adapter-Implementation.patch \
           file://r4.4/0101-IWatermark-Interface-In-R4.patch \
           file://r4.2/Inetflix-api-revert.patch \
           file://r4.2/0007-RDK-IDeviceInfo-Changes.patch \
           file://r4.2/0110-OMWAPPI-910-Increase-subsamples-limit-for-4k-content_new.patch \
           file://r4.2/JDolbyOutput.h \
           file://r4.4/0002-Revert-IBrowser-changes-webkitbrowser-plugin.patch \
           file://r4.4/0001-RDK-45037-Secure-Storage-Thunder-Plugin.patch \
           file://0001-RDKTV-29897-Manufacturer-name-isn-t-displayed-on-Pio.patch \
           file://0021-RDKTV-31447-Manufacturer-name-Sky-CP.patch \
           file://r4.4/0001-RDK-37042-Add-interfaces-for-Airplay-Plugin.patch \
           file://r4.4/0001-RDK-40478-Run-AirplayDaemon-as-thunder-plugin.patch \
           file://r4.4/0001-RDK-44975-HomeKitAccessory-plugin-refactoring.patch \
           file://r4.4/0001-RDKV-48604-User-Settings-Thunder-Plugin_4.4.patch \
           file://0001-RDKTV-31830-add-json-tags.patch \
           file://0001-DELIA-66115-ScopeType-enum-case-371.patch \
           file://r4.4/Use_Legact_Alt_In_ThunderInterfaces_Based_On_ThunderTools_R4.4.3.patch \
           file://r4.4/ThunderR4.4.1-Dolby-changes.patch \
           file://r4.4/0001-RDK-51273-Add-IAnalytics-interface.patch \
           file://r4.4/0001-RDKTV-33169_DELIA-66441_4.4.1_modelid.patch \
           file://r4.4/0001-Rdk-52316-390.patch \
           file://r4.4/0002-specially-for-comcast-bring-back-the-old-namespace-W.patch \
           file://r4.4/0001-RDK-53913_Make-XCast-thunder-plugin-as-OutOfProcess.patch \
           file://r4.4/DeviceInfo_brand.patch \
           file://r4.4/0001-DELIA-66976-SystemAudioPlayer-interface.patch \
           file://r4.4/0002-DELIA-66976-specially-for-comcast-bring-back-the-old.patch \
           file://0001-RDKV-48604-User-Settings-Ids.patch \
           file://r4.4/0001-DELIA-66805-Supported-Resolution-Failure.patch \
           file://r4.4/RDK-56578.patch \
           file://r4.4/0001-set-challengesize-out-buffer.patch \
           file://r4.4/0001-RDK-56378-diff-between-spec-version-14-and-30.patch \
           file://r4.4/0001-RDK-56460-Fix-camel-case.patch \
           file://r4.4/0001-PlayerInfo-changes-to-list-AV1-codec.patch\
           file://r4.4/0001-DELIA-68125-Update-interface-to-have-representative-.patch \
           file://r4.4/0001-RDKEMW-2565_ReleaseVersion_and_ChipSet.patch \
           file://r4.4/0001-DELIA-68186-Update-interface-to-have-closeSessionRes.patch \
           file://r4.4/0001-DELIA-68254-Update-the-interface-for-handling-the-sp.patch \
           "
#
# Oct 17, 2023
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
