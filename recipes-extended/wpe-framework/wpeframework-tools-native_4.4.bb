SUMMARY = "Host/Native tooling for the Web Platform for Embedded Framework"
LIC_FILES_CHKSUM = "file://LICENSE;md5=c3349dc67b2f8c28fc99b300eb39e3cc"

require include/thunder.inc

PV = "4.4+git${SRCPV}"

SRC_URI = "git://github.com/rdkcentral/ThunderTools.git;protocol=git;branch=R4_4"
#SRC_URI += "file://0001-startuporder-configure-config-generator.patch"
SRC_URI += "file://DELIA-64571-global-buffer-overflow-in-WPEFrameworkCom.patch"

SRCREV = "R4.4.1"
#SRCREV = "${THUNDER_RELEASE_TAG_NAME}"

inherit cmake pkgconfig native python3native

DEPENDS = "\
    python3-native \
    python3-jsonref-native \
"

DEPENDS_append_daisy = " python3-enum34-native"

OECMAKE_SOURCEPATH = "${WORKDIR}/git"

FILES_${PN} += "${datadir}/*/Modules/*.cmake"
do_compile[nostamp] = "1"
do_populate_sysroot[nostamp] = "1"

