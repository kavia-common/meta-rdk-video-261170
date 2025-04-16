inherit syslog-ng-config-gen logrotate
SYSLOG-NG_FILTER = "telemetry2_0"
SYSLOG-NG_SERVICE_telemetry2_0 = "telemetry2_0.service"
SYSLOG-NG_DESTINATION_telemetry2_0 = "telemetry2_0.txt.0"
SYSLOG-NG_LOGRATE_telemetry2_0 = "high"

LOGROTATE_NAME="telemetry2"
LOGROTATE_LOGNAME_telemetry2="telemetry2_0.txt.0"
#HDD_ENABLE
LOGROTATE_SIZE_telemetry2="512000"
LOGROTATE_ROTATION_telemetry2="3"
#HDD_DISABLE
LOGROTATE_SIZE_MEM_telemetry2="512000"
LOGROTATE_ROTATION_MEM_telemetry2="3"

DEPENDS += " webconfig-framework mountutils libsyswrapper rdkcertconfig"

CFLAGS += " -DENABLE_RDKV_SUPPORT -DENABLE_PS_PROCESS_SEARCH -DFEATURE_SUPPORT_WEBCONFIG -DPERSIST_LOG_MON_REF "
CFLAGS += "${@bb.utils.contains('DISTRO_FEATURES', 'whoami_enabled', '-DWHOAMI_ENABLED', '', d)}"
CFLAGS += "${@bb.utils.contains('DISTRO_FEATURES', 'use_serialized_mfg',  ' -DUSE_SERIALIZED_MANUFACTURER_NAME' , '', d)}"

DEPENDS_append = " ${@bb.utils.contains('DISTRO_FEATURES', 'safec', ' safec', " ", d)}"

CFLAGS_append = " ${@bb.utils.contains('DISTRO_FEATURES', 'safec',  ' `pkg-config --cflags libsafec`', '-fPIC', d)}"
CFLAGS_append = " ${@bb.utils.contains('DISTRO_FEATURES', 'safec', '', ' -DSAFEC_DUMMY_API', d)}"
LDFLAGS_append = " ${@bb.utils.contains('DISTRO_FEATURES', 'safec', ' `pkg-config --libs libsafec`', '', d)}"

do_install_append () {

    install -d ${D}${systemd_unitdir}/system
    install -m 0644 ${S}/telemetry2_0.service ${D}${systemd_unitdir}/system
    install -m 0644 ${S}/telemetry2_0.path ${D}${systemd_unitdir}/system
}

SYSTEMD_SERVICE_${PN} += "telemetry2_0.path"
#SYSTEMD_SERVICE_${PN} += "telemetry2_0.service" don't enable T2 unless defaulted.
EXTRA_OECONF += " --enable-mountutils"
EXTRA_OECONF_append = " ${@bb.utils.contains('DISTRO_FEATURES', 'gtestapp', ' --enable-gtestapp', '', d)}"

FILESEXTRAPATHS_prepend := "${THISDIR}/files:"
SRC_URI += " file://rdkservices_privacyutils.c "
do_configure_append() {
    cp -af ${WORKDIR}/rdkservices_privacyutils.c ${S}/source/privacycontrol/rdkservices_privacyutils.c
}

#set the privaceymode config to enable privacy settings
EXTRA_OECONF_append = " --enable-privacycontrol"
