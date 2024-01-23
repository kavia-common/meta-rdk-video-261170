SUMMARY = "Thunder from systemd Initialiser Service"
LICENSE = "CLOSED"

FILESEXTRAPATHS_prepend := "${THISDIR}/files:"

DEPENDS = "systemd"

SRC_URI = "${RDK_COMPONENTS_ROOT_GIT}/generic/thunderstartupservices/generic;protocol=${RDK_GIT_PROTOCOL};branch=stable2 \
    file://0001-add-dependencies.patch;patchdir=${WORKDIR}/git \
    file://0002-MessageControl-dependencies.patch;patchdir=${WORKDIR}/git \
"

SRCREV = "${AUTOREV}"
S = "${WORKDIR}/git/systemd/system"

SERVICES_COMMON = "\
    wpeframework-messagecontrol.service \
    wpeframework-avinput.service \
    wpeframework-deviceinfo.service \
    wpeframework-authservice.service \
    wpeframework-bluetooth.service \
    wpeframework-deviceprovisioning.service \
    wpeframework-displayinfo.service \
    wpeframework-displaysettings.service \
    wpeframework-eastereggs.service \
    wpeframework-frontpanel.service \
    wpeframework-hdcpprofile.service \
    wpeframework-hdmiinput.service \
    wpeframework-locationsync.service \
    wpeframework-maintenancemanager.service \
    wpeframework-monitor.service \
    wpeframework-network.service \
    wpeframework-ocdm.service \
    wpeframework-ocicontainer.service \
    wpeframework-packager.service \
    wpeframework-persistentstore.service \
    wpeframework-playerinfo.service \
    wpeframework-secmanager.service \
    wpeframework-remotecontrol.service \
    wpeframework-system.service \
    wpeframework-systemaudioplayer.service \
    wpeframework-telemetry.service \
    wpeframework-texttospeech.service \
    wpeframework-voicecontrol.service \
    wpeframework-watermark.service \
    wpeframework-wifi.service \
    wpeframework-xcast.service \
    "

SERVICES_FIREBOLT="wpeframework-firebolt.service"

do_install() {
    install -d ${D}${systemd_system_unitdir}

    for x in ${SERVICES_COMMON}; do
        install -m 0644 ${S}/${x} ${D}${systemd_system_unitdir}
        install -d ${D}${sysconfdir}/systemd/system/${x}.requires
        ln -sf ${systemd_system_unitdir}/wpeframework.service ${D}${sysconfdir}/systemd/system/${x}.requires/wpeframework.service

        install -d ${D}${sysconfdir}/systemd/system/sky.service.wants
        ln -sf ${systemd_system_unitdir}/${x} ${D}${sysconfdir}/systemd/system/sky.service.wants/${x}
    done

    if [ "${@bb.utils.contains_any('DISTRO_FEATURES', 'thunder-rs flex2_rdk firebolt_rdk_certify enable_ripple', 'true', 'false', d)}" = "true" ]; then
        install -m 0644 ${S}/${SERVICES_FIREBOLT} ${D}${systemd_system_unitdir}
        install -d ${D}${sysconfdir}/systemd/system/${SERVICES_FIREBOLT}.requires
        ln -sf ${systemd_system_unitdir}/wpeframework.service ${D}${sysconfdir}/systemd/system/${SERVICES_FIREBOLT}.requires/wpeframework.service

        install -d ${D}${sysconfdir}/systemd/system/sky.service.wants
        ln -sf ${systemd_system_unitdir}/${SERVICES_FIREBOLT} ${D}${sysconfdir}/systemd/system/sky.service.wants/${SERVICES_FIREBOLT}
    fi
}

FILES_${PN} += "${systemd_system_unitdir} ${sysconfdir}/systemd/system"
