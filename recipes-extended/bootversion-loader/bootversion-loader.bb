DESCRIPTION = "Boot version loader for find boot type"

LICENSE = "CLOSED"
RDEPENDS_${PN} += " bash"

inherit systemd

SRC_URI += "file://bootversion-loader.sh"
SRC_URI += "file://bootversion-loader.service"
do_install_append () {
    install -d ${D}/lib/systemd/system
        install -m 0644 ${WORKDIR}/bootversion-loader.service ${D}/lib/systemd/system/bootversion-loader.service
    install -d ${D}/lib/rdk
    install -m 0755 ${WORKDIR}/bootversion-loader.sh ${D}/lib/rdk/bootversion-loader.sh

}

SYSTEMD_SERVICE_${PN} = "bootversion-loader.service"
FILES_${PN} += "${systemd_unitdir}/system/bootversion-loader.service"
FILES_${PN} += "/lib/rdk/bootversion-loader.sh"
