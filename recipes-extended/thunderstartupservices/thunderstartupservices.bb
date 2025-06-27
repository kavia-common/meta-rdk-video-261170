SUMMARY = "Thunder from systemd Initialiser Service"
LICENSE = "CLOSED"

FILESEXTRAPATHS_prepend := "${THISDIR}/files:"

DEPENDS = "systemd"

SRC_URI = "${RDK_COMPONENTS_ROOT_GIT}/generic/thunderstartupservices;protocol=${RDK_GIT_PROTOCOL};branch=stable2"

SRCREV = "${AUTOREV}"
S = "${WORKDIR}/git/systemd/system"

SERVICES_COMMON = "\
    wpeframework-avinput.service \
    wpeframework-deviceinfo.service \
    wpeframework-authservice.service \
    wpeframework-bluetooth.service \
    wpeframework-cloudstore.service \
    wpeframework-cryptography.service \
    wpeframework-deviceprovisioning.service \
    wpeframework-displayinfo.service \
    wpeframework-systemmode.service \
    wpeframework-displaysettings.service \
    wpeframework-eastereggs.service \
    wpeframework-frontpanel.service \
    wpeframework-hdcpprofile.service \
    wpeframework-locationsync.service \
    wpeframework-maintenancemanager.service \
    wpeframework-monitor.service \
    wpeframework-network.service \
    wpeframework-ocdm.service \
    wpeframework-packager.service \
    wpeframework-persistentstore.service \
    wpeframework-playerinfo.service \
    wpeframework-secmanager.service \
    wpeframework-remotecontrol.service \
    wpeframework-sharedstorage.service \
    wpeframework-system.service \
    wpeframework-systemaudioplayer.service \
    wpeframework-telemetry.service \
    wpeframework-texttospeech.service \
    wpeframework-voicecontrol.service \
    wpeframework-watermark.service \
    wpeframework-wifi.service \
    wpeframework-xcast.service \
    wpeframework-networkmanager.service \
    wpeframework-usersettings.service \
    wpeframework-privacy.service \
    "
CONTROL_FILES = "\
    wpeframework-services.path \
    wpeframework-services.target \
    "
do_install() {
    install -d ${D}${systemd_system_unitdir}

    for y in ${CONTROL_FILES}; do
        install -m 0644 ${S}/${y} ${D}${systemd_system_unitdir}
        install -d ${D}${sysconfdir}/systemd/system/multi-user.target.wants
        ln -sf ${systemd_system_unitdir}/${y} ${D}${sysconfdir}/systemd/system/multi-user.target.wants/${y}
    done

    for x in ${SERVICES_COMMON}; do
        install -m 0644 ${S}/${x} ${D}${systemd_system_unitdir}
        install -d ${D}${sysconfdir}/systemd/system/${x}.requires
        ln -sf ${systemd_system_unitdir}/wpeframework.service ${D}${sysconfdir}/systemd/system/${x}.requires/wpeframework.service

        install -d ${D}${sysconfdir}/systemd/system/sky.service.wants
        ln -sf ${systemd_system_unitdir}/${x} ${D}${sysconfdir}/systemd/system/sky.service.wants/${x}
    done

    # Adding final SERVICES_COMMON into the Requires= line of the target
    FINAL_SERVICES="$(echo "${SERVICES_COMMON}" | tr '\n' ' ')"
    TARGET_FILE="${D}${systemd_system_unitdir}/wpeframework-services.target"

    if grep -q "^Requires=" "$TARGET_FILE"; then
        # Append to existing Requires= line
        sed -i "/^Requires=/ s|$| ${FINAL_SERVICES}|" "$TARGET_FILE"
    fi


}

FILES_${PN} += "${systemd_system_unitdir} ${sysconfdir}/systemd/system"
