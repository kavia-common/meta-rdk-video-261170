FILESEXTRAPATHS_prepend := "${THISDIR}/files:"

SRC_URI_append = "${@bb.utils.contains('DISTRO_FEATURES', 'android_runtime', ' file://99-subsystem-input.rules', '', d)}"

do_install_append() {
        if ${@bb.utils.contains('DISTRO_FEATURES', 'android_runtime', 'true', 'false', d)}
        then
                install -m 0644 ${WORKDIR}/99-subsystem-input.rules ${D}${sysconfdir}/udev/rules.d/99-subsystem-input.rules
        fi
}
