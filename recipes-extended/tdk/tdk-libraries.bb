SUMMARY = "RDK Libraries compilation for Test Development Kit"
SECTION = "console/utils"
LICENSE = "Apache-2.0"

LIC_FILES_CHKSUM = "file://LICENSE;md5=83580188a48f5ab2614d0345f0833ce3"
PV = "${RDK_RELEASE}"
SRC_URI = "${CMF_GIT_ROOT}/rdkv/tools/tdkv;protocol=${CMF_GIT_PROTOCOL};branch=${CMF_GIT_BRANCH};name=tdk"
SRCREV_tdk = "${AUTOREV}"
SRCREV_FORMAT = "tdk"
S = "${WORKDIR}/git"
RDKSOURCEDIR = "${WORKDIR}/git/RDK_Source/"

#PACKAGE_TYPE is corresponding to the image type the TDK_Package should be created
#for OSS profile provide PACKAGE_TYPE = "oss" as this will not compile or clone restricted components
#for ipstb profile provide PACKAGE_TYPE = "video-restricted"
#by default PACKAGE_TYPE is set to "video-restricted"
#in order to override provide PACKAGE_TYPE in bbappend
PACKAGE_TYPE ?= "video-restricted"

SRC_URI_append = " ${CMF_GIT_ROOT}/rdk/components/generic/iarmmgrs;protocol=${CMF_GIT_PROTOCOL};branch=${CMF_GIT_BRANCH};destsuffix=git/RDK_Source/iarmmgrs_source;name=iarmmgrs_source"
SRCREV_iarmmgrs_source = "${AUTOREV}"
SRC_URI_append = " ${CMF_GIT_ROOT}/rdk/components/generic/devicesettings;protocol=${CMF_GIT_PROTOCOL};branch=${CMF_GIT_BRANCH};destsuffix=git/RDK_Source/devicesettings_source;name=devicesettings_source"
SRCREV_devicesettings_source = "${AUTOREV}"
SRC_URI_append = " ${CMF_GIT_ROOT}/rdk/components/generic/bluetooth;protocol=${CMF_GIT_PROTOCOL};branch=${CMF_GIT_BRANCH};destsuffix=git/RDK_Source/bluetooth_source;name=bluetooth_source"
SRCREV_bluetooth_source = "${AUTOREV}"
SRC_URI_append = " ${CMF_GIT_ROOT}/components/opensource/westeros;protocol=${CMF_GIT_PROTOCOL};branch=${CMF_GIT_MASTER_BRANCH};destsuffix=git/RDK_Source/westeros_source;name=westeros_source"
SRCREV_westeros_source = "${AUTOREV}"
SRC_URI_append = " ${CMF_GIT_ROOT}/rdk/components/generic/netsrvmgr;protocol=${CMF_GIT_PROTOCOL};branch=${CMF_GIT_BRANCH};destsuffix=git/RDK_Source/netsrvmgr_source;name=netsrvmgr_source"
SRCREV_netsrvmgr_source = "${AUTOREV}"

#Fetch storagemanger only if PACKAGE_TYPE is video-restricted
SRC_URI_append = "${@bb.utils.contains('PACKAGE_TYPE', 'video-restricted', ' ${CMF_GIT_ROOT}/rdk/components/generic/storagemanager;protocol=${CMF_GIT_PROTOCOL};branch=${CMF_GIT_BRANCH};destsuffix=git/RDK_Source/storagemanager_source;name=storagemanager_source', '', d)}"
SRCREV_storagemanager_source = "${AUTOREV}"


fetch_aamp() {
    AAMP_TAG=$(cat "${THISDIR}/../aamp/$1_git.bb" | grep $2 | cut -d "=" -f 2 | head -1 | awk '{$1=$1; gsub(/^"|"$/, ""); print}')
    echo "AAMP_TAG: $AAMP_TAG"
    cd "${WORKDIR}/git/RDK_Source/" || exit 1
    git clone "https://code.rdkcentral.com/r/rdk/components/generic/$1" || exit 1
    cd $1 ; git checkout $AAMP_TAG ; cd ../
    mv $1 "$1_source"
}

FILES_SOLIBSDEV = ""

inherit autotools systemd pkgconfig

compile() {
    local source_dir="${S}/RDK_Libraries/$1"
    oe_runmake -C "$source_dir"
}

copy_libraries() {
    local source_dir="${S}/RDK_Libraries/$1"
    cd "$source_dir" || exit 1

    for i in *.so*; do
        install -D -p -m 755 "$i" "${D}${libdir}/$(basename "$i")"
    done

}

WESTEROS_HAL_TYPE ?= "DRM"

DEPENDS = "wayland virtual/egl libxkbcommon glib-2.0 wayland-native curl cjson "

#Hal Headers bbappend
DEPENDS_append = " hdmicecheader devicesettings-hal-headers2 iarmmgrs-hal-headers wifi-hal-headers "
DEPENDS_append = "${@bb.utils.contains('PACKAGE_TYPE', 'video-restricted', ' media-utils-headers ', '', d)}"

#Set the versions of the RDK libraries
#For example if library is libtdk.so.0.0.0
#EXTRA_OEMAKE_append = "  TDK_HAL_LIB_VERSION=0.0.0 "
EXTRA_OEMAKE_append = "  DS_HAL_LIB_VERSION=0 "
EXTRA_OEMAKE_append = " PWRMGR_HAL_LIB_VERSION=0 "
EXTRA_OEMAKE_append = " CEC_HAL_LIB_VERSION=0 "
EXTRA_OEMAKE_append = " BLE_HAL_LIB_VERSION=0 "
EXTRA_OEMAKE_append = " MFR_HAL_LIB_VERSION=0.0.0 "
EXTRA_OEMAKE_append = " DEEPSLEEP_HAL_LIB_VERSION=0 "
EXTRA_OEMAKE_append = " WIFI_HAL_LIB_VERSION=0 "
EXTRA_OEMAKE_append = " IARMBUS_LIB_VERSION=0 "
EXTRA_OEMAKE_append = " ESSOS_LIB_VERSION=0 "
EXTRA_OEMAKE_append = " WESTEROS_LIB_VERSION=0 "
EXTRA_OEMAKE_append = " AAMP_LIB_VERSION="" "
EXTRA_OEMAKE_append = " DS_LIB_VERSION="" "
EXTRA_OEMAKE_append = " STMGR_LIB_VERSION=2 "
EXTRA_OEMAKE_append = " AUDIO_CAPTURE_MGR_LIB_VERSION=0.0.0 " 

# To resolve build error in Slave VM
do_configure[network] = "1"

do_configure() {
    fetch_aamp aamp AAMP_RELEASE_TAG_NAME
    fetch_aamp aampabr AAMP_ABR_RELEASE_TAG_NAME
    fetch_aamp aampmetrics AAMP_METRICS_RELEASE_TAG_NAME
}

do_compile_prepend() {
    export SCANNER_TOOL=${STAGING_BINDIR_NATIVE}/wayland-scanner
    oe_runmake -C ${S}/RDK_Source/westeros_source/simpleshell/protocol
}

do_compile() {
    compile AAMP
    compile DeviceSettings
    compile DSHal
    compile PowerMgrHal
    compile HdmiCec
    compile Bluetooth
    compile MfrHal
    compile DeepSleepHal
    compile WiFiHal
    compile Essos
    compile Westeros_SimpleShell
    if [ "${WESTEROS_HAL_TYPE}" = "BRCM" ]; then
         compile WesterosHal_BRCM
    elif [ "${WESTEROS_HAL_TYPE}" = "DRM" ]; then
         compile WesterosHal_DRM
    fi
    if [ "${PACKAGE_TYPE}" = "video-restricted" ]; then
         compile StorageManager
         compile AudioCaptureMgr
    fi
    compile Graphics
    #compile AudioCaptureMgr 
}

do_install() {
    copy_libraries AAMP
    copy_libraries DeviceSettings
    copy_libraries DSHal
    copy_libraries PowerMgrHal
    copy_libraries HdmiCec
    copy_libraries Bluetooth
    copy_libraries MfrHal   
    copy_libraries DeepSleepHal
    copy_libraries WiFiHal
    copy_libraries Essos
    copy_libraries Westeros_SimpleShell
    if [ "${WESTEROS_HAL_TYPE}" = "BRCM" ]; then
         copy_libraries WesterosHal_BRCM
    elif [ "${WESTEROS_HAL_TYPE}" = "DRM" ]; then
         copy_libraries WesterosHal_DRM
    fi
    if [ "${PACKAGE_TYPE}" = "video-restricted" ]; then
	 copy_libraries StorageManager
         copy_libraries AudioCaptureMgr
    fi
    copy_libraries Graphics
    #copy_libraries AudioCaptureMgr

    install -d ${D}${includedir}
    install -d ${D}${includedir}/rdk/iarmmgrs-hal
    install -d ${D}${includedir}/rdk/ds-hal
    install -d ${D}${includedir}/ccec/drivers
    install -m 0644 ${RDKSOURCEDIR}/bluetooth_source/include/*.h ${D}${includedir}/
    if [ "${WESTEROS_HAL_TYPE}" = "BRCM" ]; then
         install -m 0644 ${RDKSOURCEDIR}/westeros_source/brcm/westeros-gl/*.h ${D}${includedir}/
    elif [ "${WESTEROS_HAL_TYPE}" = "DRM" ]; then
         install -m 0644 ${RDKSOURCEDIR}/westeros_source/drm/westeros-gl/*.h ${D}${includedir}/
    fi
    install -m 0644 ${RDKSOURCEDIR}/westeros_source/*.h ${D}${includedir}/
    install -m 0644 ${RDKSOURCEDIR}/westeros_source/essos/*.h ${D}${includedir}/
    install -m 0644 ${RDKSOURCEDIR}/westeros_source/simpleshell/protocol/*.h ${D}${includedir}/
    install -m 0644 ${RDKSOURCEDIR}/aamp_source/Aamp*.h ${D}${includedir}/
    install -m 0644 ${RDKSOURCEDIR}/aamp_source/main_aamp.h ${D}${includedir}/
    install -m 0644 ${RDKSOURCEDIR}/aamp_source/Accessibility.hpp ${D}${includedir}/
    install -m 0644 ${RDKSOURCEDIR}/aamp_source/subtitle/*.h ${D}${includedir}/
    install -m 0644 ${RDKSOURCEDIR}/aamp_source/drm/*.h ${D}${includedir}/
    install -m 0644 ${RDKSOURCEDIR}/aamp_source/drm/helper/*.h ${D}${includedir}/
    install -m 0644 ${RDKSOURCEDIR}/aamp_source/downloader/*.h ${D}${includedir}/
    install -m 0644 ${RDKSOURCEDIR}/aamp_source/closedcaptions/*.h ${D}${includedir}/
    install -m 0644 ${RDKSOURCEDIR}/aampabr_source/*.h ${D}${includedir}/
    install -m 0644 ${RDKSOURCEDIR}/aampmetrics_source/*.h ${D}${includedir}/
    install -m 0644 ${RDKSOURCEDIR}/devicesettings_source/ds/include/*.hpp ${D}${includedir}/
    install -m 0644 ${RDKSOURCEDIR}/devicesettings_source/ds/*.hpp ${D}${includedir}/
    if [ "${PACKAGE_TYPE}" = "video-restricted" ]; then
         install -m 0644 ${RDKSOURCEDIR}/storagemanager_source/refactored/include/*.h ${D}${includedir}/
    fi
    install -m 0644 ${RDKSOURCEDIR}/netsrvmgr_source/src/main/include/*.h ${D}${includedir}/
    install -m 0644 ${RDKSOURCEDIR}/netsrvmgr_source/src/services/wifi/include/*.h ${D}${includedir}/
}

INSANE_SKIP_${PN} += "dev-so"
FILES_${PN} += "${libdir}/lib*.so"
