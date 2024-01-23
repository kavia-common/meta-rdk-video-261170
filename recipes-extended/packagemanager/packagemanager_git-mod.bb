SUMMARY = "PackageManager plugin"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=c03d0e6d700b63b51bf8da6b61dac850"

PR = "r1"
PV = "${SRCREV}+git${SRCPV}"

S = "${WORKDIR}/git"

inherit cmake pkgconfig

SRC_URI = "git://github.com/rdkcentral/PackageManager.git;protocol=https;branch=main"

SRCREV = "38729b8edfc3ddaba0b3625c19bcd2dd1a05b027"

DEPENDS += "wpeframework wpeframework-interfaces wpeframework-tools-native"
RDEPENDS_${PN} += "wpeframework "

EXTRA_OECMAKE += " \
    -DPYTHON_EXECUTABLE=${STAGING_BINDIR_NATIVE}/python3-native/python3 \
    -DBUILD_REFERENCE=${SRCREV} \
    -DBUILD_SHARED_LIBS=ON \
"

FILES_SOLIBSDEV = ""
FILES_${PN} += "${sysconfdir}/WPEFramework/plugins/*"
FILES_${PN} += "${libdir}/wpeframework/plugins/*.so"

INSANE_SKIP_${PN} += "libdir staticdev dev-so"
INSANE_SKIP_${PN}-dbg += "libdir"
