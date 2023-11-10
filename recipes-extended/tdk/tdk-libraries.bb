SUMMARY = "RDK Libraries compilation for Test Development Kit"
SECTION = "console/utils"
LICENSE = "Apache-2.0"

LIC_FILES_CHKSUM = "file://LICENSE;md5=94800ec97dc80e9d6e0c228c2100adc2"
PV = "${RDK_RELEASE}"
SRC_URI = "${CMF_GIT_ROOT}/rdkv/tools/tdkv;protocol=${CMF_GIT_PROTOCOL};branch=${CMF_GIT_BRANCH};name=tdk"
SRCREV_tdk = "${AUTOREV}"
SRCREV_FORMAT = "tdk"
S = "${WORKDIR}/git"

SRC_URI += "${CMF_GIT_ROOT}/rdk/components/generic/iarmmgrs;protocol=${CMF_GIT_PROTOCOL};branch=${CMF_GIT_BRANCH};destsuffix=git/RDK_Source/iarmmgrs_source;name=iarmmgrs_source"
SRCREV_iarmmgrs_source = "${AUTOREV}"
SRC_URI += "${CMF_GIT_ROOT}/rdk/components/generic/hdmicec;protocol=${CMF_GIT_PROTOCOL};branch=${CMF_GIT_BRANCH};destsuffix=git/RDK_Source/hdmicec_source;name=hdmicec_source"
SRCREV_hdmicec_source = "${AUTOREV}"
SRC_URI += "${CMF_GIT_ROOT}/rdk/components/generic/devicesettings;protocol=${CMF_GIT_PROTOCOL};branch=${CMF_GIT_BRANCH};destsuffix=git/RDK_Source/devicesettings_source;name=devicesettings_source"
SRCREV_devicesettings_source = "${AUTOREV}"
SRC_URI += "${CMF_GIT_ROOT}/rdk/components/generic/bluetooth;protocol=${CMF_GIT_PROTOCOL};branch=${CMF_GIT_BRANCH};destsuffix=git/RDK_Source/bluetooth_source;name=bluetooth_source"
SRCREV_bluetooth_source = "${AUTOREV}"
SRC_URI += "${CMF_GIT_ROOT}/rdk/components/generic/wifi;protocol=${CMF_GIT_PROTOCOL};branch=${CMF_GIT_BRANCH};destsuffix=git/RDK_Source/wifi_source;name=wifi_source"
SRCREV_wifi_source = "${AUTOREV}"
SRC_URI += "${CMF_GIT_ROOT}/components/opensource/westeros;protocol=${CMF_GIT_PROTOCOL};branch=${CMF_GIT_MASTER_BRANCH};destsuffix=git/RDK_Source/westeros_source;name=westeros_source"
SRCREV_westeros_source = "${AUTOREV}"
SRC_URI += "${CMF_GIT_ROOT}/rdk/components/generic/iarmbus;protocol=${CMF_GIT_PROTOCOL};branch=${CMF_GIT_BRANCH};destsuffix=git/RDK_Source/iarmbus_source;name=iarmbus_source"
SRCREV_iarmbus_source = "${AUTOREV}"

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

DEPENDS = "wayland virtual/egl libxkbcommon glib-2.0 wayland-native"

do_configure[noexec] = "1"

do_compile_prepend() {
    cp ${S}/RDK_Source/iarmbus_source/core/include/*.h  ${S}/RDK_Source/iarmmgrs_source/hal/include/
    export SCANNER_TOOL=${STAGING_BINDIR_NATIVE}/wayland-scanner
    oe_runmake -C ${S}/RDK_Source/westeros_source/simpleshell/protocol
}

do_compile() {
    compile DSHal
    compile PowerMgrHal
    compile HdmiCec
    compile Bluetooth
    compile MfrHal
    compile DeepSleepHal
    compile WiFiHal
    compile IARMBus
    compile Essos
    compile Westeros_SimpleShell
    if [ "${WESTEROS_HAL_TYPE}" = "BRCM" ]; then
         compile WesterosHal_BRCM
    elif [ "${WESTEROS_HAL_TYPE}" = "DRM" ]; then
         compile WesterosHal_DRM
    fi
}

do_install() {
    copy_libraries DSHal
    copy_libraries PowerMgrHal
    copy_libraries HdmiCec
    copy_libraries Bluetooth
    copy_libraries MfrHal   
    copy_libraries DeepSleepHal
    copy_libraries WiFiHal
    copy_libraries IARMBus
    copy_libraries Essos
    copy_libraries Westeros_SimpleShell
    if [ "${WESTEROS_HAL_TYPE}" = "BRCM" ]; then
         copy_libraries WesterosHal_BRCM
    elif [ "${WESTEROS_HAL_TYPE}" = "DRM" ]; then
         copy_libraries WesterosHal_DRM
    fi

    install -d ${D}${includedir}
    install -d ${D}${includedir}/rdk/iarmmgrs-hal
    install -d ${D}${includedir}/rdk/ds-hal
    install -d ${D}${includedir}/ccec/drivers
    install -m 0644 ${S}/RDK_Source/iarmmgrs_source/hal/include/*.h ${D}${includedir}/rdk/iarmmgrs-hal
    install -m 0644 ${S}/RDK_Source/iarmmgrs_source/mfr/include/*.h ${D}${includedir}/rdk/iarmmgrs-hal
    install -m 0644 ${S}/RDK_Source/wifi_source/include/*.h ${D}${includedir}/
    install -m 0644 ${S}/RDK_Source/devicesettings_source/hal/include/*.h ${D}${includedir}/rdk/ds-hal
    rm -f ${D}${includedir}/rdk/ds-hal/*_sample.h
    install -m 0644 ${S}/RDK_Source/hdmicec_source/ccec/include/ccec/driver/*.h ${D}${includedir}/ccec/drivers
    install -m 0644 ${S}/RDK_Source/hdmicec_source/ccec/drivers/include/ccec/drivers/iarmbus/*.h ${D}${includedir}/ccec/drivers
    install -m 0644 ${S}/RDK_Source/bluetooth_source/include/*.h ${D}${includedir}/
    if [ "${WESTEROS_HAL_TYPE}" = "BRCM" ]; then
         install -m 0644 ${S}/RDK_Source/westeros_source/brcm/westeros-gl/*.h ${D}${includedir}/
    elif [ "${WESTEROS_HAL_TYPE}" = "DRM" ]; then
         install -m 0644 ${S}/RDK_Source/westeros_source/drm/westeros-gl/*.h ${D}${includedir}/
    fi
    install -m 0644 ${S}/RDK_Source/westeros_source/*.h ${D}${includedir}/
    install -m 0644 ${S}/RDK_Source/westeros_source/essos/*.h ${D}${includedir}/
    install -m 0644 ${S}/RDK_Source/iarmbus_source/core/include/*.h ${D}${includedir}/
    install -m 0644 ${S}/RDK_Source/westeros_source/simpleshell/protocol/*.h ${D}${includedir}/
}

INSANE_SKIP_${PN} += "dev-so"
