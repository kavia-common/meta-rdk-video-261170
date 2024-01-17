LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=86d3f3a95c324c9479bd8986968f4327"

STAGING_ETCDIR_NATIVE = "/etc"
CARGO_DISABLE_BITBAKE_VENDORING = "1"

inherit cargo

SRC_URI = "git://github.com/rdkcentral/thunder_rs.git;protocol=https;branch=main"
SRC_URI += "file://HelloWorld.json"
SRC_URI += "file://Calculator.json"

SRCREV = "v1.0.1"
PV = "${SRCREV}+git${SRCPV}"

S = "${WORKDIR}/git"

do_install_append() {
     install -d ${D}${sysconfdir}/WPEFramework/plugins/
     install -m 0644 ${WORKDIR}/Calculator.json  ${D}${sysconfdir}/WPEFramework/plugins/Calculator.json
     install -m 0644 ${WORKDIR}/HelloWorld.json  ${D}${sysconfdir}/WPEFramework/plugins/HelloWorld.json
}

FILES_${PN} += "${sysconfdir}/WPEFramework/plugins/*"


