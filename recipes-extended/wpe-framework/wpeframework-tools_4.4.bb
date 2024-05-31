SUMMARY = "Host/Native tooling for the Web Platform for Embedded Framework"
LIC_FILES_CHKSUM = "file://LICENSE;md5=c3349dc67b2f8c28fc99b300eb39e3cc"

require include/thunder.inc

PV = "4.4+git${SRCPV}"

SRC_URI = "git://github.com/rdkcentral/ThunderTools.git;protocol=git;branch=R4_4"
SRC_URI += "file://DELIA-64571-global-buffer-overflow-in-WPEFrameworkCom.patch"
SRC_URI += "file://0003-R4.4-Change-MODULE-PATH.patch"
SRC_URI += "file://0010-bad-escape-in-deprecation-line_4.4.patch"
SRC_URI += "file://0012-FindDoxyString-find-more-than-one-tag_4.4.patch"

SRCREV = "R4.4.1"

inherit cmake pkgconfig python3native

DEPENDS = "\
    python3-native \
    python3-jsonref-native \
"

FILES_${PN} += "${datadir}/*/Modules/*.cmake"

OECMAKE_SOURCEPATH = "${WORKDIR}/git"
BBCLASSEXTEND = "native nativesdk"
