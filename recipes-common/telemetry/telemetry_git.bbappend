inherit syslog-ng-config-gen
SYSLOG-NG_FILTER = "telemetry2_0"
SYSLOG-NG_SERVICE_telemetry2_0 = "telemetry2_0.service"
SYSLOG-NG_DESTINATION_telemetry2_0 = "telemetry2_0.txt.0"
SYSLOG-NG_LOGRATE_telemetry2_0 = "high"


DEPENDS += " webconfig-framework mountutils libsyswrapper"

CFLAGS += " -DENABLE_RDKV_SUPPORT -DENABLE_PS_PROCESS_SEARCH -DFEATURE_SUPPORT_WEBCONFIG "
CFLAGS += "${@bb.utils.contains('DISTRO_FEATURES', 'whoami_enabled', '-DWHOAMI_ENABLED', '', d)}"

do_install_append () {

    install -d ${D}${systemd_unitdir}/system
    install -m 0644 ${S}/telemetry2_0.service ${D}${systemd_unitdir}/system
    install -m 0644 ${S}/telemetry2_0.path ${D}${systemd_unitdir}/system
}

SYSTEMD_SERVICE_${PN} += "telemetry2_0.path"
SYSTEMD_SERVICE_${PN} += "telemetry2_0.service"
EXTRA_OECONF += " --enable-mountutils"
EXTRA_OECONF_append = " ${@bb.utils.contains('DISTRO_FEATURES', 'gtestapp', ' --enable-gtestapp', '', d)}"
