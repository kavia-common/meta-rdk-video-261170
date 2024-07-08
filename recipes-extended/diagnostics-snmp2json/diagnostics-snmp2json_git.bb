SUMMARY = "RDK Diagnostics - snmp2json"
LICENSE = "Apache-2.0 & BSD-3-Clause & MIT-CMU & MIT & ISC"
LIC_FILES_CHKSUM = "file://../LICENSE;md5=0ba6e3b8a0a9718aabfbce5cff78c6d4"

PV = "${RDK_RELEASE}+git${SRCPV}"

DEPENDS = "glib-2.0"
DEPENDS_append_hybrid = " net-snmp"

RDEPENDS_${PN} += "jquery"

SRC_URI = "${CMF_GIT_ROOT}/rdk/components/generic/diagnostics;protocol=${CMF_GIT_PROTOCOL};branch=${CMF_GIT_BRANCH}"

S = "${WORKDIR}/git/QAM_device"

inherit coverity pkgconfig

do_configure_prepend() {
  rm -f ${S}/Makefile
}


inherit autotools logrotate

LOGROTATE_NAME="snmp2json"
LOGROTATE_LOGNAME_snmp2json = "snmp2json.log"
#HDD_ENABLE
LOGROTATE_SIZE_snmp2json = "1572864"
LOGROTATE_ROTATION_snmp2json = "3"
#HDD_DISABLE
LOGROTATE_SIZE_MEM_snmp2json = "1572864"
LOGROTATE_ROTATION_MEM_snmp2json = "3"

FILES_${PN} += "snmp2json "
