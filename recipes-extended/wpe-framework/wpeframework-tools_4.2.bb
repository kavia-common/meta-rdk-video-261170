SUMMARY = "Host/Native tooling for the Web Platform for Embedded Framework"
LIC_FILES_CHKSUM = "file://LICENSE;md5=85bcfede74b96d9a58c6ea5d4b607e58"

require include/thunder.inc

PV = "4.2+git${SRCPV}"

SRC_URI = "git://github.com/rdkcentral/Thunder.git;protocol=git;branch=R4"
SRC_URI += "file://0001-startuporder-configure-config-generator.patch"
SRC_URI += "file://0009-Generate-COM-RPC-ProxyStubs-that-support-large-strin.patch"
SRC_URI += "file://0010-bad-escape-in-deprecation-line.patch"
SRC_URI += "file://0012-FindDoxyString-find-more-than-one-tag.patch"

SRCREV = "R4.2"

inherit cmake pkgconfig python3native

DEPENDS = "\
    python3-native \
    python3-jsonref-native \
"

FILES_${PN} += "${datadir}/*/Modules/*.cmake"

OECMAKE_SOURCEPATH = "${WORKDIR}/git/Tools"
BBCLASSEXTEND = "native nativesdk"
